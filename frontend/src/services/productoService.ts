import api from './api'
import { ApiResponse, PageResponse, Producto } from '../types'

export interface ProductoRequest {
  codigo: string
  nombre: string
  descripcion?: string
  precioVenta: number
  precioCosto: number
  stockMinimo?: number
  unidadMedida: string
  esServicio?: boolean
}

export const productoService = {
  getAll: async (page = 0, size = 10): Promise<PageResponse<Producto>> => {
    const response = await api.get<ApiResponse<PageResponse<Producto>>>('/productos', {
      params: { page, size },
    })
    return response.data.data
  },

  search: async (query: string, page = 0, size = 10): Promise<PageResponse<Producto>> => {
    const response = await api.get<ApiResponse<PageResponse<Producto>>>('/productos/buscar', {
      params: { q: query, page, size },
    })
    return response.data.data
  },

  getById: async (id: number): Promise<Producto> => {
    const response = await api.get<ApiResponse<Producto>>(`/productos/${id}`)
    return response.data.data
  },

  getStockBajo: async (): Promise<Producto[]> => {
    const response = await api.get<ApiResponse<Producto[]>>('/productos/stock-bajo')
    return response.data.data
  },

  create: async (data: ProductoRequest): Promise<Producto> => {
    const response = await api.post<ApiResponse<Producto>>('/productos', data)
    return response.data.data
  },

  update: async (id: number, data: ProductoRequest): Promise<Producto> => {
    const response = await api.put<ApiResponse<Producto>>(`/productos/${id}`, data)
    return response.data.data
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/productos/${id}`)
  },
}
