from sqlalchemy.orm import Session
from sqlalchemy import text
from datetime import date, timedelta
from decimal import Decimal
from typing import List, Dict

from app.models.schemas import DashboardResponse, CuentasCobrar, CuentasPagar, KPIsResponse


class KPIService:
    def __init__(self, db: Session):
        self.db = db

    def get_dashboard(self) -> DashboardResponse:
        today = date.today()
        first_day_month = today.replace(day=1)

        # Ventas de hoy
        ventas_hoy = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE fecha = :today AND estado NOT IN ('ANULADA', 'BORRADOR')
        """), {"today": today}).scalar() or Decimal("0")

        # Ventas del mes
        ventas_mes = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE fecha >= :first_day AND fecha <= :today AND estado NOT IN ('ANULADA', 'BORRADOR')
        """), {"first_day": first_day_month, "today": today}).scalar() or Decimal("0")

        # Cobrado hoy
        cobrado_hoy = self.db.execute(text("""
            SELECT COALESCE(SUM(monto), 0)
            FROM movimientos_caja
            WHERE fecha = :today AND tipo = 'INGRESO'
        """), {"today": today}).scalar() or Decimal("0")

        # Por cobrar (facturas emitidas no cobradas)
        por_cobrar = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE estado = 'EMITIDA'
        """)).scalar() or Decimal("0")

        # Stock valorizado
        stock_valorizado = self.db.execute(text("""
            SELECT COALESCE(SUM(stock_actual * precio_costo), 0)
            FROM productos
            WHERE activo = true AND es_servicio = false
        """)).scalar() or Decimal("0")

        # Alertas de stock
        alertas_stock = self.db.execute(text("""
            SELECT COUNT(*)
            FROM productos
            WHERE activo = true AND es_servicio = false AND stock_actual <= stock_minimo
        """)).scalar() or 0

        return DashboardResponse(
            ventas_hoy=ventas_hoy,
            ventas_mes=ventas_mes,
            cobrado_hoy=cobrado_hoy,
            por_cobrar=por_cobrar,
            stock_valorizado=stock_valorizado,
            alertas_stock=alertas_stock
        )

    def get_cuentas_cobrar(self) -> CuentasCobrar:
        today = date.today()

        # Total por cobrar
        total = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE estado = 'EMITIDA'
        """)).scalar() or Decimal("0")

        # Vencido
        vencido = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE estado = 'EMITIDA' AND fecha_vencimiento < :today
        """), {"today": today}).scalar() or Decimal("0")

        # Por vencer
        por_vencer = total - vencido

        # Antigüedad
        antiguedad = []
        rangos = [
            ("0-30 días", 0, 30),
            ("31-60 días", 31, 60),
            ("61-90 días", 61, 90),
            ("+90 días", 91, 9999)
        ]

        for rango_nombre, dias_desde, dias_hasta in rangos:
            fecha_desde = today - timedelta(days=dias_hasta)
            fecha_hasta = today - timedelta(days=dias_desde) if dias_desde > 0 else today

            monto = self.db.execute(text("""
                SELECT COALESCE(SUM(total), 0)
                FROM facturas
                WHERE estado = 'EMITIDA' AND fecha BETWEEN :fecha_desde AND :fecha_hasta
            """), {"fecha_desde": fecha_desde, "fecha_hasta": fecha_hasta}).scalar() or Decimal("0")

            antiguedad.append({"rango": rango_nombre, "monto": float(monto)})

        return CuentasCobrar(
            total=total,
            vencido=vencido,
            por_vencer=por_vencer,
            antiguedad=antiguedad
        )

    def get_cuentas_pagar(self) -> CuentasPagar:
        today = date.today()

        total = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas_compra
            WHERE estado = 'PENDIENTE'
        """)).scalar() or Decimal("0")

        vencido = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas_compra
            WHERE estado = 'PENDIENTE' AND fecha_vencimiento < :today
        """), {"today": today}).scalar() or Decimal("0")

        por_vencer = total - vencido

        return CuentasPagar(
            total=total,
            vencido=vencido,
            por_vencer=por_vencer
        )

    def get_kpis(self) -> KPIsResponse:
        # Ratio de solvencia (activo / pasivo)
        activo = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE estado = 'EMITIDA'
        """)).scalar() or Decimal("0")

        stock = self.db.execute(text("""
            SELECT COALESCE(SUM(stock_actual * precio_costo), 0)
            FROM productos
            WHERE activo = true AND es_servicio = false
        """)).scalar() or Decimal("0")

        pasivo = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas_compra
            WHERE estado = 'PENDIENTE'
        """)).scalar() or Decimal("0")

        solvencia = None
        if pasivo > 0:
            solvencia = (activo + stock) / pasivo

        # Días promedio de cobro
        dias_cobro = self.db.execute(text("""
            SELECT AVG(EXTRACT(DAY FROM (created_at - f.fecha)))
            FROM movimientos_caja mc
            JOIN facturas f ON mc.factura_venta_id = f.id
            WHERE mc.tipo = 'INGRESO' AND mc.factura_venta_id IS NOT NULL
        """)).scalar()

        return KPIsResponse(
            solvencia=solvencia,
            liquidez=solvencia,
            rotacion_stock=None,
            dias_cobro=Decimal(str(dias_cobro)) if dias_cobro else None,
            punto_equilibrio=None
        )
