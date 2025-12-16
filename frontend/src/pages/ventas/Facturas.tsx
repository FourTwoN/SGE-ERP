import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { Plus } from 'lucide-react'
import { facturaService } from '../../services/facturaService'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Table from '../../components/ui/Table'
import Loading from '../../components/ui/Loading'
import Badge from '../../components/ui/Badge'
import { Factura, EstadoFactura } from '../../types'
import { format } from 'date-fns'

const estadoBadgeVariant: Record<EstadoFactura, 'success' | 'warning' | 'danger' | 'info' | 'default'> = {
  BORRADOR: 'default',
  EMITIDA: 'info',
  COBRADA: 'success',
  ANULADA: 'danger',
  PENDIENTE: 'warning',
  PAGADA: 'success',
}

export default function Facturas() {
  const navigate = useNavigate()
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['facturas', page],
    queryFn: () => facturaService.getAll(page, 10),
  })

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
    }).format(value)
  }

  const columns = [
    { header: 'Numero', accessor: 'numeroCompleto' as keyof Factura },
    {
      header: 'Fecha',
      accessor: (factura: Factura) => format(new Date(factura.fecha), 'dd/MM/yyyy'),
    },
    {
      header: 'Cliente',
      accessor: (factura: Factura) => factura.cliente?.razonSocial || '-',
    },
    {
      header: 'Total',
      accessor: (factura: Factura) => formatCurrency(factura.total),
    },
    {
      header: 'Estado',
      accessor: (factura: Factura) => (
        <Badge variant={estadoBadgeVariant[factura.estado]}>
          {factura.estado}
        </Badge>
      ),
    },
  ]

  if (isLoading) {
    return <Loading text="Cargando facturas..." />
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">Facturas de Venta</h1>
        <Button onClick={() => navigate('/facturas/nueva')}>
          <Plus size={20} className="mr-2" />
          Nueva Factura
        </Button>
      </div>

      <Card>
        <Table
          columns={columns}
          data={data?.content || []}
          keyExtractor={(factura) => factura.id}
          onRowClick={(factura) => navigate(`/facturas/${factura.id}`)}
        />

        {data && data.totalPages > 1 && (
          <div className="flex justify-between items-center mt-4 pt-4 border-t">
            <span className="text-sm text-gray-500">
              Mostrando {data.content.length} de {data.totalElements} resultados
            </span>
            <div className="flex gap-2">
              <Button
                variant="secondary"
                size="sm"
                onClick={() => setPage(page - 1)}
                disabled={page === 0}
              >
                Anterior
              </Button>
              <Button
                variant="secondary"
                size="sm"
                onClick={() => setPage(page + 1)}
                disabled={data.last}
              >
                Siguiente
              </Button>
            </div>
          </div>
        )}
      </Card>
    </div>
  )
}
