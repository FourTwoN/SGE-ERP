import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { Plus } from 'lucide-react'
import api from '../../services/api'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Table from '../../components/ui/Table'
import Loading from '../../components/ui/Loading'
import Badge from '../../components/ui/Badge'
import { FacturaCompra, ApiResponse, PageResponse, EstadoFactura } from '../../types'
import { format } from 'date-fns'

const estadoBadgeVariant: Record<EstadoFactura, 'success' | 'warning' | 'danger' | 'info' | 'default'> = {
  BORRADOR: 'default', EMITIDA: 'info', COBRADA: 'success', ANULADA: 'danger', PENDIENTE: 'warning', PAGADA: 'success',
}

export default function FacturasCompra() {
  const navigate = useNavigate()
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['facturas-compra', page],
    queryFn: async () => {
      const response = await api.get<ApiResponse<PageResponse<FacturaCompra>>>('/compras', { params: { page, size: 10 } })
      return response.data.data
    },
  })

  const formatCurrency = (value: number) => new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' }).format(value)

  const columns = [
    { header: 'Numero', accessor: 'numero' as keyof FacturaCompra },
    { header: 'Tipo', accessor: 'tipoComprobante' as keyof FacturaCompra },
    { header: 'Fecha', accessor: (f: FacturaCompra) => format(new Date(f.fecha), 'dd/MM/yyyy') },
    { header: 'Proveedor', accessor: (f: FacturaCompra) => f.proveedor?.razonSocial || '-' },
    { header: 'Total', accessor: (f: FacturaCompra) => formatCurrency(f.total) },
    { header: 'Estado', accessor: (f: FacturaCompra) => <Badge variant={estadoBadgeVariant[f.estado]}>{f.estado}</Badge> },
  ]

  if (isLoading) return <Loading text="Cargando facturas de compra..." />

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">Facturas de Compra</h1>
        <Button onClick={() => navigate('/compras/nueva')}>
          <Plus size={20} className="mr-2" />Nueva Factura
        </Button>
      </div>

      <Card>
        <Table columns={columns} data={data?.content || []} keyExtractor={(f) => f.id} onRowClick={(f) => navigate(`/compras/${f.id}`)} />
        {data && data.totalPages > 1 && (
          <div className="flex justify-between items-center mt-4 pt-4 border-t">
            <span className="text-sm text-gray-500">Mostrando {data.content.length} de {data.totalElements}</span>
            <div className="flex gap-2">
              <Button variant="secondary" size="sm" onClick={() => setPage(page - 1)} disabled={page === 0}>Anterior</Button>
              <Button variant="secondary" size="sm" onClick={() => setPage(page + 1)} disabled={data.last}>Siguiente</Button>
            </div>
          </div>
        )}
      </Card>
    </div>
  )
}
