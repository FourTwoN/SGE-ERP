from sqlalchemy.orm import Session
from sqlalchemy import text
from datetime import date, timedelta
from decimal import Decimal
from typing import List

from app.models.schemas import VentasResumen, TopProducto, TopCliente


class VentasAnalyticsService:
    def __init__(self, db: Session):
        self.db = db

    def get_resumen(self, periodo: str, anio: int) -> VentasResumen:
        today = date.today()

        if periodo == "diario":
            fecha_desde = today - timedelta(days=30)
        elif periodo == "semanal":
            fecha_desde = today - timedelta(weeks=12)
        elif periodo == "mensual":
            fecha_desde = date(anio, 1, 1)
        else:  # anual
            fecha_desde = date(anio - 5, 1, 1)

        # Total de ventas
        total_ventas = self.db.execute(text("""
            SELECT COALESCE(SUM(total), 0)
            FROM facturas
            WHERE fecha >= :fecha_desde AND fecha <= :today
            AND estado NOT IN ('ANULADA', 'BORRADOR')
        """), {"fecha_desde": fecha_desde, "today": today}).scalar() or Decimal("0")

        # Cantidad de facturas
        cantidad_facturas = self.db.execute(text("""
            SELECT COUNT(*)
            FROM facturas
            WHERE fecha >= :fecha_desde AND fecha <= :today
            AND estado NOT IN ('ANULADA', 'BORRADOR')
        """), {"fecha_desde": fecha_desde, "today": today}).scalar() or 0

        # Ticket promedio
        ticket_promedio = Decimal("0")
        if cantidad_facturas > 0:
            ticket_promedio = total_ventas / cantidad_facturas

        # Evolución
        evolucion = self._get_evolucion(periodo, fecha_desde, today)

        return VentasResumen(
            total_ventas=total_ventas,
            cantidad_facturas=cantidad_facturas,
            ticket_promedio=ticket_promedio,
            evolucion=evolucion
        )

    def _get_evolucion(self, periodo: str, fecha_desde: date, fecha_hasta: date) -> List[dict]:
        if periodo == "diario":
            group_by = "fecha"
            format_sql = "fecha"
        elif periodo == "semanal":
            group_by = "DATE_TRUNC('week', fecha)"
            format_sql = "DATE_TRUNC('week', fecha)"
        elif periodo == "mensual":
            group_by = "DATE_TRUNC('month', fecha)"
            format_sql = "DATE_TRUNC('month', fecha)"
        else:
            group_by = "DATE_TRUNC('year', fecha)"
            format_sql = "DATE_TRUNC('year', fecha)"

        result = self.db.execute(text(f"""
            SELECT {format_sql} as periodo, COALESCE(SUM(total), 0) as monto
            FROM facturas
            WHERE fecha >= :fecha_desde AND fecha <= :fecha_hasta
            AND estado NOT IN ('ANULADA', 'BORRADOR')
            GROUP BY {group_by}
            ORDER BY periodo
        """), {"fecha_desde": fecha_desde, "fecha_hasta": fecha_hasta})

        return [{"periodo": str(row[0]), "monto": float(row[1])} for row in result]

    def get_top_productos(self, limit: int, periodo: str) -> List[TopProducto]:
        today = date.today()

        if periodo == "mensual":
            fecha_desde = today.replace(day=1)
        else:
            fecha_desde = date(today.year, 1, 1)

        result = self.db.execute(text("""
            SELECT
                p.id,
                p.nombre,
                SUM(fd.cantidad) as cantidad,
                SUM(fd.subtotal) as monto
            FROM factura_detalles fd
            JOIN productos p ON fd.producto_id = p.id
            JOIN facturas f ON fd.factura_id = f.id
            WHERE f.fecha >= :fecha_desde AND f.fecha <= :today
            AND f.estado NOT IN ('ANULADA', 'BORRADOR')
            GROUP BY p.id, p.nombre
            ORDER BY monto DESC
            LIMIT :limit
        """), {"fecha_desde": fecha_desde, "today": today, "limit": limit})

        return [
            TopProducto(
                producto_id=row[0],
                producto_nombre=row[1],
                cantidad=row[2] or Decimal("0"),
                monto=row[3] or Decimal("0")
            )
            for row in result
        ]

    def get_top_clientes(self, limit: int, periodo: str) -> List[TopCliente]:
        today = date.today()

        if periodo == "mensual":
            fecha_desde = today.replace(day=1)
        else:
            fecha_desde = date(today.year, 1, 1)

        result = self.db.execute(text("""
            SELECT
                c.id,
                c.razon_social,
                COUNT(f.id) as cantidad_compras,
                COALESCE(SUM(f.total), 0) as monto_total
            FROM facturas f
            JOIN clientes c ON f.cliente_id = c.id
            WHERE f.fecha >= :fecha_desde AND f.fecha <= :today
            AND f.estado NOT IN ('ANULADA', 'BORRADOR')
            GROUP BY c.id, c.razon_social
            ORDER BY monto_total DESC
            LIMIT :limit
        """), {"fecha_desde": fecha_desde, "today": today, "limit": limit})

        return [
            TopCliente(
                cliente_id=row[0],
                cliente_nombre=row[1],
                cantidad_compras=row[2] or 0,
                monto_total=row[3] or Decimal("0")
            )
            for row in result
        ]
