import { useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { ArrowLeft, Save, Trash2 } from 'lucide-react'
import api from '../../services/api'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Input from '../../components/ui/Input'
import Select from '../../components/ui/Select'
import Loading from '../../components/ui/Loading'
import { Proveedor, ApiResponse } from '../../types'

const proveedorSchema = z.object({
  razonSocial: z.string().min(1, 'La razon social es obligatoria'),
  cuit: z.string().regex(/^\d{2}-\d{8}-\d{1}$/, 'El CUIT debe tener el formato XX-XXXXXXXX-X'),
  direccion: z.string().optional(),
  telefono: z.string().optional(),
  email: z.string().email('Email invalido').optional().or(z.literal('')),
  condicionIva: z.string().min(1, 'La condicion de IVA es obligatoria'),
})

type ProveedorFormData = z.infer<typeof proveedorSchema>

const condicionIvaOptions = [
  { value: 'RESPONSABLE_INSCRIPTO', label: 'Responsable Inscripto' },
  { value: 'MONOTRIBUTO', label: 'Monotributo' },
  { value: 'CONSUMIDOR_FINAL', label: 'Consumidor Final' },
  { value: 'EXENTO', label: 'Exento' },
]

export default function ProveedorForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const isEdit = !!id

  const { data: proveedor, isLoading } = useQuery({
    queryKey: ['proveedor', id],
    queryFn: async () => {
      const response = await api.get<ApiResponse<Proveedor>>(`/proveedores/${id}`)
      return response.data.data
    },
    enabled: isEdit,
  })

  const { register, handleSubmit, reset, formState: { errors } } = useForm<ProveedorFormData>({
    resolver: zodResolver(proveedorSchema),
  })

  useEffect(() => {
    if (proveedor) {
      reset({
        razonSocial: proveedor.razonSocial,
        cuit: proveedor.cuit,
        direccion: proveedor.direccion || '',
        telefono: proveedor.telefono || '',
        email: proveedor.email || '',
        condicionIva: proveedor.condicionIva,
      })
    }
  }, [proveedor, reset])

  const saveMutation = useMutation({
    mutationFn: async (data: ProveedorFormData) => {
      if (isEdit) {
        await api.put(`/proveedores/${id}`, data)
      } else {
        await api.post('/proveedores', data)
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['proveedores'] })
      navigate('/proveedores')
    },
  })

  const deleteMutation = useMutation({
    mutationFn: () => api.delete(`/proveedores/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['proveedores'] })
      navigate('/proveedores')
    },
  })

  if (isLoading) return <Loading text="Cargando proveedor..." />

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" onClick={() => navigate('/proveedores')}>
          <ArrowLeft size={20} />
        </Button>
        <h1 className="text-2xl font-bold text-gray-900">
          {isEdit ? 'Editar Proveedor' : 'Nuevo Proveedor'}
        </h1>
      </div>

      <Card>
        <form onSubmit={handleSubmit((data) => saveMutation.mutate(data))} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <Input label="Razon Social" {...register('razonSocial')} error={errors.razonSocial?.message} />
            <Input label="CUIT" {...register('cuit')} placeholder="XX-XXXXXXXX-X" error={errors.cuit?.message} />
            <Input label="Direccion" {...register('direccion')} />
            <Input label="Telefono" {...register('telefono')} />
            <Input label="Email" type="email" {...register('email')} error={errors.email?.message} />
            <Select label="Condicion de IVA" {...register('condicionIva')} options={condicionIvaOptions} error={errors.condicionIva?.message} />
          </div>

          <div className="flex justify-between pt-4 border-t">
            <div>
              {isEdit && (
                <Button type="button" variant="danger" onClick={() => confirm('Eliminar?') && deleteMutation.mutate()}>
                  <Trash2 size={20} className="mr-2" />Eliminar
                </Button>
              )}
            </div>
            <div className="flex gap-2">
              <Button type="button" variant="secondary" onClick={() => navigate('/proveedores')}>Cancelar</Button>
              <Button type="submit" loading={saveMutation.isPending}><Save size={20} className="mr-2" />Guardar</Button>
            </div>
          </div>
        </form>
      </Card>
    </div>
  )
}
