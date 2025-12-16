import axios from 'axios'
import { DashboardData, VentasResumen, TopProducto, TopCliente, Rentabilidad, CuentasCobrar, FlujoCaja, KPIs } from '../types/analytics'

const analyticsApi = axios.create({
  baseURL: '/api/analytics',
})

export const analyticsService = {
  getDashboard: async (): Promise<DashboardData> => {
    const response = await analyticsApi.get<DashboardData>('/dashboard')
    return response.data
  },

  getVentasResumen: async (periodo = 'mensual', anio = 2025): Promise<VentasResumen> => {
    const response = await analyticsApi.get<VentasResumen>('/ventas/resumen', {
      params: { periodo, anio },
    })
    return response.data
  },

  getTopProductos: async (limit = 10, periodo = 'mensual'): Promise<TopProducto[]> => {
    const response = await analyticsApi.get<TopProducto[]>('/ventas/top-productos', {
      params: { limit, periodo },
    })
    return response.data
  },

  getTopClientes: async (limit = 10, periodo = 'mensual'): Promise<TopCliente[]> => {
    const response = await analyticsApi.get<TopCliente[]>('/ventas/top-clientes', {
      params: { limit, periodo },
    })
    return response.data
  },

  getRentabilidad: async (periodo = 'mensual'): Promise<Rentabilidad> => {
    const response = await analyticsApi.get<Rentabilidad>('/rentabilidad', {
      params: { periodo },
    })
    return response.data
  },

  getCuentasCobrar: async (): Promise<CuentasCobrar> => {
    const response = await analyticsApi.get<CuentasCobrar>('/cuentas-cobrar')
    return response.data
  },

  getFlujoCaja: async (meses = 3): Promise<FlujoCaja> => {
    const response = await analyticsApi.get<FlujoCaja>('/flujo-caja', {
      params: { meses },
    })
    return response.data
  },

  getKPIs: async (): Promise<KPIs> => {
    const response = await analyticsApi.get<KPIs>('/kpis')
    return response.data
  },
}
