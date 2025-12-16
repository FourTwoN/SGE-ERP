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
import { MovimientoCaja, SaldoCuenta, ApiResponse, PageResponse, TipoMovimientoCaja } from '../../types'
import { format } from 'date-fns'

const tipoBadgeVariant: Record<TipoMovimientoCaja, 'success' | 'danger'> = {
  INGRESO: 'success', EGRESO: 'danger',
}

export default function Caja() {
  const navigate = useNavigate()
  const [page, setPage] = useState(0)

  const { data: movimientos, isLoading: loadingMov } = useQuery({
    queryKey: ['movimientos-caja', page],
    queryFn: async () => {
      const response = await api.get<ApiResponse<PageResponse<MovimientoCaja>>>('/tesoreria/movimientos', { params: { page, size: 10 } })
      return response.data.data
    },
  })

  const { data: saldos, isLoading: loadingSaldos } = useQuery({
    queryKey: ['saldos-cuentas'],
    queryFn: async () => {
      const response = await api.get<ApiResponse<SaldoCuenta[]>>('/tesoreria/saldos')
      return response.data.data
    },
  })

  const formatCurrency = (value: number) => new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' }).format(value)

  const columns = [
    { header: 'Fecha', accessor: (m: MovimientoCaja) => format(new Date(m.fecha), 'dd/MM/yyyy') },
    { header: 'Tipo', accessor: (m: MovimientoCaja) => <Badge variant={tipoBadgeVariant[m.tipo]}>{m.tipo}</Badge> },
    { header: 'Medio', accessor: (m: MovimientoCaja) => m.medioPago.replace('_', ' ') },
    { header: 'Monto', accessor: (m: MovimientoCaja) => formatCurrency(m.monto) },
    { header: 'Cuenta', accessor: 'cuenta' as keyof MovimientoCaja },
    { header: 'Descripcion', accessor: 'descripcion' as keyof MovimientoCaja },
  ]

  if (loadingMov || loadingSaldos) return <Loading text="Cargando tesoreria..." />

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">Tesoreria</h1>
        <Button onClick={() => navigate('/tesoreria/movimiento')}><Plus size={20} className="mr-2" />Nuevo Movimiento</Button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {saldos?.map((s) => (
          <Card key={s.cuenta}>
            <div className="text-center">
              <p className="text-2xl font-bold text-primary-500">{formatCurrency(s.saldo)}</p>
              <p className="text-gray-500">{s.cuenta}</p>
            </div>
          </Card>
        ))}
      </div>

      <Card title="Movimientos">
        <Table columns={columns} data={movimientos?.content || []} keyExtractor={(m) => m.id} />
        {movimientos && movimientos.totalPages > 1 && (
          <div className="flex justify-between items-center mt-4 pt-4 border-t">
            <span className="text-sm text-gray-500">Mostrando {movimientos.content.length} de {movimientos.totalElements}</span>
            <div className="flex gap-2">
              <Button variant="secondary" size="sm" onClick={() => setPage(page - 1)} disabled={page === 0}>Anterior</Button>
              <Button variant="secondary" size="sm" onClick={() => setPage(page + 1)} disabled={movimientos.last}>Siguiente</Button>
            </div>
          </div>
        )}
      </Card>
    </div>
  )
}
