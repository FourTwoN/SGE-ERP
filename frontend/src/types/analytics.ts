export interface DashboardData {
  ventas_hoy: number
  ventas_mes: number
  cobrado_hoy: number
  por_cobrar: number
  stock_valorizado: number
  alertas_stock: number
}

export interface VentasResumen {
  total_ventas: number
  cantidad_facturas: number
  ticket_promedio: number
  evolucion: { periodo: string; monto: number }[]
}

export interface TopProducto {
  producto_id: number
  producto_nombre: string
  cantidad: number
  monto: number
}

export interface TopCliente {
  cliente_id: number
  cliente_nombre: string
  cantidad_compras: number
  monto_total: number
}

export interface Rentabilidad {
  ingresos: number
  costos: number
  gastos: number
  rentabilidad_bruta: number
  rentabilidad_neta: number
  margen: number
}

export interface CuentasCobrar {
  total: number
  vencido: number
  por_vencer: number
  antiguedad: { rango: string; monto: number }[]
}

export interface FlujoCaja {
  saldo_actual: number
  proyeccion: {
    mes: string
    saldo_proyectado: number
    ingresos_estimados: number
    egresos_estimados: number
  }[]
  ingresos: { mes: string; monto: number }[]
  egresos: { mes: string; monto: number }[]
}

export interface KPIs {
  solvencia?: number
  liquidez?: number
  rotacion_stock?: number
  dias_cobro?: number
  punto_equilibrio?: number
}
