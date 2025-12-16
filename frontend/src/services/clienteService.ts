import api from './api'
import { ApiResponse, PageResponse, Cliente } from '../types'

export interface ClienteRequest {
  razonSocial: string
  cuit: string
  direccion?: string
  telefono?: string
  email?: string
  condicionIva: string
}

export const clienteService = {
  getAll: async (page = 0, size = 10): Promise<PageResponse<Cliente>> => {
    const response = await api.get<ApiResponse<PageResponse<Cliente>>>('/clientes', {
      params: { page, size },
    })
    return response.data.data
  },

  search: async (query: string, page = 0, size = 10): Promise<PageResponse<Cliente>> => {
    const response = await api.get<ApiResponse<PageResponse<Cliente>>>('/clientes/buscar', {
      params: { q: query, page, size },
    })
    return response.data.data
  },

  getById: async (id: number): Promise<Cliente> => {
    const response = await api.get<ApiResponse<Cliente>>(`/clientes/${id}`)
    return response.data.data
  },

  create: async (data: ClienteRequest): Promise<Cliente> => {
    const response = await api.post<ApiResponse<Cliente>>('/clientes', data)
    return response.data.data
  },

  update: async (id: number, data: ClienteRequest): Promise<Cliente> => {
    const response = await api.put<ApiResponse<Cliente>>(`/clientes/${id}`, data)
    return response.data.data
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/clientes/${id}`)
  },
}
