import { useNavigate, useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { ArrowLeft } from 'lucide-react'
import api from '../../services/api'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Loading from '../../components/ui/Loading'
import Badge from '../../components/ui/Badge'
import { FacturaCompra, ApiResponse, EstadoFactura } from '../../types'
import { format } from 'date-fns'

const estadoBadgeVariant: Record<EstadoFactura, 'success' | 'warning' | 'danger' | 'info' | 'default'> = {
  BORRADOR: 'default', EMITIDA: 'info', COBRADA: 'success', ANULADA: 'danger', PENDIENTE: 'warning', PAGADA: 'success',
}

export default function FacturaCompraForm() {
  const { id } = useParams()
  const navigate = useNavigate()

  const { data: factura, isLoading } = useQuery({
    queryKey: ['factura-compra', id],
    queryFn: async () => {
      const response = await api.get<ApiResponse<FacturaCompra>>(`/compras/${id}`)
      return response.data.data
    },
    enabled: !!id,
  })

  const formatCurrency = (value: number) => new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' }).format(value)

  if (isLoading) return <Loading text="Cargando factura..." />
  if (!factura) return <div>Factura no encontrada</div>

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" onClick={() => navigate('/compras')}><ArrowLeft size={20} /></Button>
        <h1 className="text-2xl font-bold text-gray-900">Factura Compra {factura.numero}</h1>
        <Badge variant={estadoBadgeVariant[factura.estado]}>{factura.estado}</Badge>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <Card title="Datos de la Factura">
          <dl className="space-y-3">
            <div className="flex justify-between"><dt className="text-gray-500">Tipo:</dt><dd className="font-medium">{factura.tipoComprobante}</dd></div>
            <div className="flex justify-between"><dt className="text-gray-500">Fecha:</dt><dd className="font-medium">{format(new Date(factura.fecha), 'dd/MM/yyyy')}</dd></div>
          </dl>
        </Card>
        <Card title="Proveedor">
          <dl className="space-y-3">
            <div className="flex justify-between"><dt className="text-gray-500">Razon Social:</dt><dd className="font-medium">{factura.proveedor.razonSocial}</dd></div>
            <div className="flex justify-between"><dt className="text-gray-500">CUIT:</dt><dd className="font-medium">{factura.proveedor.cuit}</dd></div>
          </dl>
        </Card>
      </div>

      <Card title="Detalle">
        <table className="min-w-full divide-y divide-gray-200">
          <thead>
            <tr>
              <th className="px-4 py-3 bg-gray-50 text-left text-xs font-medium text-gray-500 uppercase">Descripcion</th>
              <th className="px-4 py-3 bg-gray-50 text-right text-xs font-medium text-gray-500 uppercase">Cantidad</th>
              <th className="px-4 py-3 bg-gray-50 text-right text-xs font-medium text-gray-500 uppercase">Precio Unit.</th>
              <th className="px-4 py-3 bg-gray-50 text-right text-xs font-medium text-gray-500 uppercase">Subtotal</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200">
            {factura.detalles.map((d) => (
              <tr key={d.id}>
                <td className="px-4 py-3 text-sm">{d.descripcion}</td>
                <td className="px-4 py-3 text-sm text-right">{d.cantidad}</td>
                <td className="px-4 py-3 text-sm text-right">{formatCurrency(d.precioUnitario)}</td>
                <td className="px-4 py-3 text-sm text-right font-medium">{formatCurrency(d.subtotal)}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <div className="mt-4 pt-4 border-t flex justify-end">
          <div className="w-64 space-y-2">
            <div className="flex justify-between"><span className="text-gray-500">Subtotal:</span><span>{formatCurrency(factura.subtotal)}</span></div>
            <div className="flex justify-between"><span className="text-gray-500">IVA:</span><span>{formatCurrency(factura.iva)}</span></div>
            <div className="flex justify-between text-lg font-bold pt-2 border-t"><span>Total:</span><span>{formatCurrency(factura.total)}</span></div>
          </div>
        </div>
      </Card>
    </div>
  )
}
