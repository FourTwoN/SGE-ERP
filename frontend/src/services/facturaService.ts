import api from './api'
import { ApiResponse, PageResponse, Factura, MedioPago } from '../types'

export interface FacturaDetalleRequest {
  productoId: number
  descripcion?: string
  cantidad: number
  precioUnitario?: number
  descuento?: number
  alicuotaIva?: number
}

export interface FacturaRequest {
  tipo: string
  clienteId: number
  fecha?: string
  fechaVencimiento?: string
  descuento?: number
  observaciones?: string
  detalles: FacturaDetalleRequest[]
}

export const facturaService = {
  getAll: async (page = 0, size = 10): Promise<PageResponse<Factura>> => {
    const response = await api.get<ApiResponse<PageResponse<Factura>>>('/facturas', {
      params: { page, size },
    })
    return response.data.data
  },

  getById: async (id: number): Promise<Factura> => {
    const response = await api.get<ApiResponse<Factura>>(`/facturas/${id}`)
    return response.data.data
  },

  create: async (data: FacturaRequest): Promise<Factura> => {
    const response = await api.post<ApiResponse<Factura>>('/facturas', data)
    return response.data.data
  },

  emitir: async (id: number): Promise<Factura> => {
    const response = await api.post<ApiResponse<Factura>>(`/facturas/${id}/emitir`)
    return response.data.data
  },

  cobrar: async (id: number, medioPago: MedioPago, cuenta: string): Promise<Factura> => {
    const response = await api.post<ApiResponse<Factura>>(
      `/facturas/${id}/cobrar`,
      null,
      { params: { medioPago, cuenta } }
    )
    return response.data.data
  },

  anular: async (id: number): Promise<Factura> => {
    const response = await api.post<ApiResponse<Factura>>(`/facturas/${id}/anular`)
    return response.data.data
  },
}
