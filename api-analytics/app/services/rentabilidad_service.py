from sqlalchemy.orm import Session
from sqlalchemy import text
from datetime import date
from decimal import Decimal

from app.models.schemas import RentabilidadResponse


class RentabilidadService:
    def __init__(self, db: Session):
        self.db = db

    def get_rentabilidad(self, periodo: str) -> RentabilidadResponse:
        today = date.today()

        if periodo == "mensual":
            fecha_desde = today.replace(day=1)
        elif periodo == "trimestral":
            month = ((today.month - 1) // 3) * 3 + 1
            fecha_desde = date(today.year, month, 1)
        else:  # anual
            fecha_desde = date(today.year, 1, 1)

        # Ingresos (ventas cobradas)
        ingresos = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE fecha >= :fecha_desde AND fecha <= :today
            AND estado IN ('COBRADA', 'EMITIDA')
        """), {"fecha_desde": fecha_desde, "today": today}).scalar() or Decimal("0")

        # Costos (costo de productos vendidos)
        costos = self.db.execute(text("""
            SELECT COALESCE(SUM(fd.cantidad * p.precio_costo), 0)
            FROM factura_detalles fd
            JOIN productos p ON fd.producto_id = p.id
            JOIN facturas f ON fd.factura_id = f.id
            WHERE f.fecha >= :fecha_desde AND f.fecha <= :today
            AND f.estado IN ('COBRADA', 'EMITIDA')
        """), {"fecha_desde": fecha_desde, "today": today}).scalar() or Decimal("0")

        # Gastos (egresos que no son pagos a proveedores)
        gastos = self.db.execute(text("""
            SELECT COALESCE(SUM(monto), 0)
            FROM movimientos_caja
            WHERE fecha >= :fecha_desde AND fecha <= :today
            AND tipo = 'EGRESO'
            AND factura_compra_id IS NULL
        """), {"fecha_desde": fecha_desde, "today": today}).scalar() or Decimal("0")

        # Calculos
        rentabilidad_bruta = ingresos - costos
        rentabilidad_neta = rentabilidad_bruta - gastos
        margen = Decimal("0")
        if ingresos > 0:
            margen = (rentabilidad_neta / ingresos) * 100

        return RentabilidadResponse(
            ingresos=ingresos,
            costos=costos,
            gastos=gastos,
            rentabilidad_bruta=rentabilidad_bruta,
            rentabilidad_neta=rentabilidad_neta,
            margen=margen.quantize(Decimal("0.01"))
        )
