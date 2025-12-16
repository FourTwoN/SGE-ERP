import { useNavigate } from 'react-router-dom'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { ArrowLeft, Save } from 'lucide-react'
import api from '../../services/api'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Input from '../../components/ui/Input'
import Select from '../../components/ui/Select'

const movimientoSchema = z.object({
  fecha: z.string().optional(),
  tipo: z.string().min(1, 'El tipo es obligatorio'),
  medioPago: z.string().min(1, 'El medio de pago es obligatorio'),
  monto: z.coerce.number().min(0.01, 'El monto debe ser mayor a 0'),
  cuenta: z.string().min(1, 'La cuenta es obligatoria'),
  descripcion: z.string().optional(),
})

type MovimientoFormData = z.infer<typeof movimientoSchema>

const tipoOptions = [
  { value: 'INGRESO', label: 'Ingreso' },
  { value: 'EGRESO', label: 'Egreso' },
]

const medioPagoOptions = [
  { value: 'EFECTIVO', label: 'Efectivo' },
  { value: 'TRANSFERENCIA', label: 'Transferencia' },
  { value: 'CHEQUE', label: 'Cheque' },
  { value: 'TARJETA_CREDITO', label: 'Tarjeta de Credito' },
  { value: 'TARJETA_DEBITO', label: 'Tarjeta de Debito' },
]

const cuentaOptions = [
  { value: 'CAJA', label: 'Caja' },
  { value: 'BANCO_NACION', label: 'Banco Nacion' },
  { value: 'BANCO_PROVINCIA', label: 'Banco Provincia' },
]

export default function MovimientoForm() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  const { register, handleSubmit, formState: { errors } } = useForm<MovimientoFormData>({
    resolver: zodResolver(movimientoSchema),
    defaultValues: { cuenta: 'CAJA' },
  })

  const saveMutation = useMutation({
    mutationFn: (data: MovimientoFormData) => api.post('/tesoreria/movimientos', data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['movimientos-caja'] })
      queryClient.invalidateQueries({ queryKey: ['saldos-cuentas'] })
      navigate('/tesoreria')
    },
  })

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" onClick={() => navigate('/tesoreria')}><ArrowLeft size={20} /></Button>
        <h1 className="text-2xl font-bold text-gray-900">Nuevo Movimiento</h1>
      </div>

      <Card>
        <form onSubmit={handleSubmit((data) => saveMutation.mutate(data))} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <Input label="Fecha" type="date" {...register('fecha')} />
            <Select label="Tipo" {...register('tipo')} options={tipoOptions} error={errors.tipo?.message} />
            <Select label="Medio de Pago" {...register('medioPago')} options={medioPagoOptions} error={errors.medioPago?.message} />
            <Input label="Monto" type="number" step="0.01" {...register('monto')} error={errors.monto?.message} />
            <Select label="Cuenta" {...register('cuenta')} options={cuentaOptions} error={errors.cuenta?.message} />
            <Input label="Descripcion" {...register('descripcion')} />
          </div>

          <div className="flex justify-end gap-2 pt-4 border-t">
            <Button type="button" variant="secondary" onClick={() => navigate('/tesoreria')}>Cancelar</Button>
            <Button type="submit" loading={saveMutation.isPending}><Save size={20} className="mr-2" />Guardar</Button>
          </div>
        </form>
      </Card>
    </div>
  )
}
