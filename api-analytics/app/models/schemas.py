from pydantic import BaseModel
from typing import List, Optional
from datetime import date
from decimal import Decimal


class DashboardResponse(BaseModel):
    ventas_hoy: Decimal
    ventas_mes: Decimal
    cobrado_hoy: Decimal
    por_cobrar: Decimal
    stock_valorizado: Decimal
    alertas_stock: int


class VentasResumen(BaseModel):
    total_ventas: Decimal
    cantidad_facturas: int
    ticket_promedio: Decimal
    evolucion: List[dict]


class TopProducto(BaseModel):
    producto_id: int
    producto_nombre: str
    cantidad: Decimal
    monto: Decimal


class TopCliente(BaseModel):
    cliente_id: int
    cliente_nombre: str
    cantidad_compras: int
    monto_total: Decimal


class RentabilidadResponse(BaseModel):
    ingresos: Decimal
    costos: Decimal
    gastos: Decimal
    rentabilidad_bruta: Decimal
    rentabilidad_neta: Decimal
    margen: Decimal


class CuentasCobrar(BaseModel):
    total: Decimal
    vencido: Decimal
    por_vencer: Decimal
    antiguedad: List[dict]


class CuentasPagar(BaseModel):
    total: Decimal
    vencido: Decimal
    por_vencer: Decimal


class FlujoCajaResponse(BaseModel):
    saldo_actual: Decimal
    proyeccion: List[dict]
    ingresos: List[dict]
    egresos: List[dict]


class KPIsResponse(BaseModel):
    solvencia: Optional[Decimal]
    liquidez: Optional[Decimal]
    rotacion_stock: Optional[Decimal]
    dias_cobro: Optional[Decimal]
    punto_equilibrio: Optional[Decimal]
