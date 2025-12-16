import { useNavigate, useParams } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, Send, CreditCard, XCircle } from 'lucide-react'
import { facturaService } from '../../services/facturaService'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Loading from '../../components/ui/Loading'
import Badge from '../../components/ui/Badge'
import { format } from 'date-fns'
import { EstadoFactura } from '../../types'

const estadoBadgeVariant: Record<EstadoFactura, 'success' | 'warning' | 'danger' | 'info' | 'default'> = {
  BORRADOR: 'default',
  EMITIDA: 'info',
  COBRADA: 'success',
  ANULADA: 'danger',
  PENDIENTE: 'warning',
  PAGADA: 'success',
}

export default function FacturaForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  const { data: factura, isLoading } = useQuery({
    queryKey: ['factura', id],
    queryFn: () => facturaService.getById(Number(id)),
    enabled: !!id,
  })

  const emitirMutation = useMutation({
    mutationFn: () => facturaService.emitir(Number(id)),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['factura', id] })
      queryClient.invalidateQueries({ queryKey: ['facturas'] })
    },
  })

  const cobrarMutation = useMutation({
    mutationFn: () => facturaService.cobrar(Number(id), 'EFECTIVO', 'CAJA'),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['factura', id] })
      queryClient.invalidateQueries({ queryKey: ['facturas'] })
    },
  })

  const anularMutation = useMutation({
    mutationFn: () => facturaService.anular(Number(id)),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['factura', id] })
      queryClient.invalidateQueries({ queryKey: ['facturas'] })
    },
  })

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
    }).format(value)
  }

  if (isLoading) {
    return <Loading text="Cargando factura..." />
  }

  if (!factura) {
    return <div>Factura no encontrada</div>
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Button variant="ghost" onClick={() => navigate('/facturas')}>
            <ArrowLeft size={20} />
          </Button>
          <h1 className="text-2xl font-bold text-gray-900">
            Factura {factura.numeroCompleto}
          </h1>
          <Badge variant={estadoBadgeVariant[factura.estado]}>{factura.estado}</Badge>
        </div>

        <div className="flex gap-2">
          {factura.estado === 'BORRADOR' && (
            <Button onClick={() => emitirMutation.mutate()} loading={emitirMutation.isPending}>
              <Send size={20} className="mr-2" />
              Emitir
            </Button>
          )}
          {factura.estado === 'EMITIDA' && (
            <Button onClick={() => cobrarMutation.mutate()} loading={cobrarMutation.isPending}>
              <CreditCard size={20} className="mr-2" />
              Cobrar
            </Button>
          )}
          {factura.estado !== 'ANULADA' && (
            <Button
              variant="danger"
              onClick={() => {
                if (confirm('Esta seguro de anular esta factura?')) {
                  anularMutation.mutate()
                }
              }}
              loading={anularMutation.isPending}
            >
              <XCircle size={20} className="mr-2" />
              Anular
            </Button>
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <Card title="Datos de la Factura">
          <dl className="space-y-3">
            <div className="flex justify-between">
              <dt className="text-gray-500">Tipo:</dt>
              <dd className="font-medium">Factura {factura.tipo}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-gray-500">Fecha:</dt>
              <dd className="font-medium">{format(new Date(factura.fecha), 'dd/MM/yyyy')}</dd>
            </div>
            {factura.fechaVencimiento && (
              <div className="flex justify-between">
                <dt className="text-gray-500">Vencimiento:</dt>
                <dd className="font-medium">{format(new Date(factura.fechaVencimiento), 'dd/MM/yyyy')}</dd>
              </div>
            )}
          </dl>
        </Card>

        <Card title="Cliente">
          <dl className="space-y-3">
            <div className="flex justify-between">
              <dt className="text-gray-500">Razon Social:</dt>
              <dd className="font-medium">{factura.cliente.razonSocial}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-gray-500">CUIT:</dt>
              <dd className="font-medium">{factura.cliente.cuit}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-gray-500">Condicion IVA:</dt>
              <dd className="font-medium">{factura.cliente.condicionIva.replace('_', ' ')}</dd>
            </div>
          </dl>
        </Card>
      </div>

      <Card title="Detalle">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200">
            <thead>
              <tr>
                <th className="px-4 py-3 bg-gray-50 text-left text-xs font-medium text-gray-500 uppercase">Codigo</th>
                <th className="px-4 py-3 bg-gray-50 text-left text-xs font-medium text-gray-500 uppercase">Descripcion</th>
                <th className="px-4 py-3 bg-gray-50 text-right text-xs font-medium text-gray-500 uppercase">Cantidad</th>
                <th className="px-4 py-3 bg-gray-50 text-right text-xs font-medium text-gray-500 uppercase">Precio Unit.</th>
                <th className="px-4 py-3 bg-gray-50 text-right text-xs font-medium text-gray-500 uppercase">IVA</th>
                <th className="px-4 py-3 bg-gray-50 text-right text-xs font-medium text-gray-500 uppercase">Subtotal</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200">
              {factura.detalles.map((detalle) => (
                <tr key={detalle.id}>
                  <td className="px-4 py-3 text-sm">{detalle.productoCodigo}</td>
                  <td className="px-4 py-3 text-sm">{detalle.descripcion}</td>
                  <td className="px-4 py-3 text-sm text-right">{detalle.cantidad}</td>
                  <td className="px-4 py-3 text-sm text-right">{formatCurrency(detalle.precioUnitario)}</td>
                  <td className="px-4 py-3 text-sm text-right">{detalle.alicuotaIva}%</td>
                  <td className="px-4 py-3 text-sm text-right font-medium">{formatCurrency(detalle.subtotal)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="mt-4 pt-4 border-t">
          <div className="flex justify-end">
            <div className="w-64 space-y-2">
              <div className="flex justify-between">
                <span className="text-gray-500">Subtotal:</span>
                <span>{formatCurrency(factura.subtotal)}</span>
              </div>
              {factura.descuento > 0 && (
                <div className="flex justify-between text-red-500">
                  <span>Descuento:</span>
                  <span>-{formatCurrency(factura.descuento)}</span>
                </div>
              )}
              <div className="flex justify-between">
                <span className="text-gray-500">IVA 21%:</span>
                <span>{formatCurrency(factura.iva21)}</span>
              </div>
              {factura.iva105 > 0 && (
                <div className="flex justify-between">
                  <span className="text-gray-500">IVA 10.5%:</span>
                  <span>{formatCurrency(factura.iva105)}</span>
                </div>
              )}
              <div className="flex justify-between text-lg font-bold pt-2 border-t">
                <span>Total:</span>
                <span>{formatCurrency(factura.total)}</span>
              </div>
            </div>
          </div>
        </div>
      </Card>
    </div>
  )
}
