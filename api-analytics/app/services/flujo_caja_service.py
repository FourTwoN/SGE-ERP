from sqlalchemy.orm import Session
from sqlalchemy import text
from datetime import date, timedelta
from dateutil.relativedelta import relativedelta
from decimal import Decimal
from typing import List, Dict

from app.models.schemas import FlujoCajaResponse


class FlujoCajaService:
    def __init__(self, db: Session):
        self.db = db

    def get_flujo_caja(self, meses: int) -> FlujoCajaResponse:
        today = date.today()

        # Saldo actual
        saldo_actual = self.db.execute(text("""
            SELECT COALESCE(
                SUM(CASE WHEN tipo = 'INGRESO' THEN monto ELSE -monto END),
                0
            )
            FROM movimientos_caja
        """)).scalar() or Decimal("0")

        # Ingresos históricos por mes (últimos 6 meses)
        ingresos = self._get_movimientos_por_mes("INGRESO", 6)

        # Egresos históricos por mes
        egresos = self._get_movimientos_por_mes("EGRESO", 6)

        # Proyección
        proyeccion = self._calcular_proyeccion(saldo_actual, meses)

        return FlujoCajaResponse(
            saldo_actual=saldo_actual,
            proyeccion=proyeccion,
            ingresos=ingresos,
            egresos=egresos
        )

    def _get_movimientos_por_mes(self, tipo: str, meses: int) -> List[Dict]:
        today = date.today()
        fecha_desde = today - relativedelta(months=meses)

        result = self.db.execute(text("""
            SELECT
                DATE_TRUNC('month', fecha) as mes,
                COALESCE(SUM(monto), 0) as monto
            FROM movimientos_caja
            WHERE fecha >= :fecha_desde AND fecha <= :today
            AND tipo = :tipo
            GROUP BY DATE_TRUNC('month', fecha)
            ORDER BY mes
        """), {"fecha_desde": fecha_desde, "today": today, "tipo": tipo})

        return [{"mes": str(row[0])[:7], "monto": float(row[1])} for row in result]

    def _calcular_proyeccion(self, saldo_actual: Decimal, meses: int) -> List[Dict]:
        today = date.today()

        # Calcular promedio de ingresos y egresos de los últimos 3 meses
        fecha_desde = today - relativedelta(months=3)

        promedio_ingresos = self.db.execute(text("""
            SELECT COALESCE(AVG(monthly_total), 0) FROM (
                SELECT SUM(monto) as monthly_total
                FROM movimientos_caja
                WHERE fecha >= :fecha_desde AND tipo = 'INGRESO'
                GROUP BY DATE_TRUNC('month', fecha)
            ) as monthly_ingresos
        """), {"fecha_desde": fecha_desde}).scalar() or Decimal("0")

        promedio_egresos = self.db.execute(text("""
            SELECT COALESCE(AVG(monthly_total), 0) FROM (
                SELECT SUM(monto) as monthly_total
                FROM movimientos_caja
                WHERE fecha >= :fecha_desde AND tipo = 'EGRESO'
                GROUP BY DATE_TRUNC('month', fecha)
            ) as monthly_egresos
        """), {"fecha_desde": fecha_desde}).scalar() or Decimal("0")

        # Agregar cuentas por cobrar y pagar programadas
        por_cobrar = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE estado = 'EMITIDA'
        """)).scalar() or Decimal("0")

        por_pagar = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas_compra
            WHERE estado = 'PENDIENTE'
        """)).scalar() or Decimal("0")

        # Proyectar
        proyeccion = []
        saldo = saldo_actual

        for i in range(meses):
            mes_futuro = today + relativedelta(months=i + 1)
            mes_str = mes_futuro.strftime("%Y-%m")

            # En el primer mes, considerar cobranzas y pagos pendientes
            ingresos_mes = promedio_ingresos
            egresos_mes = promedio_egresos

            if i == 0:
                ingresos_mes = ingresos_mes + (por_cobrar * Decimal("0.3"))  # 30% de cobranza estimada
                egresos_mes = egresos_mes + (por_pagar * Decimal("0.3"))  # 30% de pagos estimados

            saldo = saldo + ingresos_mes - egresos_mes

            proyeccion.append({
                "mes": mes_str,
                "saldo_proyectado": float(saldo),
                "ingresos_estimados": float(ingresos_mes),
                "egresos_estimados": float(egresos_mes)
            })

        return proyeccion
