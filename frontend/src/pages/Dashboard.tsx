import { useQuery } from '@tanstack/react-query'
import {
  DollarSign,
  TrendingUp,
  Package,
  AlertTriangle,
  CreditCard,
  FileText,
} from 'lucide-react'
import Card from '../components/ui/Card'
import Loading from '../components/ui/Loading'
import { analyticsService } from '../services/analyticsService'
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  BarChart,
  Bar,
} from 'recharts'

export default function Dashboard() {
  const { data: dashboard, isLoading: loadingDashboard } = useQuery({
    queryKey: ['dashboard'],
    queryFn: analyticsService.getDashboard,
  })

  const { data: ventasResumen, isLoading: loadingVentas } = useQuery({
    queryKey: ['ventas-resumen'],
    queryFn: () => analyticsService.getVentasResumen('mensual', 2025),
  })

  const { data: topProductos } = useQuery({
    queryKey: ['top-productos'],
    queryFn: () => analyticsService.getTopProductos(5),
  })

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
    }).format(value)
  }

  if (loadingDashboard || loadingVentas) {
    return <Loading text="Cargando dashboard..." />
  }

  const kpiCards = [
    {
      title: 'Ventas Hoy',
      value: formatCurrency(dashboard?.ventas_hoy || 0),
      icon: <DollarSign className="text-green-500" />,
      color: 'bg-green-50',
    },
    {
      title: 'Ventas del Mes',
      value: formatCurrency(dashboard?.ventas_mes || 0),
      icon: <TrendingUp className="text-blue-500" />,
      color: 'bg-blue-50',
    },
    {
      title: 'Por Cobrar',
      value: formatCurrency(dashboard?.por_cobrar || 0),
      icon: <CreditCard className="text-orange-500" />,
      color: 'bg-orange-50',
    },
    {
      title: 'Stock Valorizado',
      value: formatCurrency(dashboard?.stock_valorizado || 0),
      icon: <Package className="text-purple-500" />,
      color: 'bg-purple-50',
    },
    {
      title: 'Alertas Stock',
      value: dashboard?.alertas_stock?.toString() || '0',
      icon: <AlertTriangle className="text-red-500" />,
      color: 'bg-red-50',
    },
    {
      title: 'Cobrado Hoy',
      value: formatCurrency(dashboard?.cobrado_hoy || 0),
      icon: <FileText className="text-teal-500" />,
      color: 'bg-teal-50',
    },
  ]

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4">
        {kpiCards.map((kpi, index) => (
          <div key={index} className={`${kpi.color} rounded-lg p-4`}>
            <div className="flex items-center justify-between">
              {kpi.icon}
            </div>
            <p className="text-2xl font-bold mt-2">{kpi.value}</p>
            <p className="text-sm text-gray-600">{kpi.title}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Evolucion de Ventas */}
        <Card title="Evolucion de Ventas">
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={ventasResumen?.evolucion || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="periodo" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip formatter={(value: number) => formatCurrency(value)} />
                <Line
                  type="monotone"
                  dataKey="monto"
                  stroke="#1a4d3e"
                  strokeWidth={2}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </Card>

        {/* Top Productos */}
        <Card title="Top 5 Productos">
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={topProductos || []} layout="vertical">
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis type="number" tick={{ fontSize: 12 }} />
                <YAxis
                  dataKey="producto_nombre"
                  type="category"
                  tick={{ fontSize: 11 }}
                  width={100}
                />
                <Tooltip formatter={(value: number) => formatCurrency(value)} />
                <Bar dataKey="monto" fill="#1a4d3e" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>
      </div>

      {/* Resumen de Ventas */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card>
          <div className="text-center">
            <p className="text-3xl font-bold text-primary-500">
              {formatCurrency(ventasResumen?.total_ventas || 0)}
            </p>
            <p className="text-gray-500">Total Ventas</p>
          </div>
        </Card>
        <Card>
          <div className="text-center">
            <p className="text-3xl font-bold text-primary-500">
              {ventasResumen?.cantidad_facturas || 0}
            </p>
            <p className="text-gray-500">Facturas Emitidas</p>
          </div>
        </Card>
        <Card>
          <div className="text-center">
            <p className="text-3xl font-bold text-primary-500">
              {formatCurrency(ventasResumen?.ticket_promedio || 0)}
            </p>
            <p className="text-gray-500">Ticket Promedio</p>
          </div>
        </Card>
      </div>
    </div>
  )
}
