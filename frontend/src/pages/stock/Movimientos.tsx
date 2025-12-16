import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import api from '../../services/api'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Table from '../../components/ui/Table'
import Loading from '../../components/ui/Loading'
import Badge from '../../components/ui/Badge'
import { MovimientoStock, ApiResponse, PageResponse, TipoMovimientoStock } from '../../types'
import { format } from 'date-fns'

const tipoBadgeVariant: Record<TipoMovimientoStock, 'success' | 'warning' | 'danger' | 'info' | 'default'> = {
  ENTRADA: 'success', SALIDA: 'danger', AJUSTE_POSITIVO: 'info', AJUSTE_NEGATIVO: 'warning',
}

export default function Movimientos() {
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['movimientos-stock', page],
    queryFn: async () => {
      const response = await api.get<ApiResponse<PageResponse<MovimientoStock>>>('/stock/movimientos', { params: { page, size: 10 } })
      return response.data.data
    },
  })

  const columns = [
    { header: 'Fecha', accessor: (m: MovimientoStock) => format(new Date(m.fecha), 'dd/MM/yyyy HH:mm') },
    { header: 'Producto', accessor: (m: MovimientoStock) => `${m.productoCodigo} - ${m.productoNombre}` },
    { header: 'Tipo', accessor: (m: MovimientoStock) => <Badge variant={tipoBadgeVariant[m.tipo]}>{m.tipo.replace('_', ' ')}</Badge> },
    { header: 'Cantidad', accessor: 'cantidad' as keyof MovimientoStock },
    { header: 'Stock Ant.', accessor: 'stockAnterior' as keyof MovimientoStock },
    { header: 'Stock Post.', accessor: 'stockPosterior' as keyof MovimientoStock },
    { header: 'Referencia', accessor: 'documentoReferencia' as keyof MovimientoStock },
  ]

  if (isLoading) return <Loading text="Cargando movimientos..." />

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Movimientos de Stock</h1>

      <Card>
        <Table columns={columns} data={data?.content || []} keyExtractor={(m) => m.id} />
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
