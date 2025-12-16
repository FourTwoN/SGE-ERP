import { useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { ArrowLeft, Save, Trash2 } from 'lucide-react'
import { clienteService, ClienteRequest } from '../../services/clienteService'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Input from '../../components/ui/Input'
import Select from '../../components/ui/Select'
import Loading from '../../components/ui/Loading'

const clienteSchema = z.object({
  razonSocial: z.string().min(1, 'La razon social es obligatoria'),
  cuit: z.string().regex(/^\d{2}-\d{8}-\d{1}$/, 'El CUIT debe tener el formato XX-XXXXXXXX-X'),
  direccion: z.string().optional(),
  telefono: z.string().optional(),
  email: z.string().email('Email invalido').optional().or(z.literal('')),
  condicionIva: z.string().min(1, 'La condicion de IVA es obligatoria'),
})

type ClienteFormData = z.infer<typeof clienteSchema>

const condicionIvaOptions = [
  { value: 'RESPONSABLE_INSCRIPTO', label: 'Responsable Inscripto' },
  { value: 'MONOTRIBUTO', label: 'Monotributo' },
  { value: 'CONSUMIDOR_FINAL', label: 'Consumidor Final' },
  { value: 'EXENTO', label: 'Exento' },
]

export default function ClienteForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const isEdit = !!id

  const { data: cliente, isLoading } = useQuery({
    queryKey: ['cliente', id],
    queryFn: () => clienteService.getById(Number(id)),
    enabled: isEdit,
  })

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ClienteFormData>({
    resolver: zodResolver(clienteSchema),
  })

  useEffect(() => {
    if (cliente) {
      reset({
        razonSocial: cliente.razonSocial,
        cuit: cliente.cuit,
        direccion: cliente.direccion || '',
        telefono: cliente.telefono || '',
        email: cliente.email || '',
        condicionIva: cliente.condicionIva,
      })
    }
  }, [cliente, reset])

  const createMutation = useMutation({
    mutationFn: (data: ClienteRequest) => clienteService.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['clientes'] })
      navigate('/clientes')
    },
  })

  const updateMutation = useMutation({
    mutationFn: (data: ClienteRequest) => clienteService.update(Number(id), data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['clientes'] })
      navigate('/clientes')
    },
  })

  const deleteMutation = useMutation({
    mutationFn: () => clienteService.delete(Number(id)),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['clientes'] })
      navigate('/clientes')
    },
  })

  const onSubmit = (data: ClienteFormData) => {
    if (isEdit) {
      updateMutation.mutate(data)
    } else {
      createMutation.mutate(data)
    }
  }

  if (isLoading) {
    return <Loading text="Cargando cliente..." />
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" onClick={() => navigate('/clientes')}>
          <ArrowLeft size={20} />
        </Button>
        <h1 className="text-2xl font-bold text-gray-900">
          {isEdit ? 'Editar Cliente' : 'Nuevo Cliente'}
        </h1>
      </div>

      <Card>
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <Input
              label="Razon Social"
              {...register('razonSocial')}
              error={errors.razonSocial?.message}
            />
            <Input
              label="CUIT"
              {...register('cuit')}
              placeholder="XX-XXXXXXXX-X"
              error={errors.cuit?.message}
            />
            <Input
              label="Direccion"
              {...register('direccion')}
              error={errors.direccion?.message}
            />
            <Input
              label="Telefono"
              {...register('telefono')}
              error={errors.telefono?.message}
            />
            <Input
              label="Email"
              type="email"
              {...register('email')}
              error={errors.email?.message}
            />
            <Select
              label="Condicion de IVA"
              {...register('condicionIva')}
              options={condicionIvaOptions}
              error={errors.condicionIva?.message}
            />
          </div>

          <div className="flex justify-between pt-4 border-t">
            <div>
              {isEdit && (
                <Button
                  type="button"
                  variant="danger"
                  onClick={() => {
                    if (confirm('Esta seguro de eliminar este cliente?')) {
                      deleteMutation.mutate()
                    }
                  }}
                  loading={deleteMutation.isPending}
                >
                  <Trash2 size={20} className="mr-2" />
                  Eliminar
                </Button>
              )}
            </div>
            <div className="flex gap-2">
              <Button type="button" variant="secondary" onClick={() => navigate('/clientes')}>
                Cancelar
              </Button>
              <Button
                type="submit"
                loading={createMutation.isPending || updateMutation.isPending}
              >
                <Save size={20} className="mr-2" />
                Guardar
              </Button>
            </div>
          </div>
        </form>
      </Card>
    </div>
  )
}
