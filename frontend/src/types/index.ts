export interface ApiResponse<T> {
  success: boolean
  message?: string
  data: T
  timestamp?: string
}

export interface PageResponse<T> {
  content: T[]
  pageNumber: number
  pageSize: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}

export interface Usuario {
  id: number
  email: string
  nombre: string
  rol: string
}

export interface LoginResponse {
  token: string
  tipo: string
  expiraEn: number
  usuario: Usuario
}

export interface Cliente {
  id: number
  razonSocial: string
  cuit: string
  direccion?: string
  telefono?: string
  email?: string
  condicionIva: CondicionIva
  activo: boolean
  createdAt: string
}

export interface Proveedor {
  id: number
  razonSocial: string
  cuit: string
  direccion?: string
  telefono?: string
  email?: string
  condicionIva: CondicionIva
  activo: boolean
  createdAt: string
}

export interface Producto {
  id: number
  codigo: string
  nombre: string
  descripcion?: string
  precioVenta: number
  precioCosto: number
  stockActual: number
  stockMinimo: number
  unidadMedida: UnidadMedida
  esServicio: boolean
  activo: boolean
  stockBajo: boolean
  createdAt: string
}

export interface Factura {
  id: number
  tipo: TipoFactura
  puntoVenta: string
  numero: string
  numeroCompleto: string
  fecha: string
  fechaVencimiento?: string
  cliente: Cliente
  subtotal: number
  descuento: number
  subtotalNeto: number
  iva21: number
  iva105: number
  total: number
  estado: EstadoFactura
  observaciones?: string
  detalles: FacturaDetalle[]
  createdAt: string
}

export interface FacturaDetalle {
  id: number
  productoId: number
  productoCodigo: string
  productoNombre: string
  descripcion: string
  cantidad: number
  precioUnitario: number
  descuento: number
  subtotal: number
  alicuotaIva: number
}

export interface FacturaCompra {
  id: number
  tipoComprobante: string
  numero: string
  fecha: string
  fechaVencimiento?: string
  proveedor: Proveedor
  subtotal: number
  iva: number
  total: number
  estado: EstadoFactura
  detalles: FacturaCompraDetalle[]
  createdAt: string
}

export interface FacturaCompraDetalle {
  id: number
  productoId?: number
  productoCodigo?: string
  productoNombre?: string
  descripcion: string
  cantidad: number
  precioUnitario: number
  subtotal: number
  alicuotaIva: number
}

export interface MovimientoStock {
  id: number
  productoId: number
  productoCodigo: string
  productoNombre: string
  tipo: TipoMovimientoStock
  cantidad: number
  stockAnterior: number
  stockPosterior: number
  documentoReferencia?: string
  motivo?: string
  fecha: string
}

export interface MovimientoCaja {
  id: number
  fecha: string
  tipo: TipoMovimientoCaja
  medioPago: MedioPago
  monto: number
  cuenta: string
  descripcion?: string
  documentoReferencia?: string
  facturaVentaId?: number
  facturaCompraId?: number
  createdAt: string
}

export interface SaldoCuenta {
  cuenta: string
  saldo: number
}

export type CondicionIva = 'RESPONSABLE_INSCRIPTO' | 'MONOTRIBUTO' | 'CONSUMIDOR_FINAL' | 'EXENTO'
export type TipoFactura = 'A' | 'B' | 'C'
export type EstadoFactura = 'BORRADOR' | 'EMITIDA' | 'COBRADA' | 'ANULADA' | 'PENDIENTE' | 'PAGADA'
export type TipoMovimientoStock = 'ENTRADA' | 'SALIDA' | 'AJUSTE_POSITIVO' | 'AJUSTE_NEGATIVO'
export type TipoMovimientoCaja = 'INGRESO' | 'EGRESO'
export type MedioPago = 'EFECTIVO' | 'TRANSFERENCIA' | 'CHEQUE' | 'TARJETA_CREDITO' | 'TARJETA_DEBITO'
export type UnidadMedida = 'UNIDAD' | 'KG' | 'LITRO' | 'METRO' | 'M2' | 'M3' | 'HORA' | 'SERVICIO'
