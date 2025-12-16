import { useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { ArrowLeft, Save, Trash2 } from 'lucide-react'
import { productoService, ProductoRequest } from '../../services/productoService'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Input from '../../components/ui/Input'
import Select from '../../components/ui/Select'
import Loading from '../../components/ui/Loading'

const productoSchema = z.object({
  codigo: z.string().min(1, 'El codigo es obligatorio'),
  nombre: z.string().min(1, 'El nombre es obligatorio'),
  descripcion: z.string().optional(),
  precioVenta: z.coerce.number().min(0, 'El precio debe ser mayor o igual a 0'),
  precioCosto: z.coerce.number().min(0, 'El precio debe ser mayor o igual a 0'),
  stockMinimo: z.coerce.number().min(0).optional(),
  unidadMedida: z.string().min(1, 'La unidad de medida es obligatoria'),
  esServicio: z.boolean().optional(),
})

type ProductoFormData = z.infer<typeof productoSchema>

const unidadOptions = [
  { value: 'UNIDAD', label: 'Unidad' },
  { value: 'KG', label: 'Kilogramo' },
  { value: 'LITRO', label: 'Litro' },
  { value: 'METRO', label: 'Metro' },
  { value: 'M2', label: 'Metro cuadrado' },
  { value: 'HORA', label: 'Hora' },
  { value: 'SERVICIO', label: 'Servicio' },
]

export default function ProductoForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const isEdit = !!id

  const { data: producto, isLoading } = useQuery({
    queryKey: ['producto', id],
    queryFn: () => productoService.getById(Number(id)),
    enabled: isEdit,
  })

  const { register, handleSubmit, reset, formState: { errors } } = useForm<ProductoFormData>({
    resolver: zodResolver(productoSchema),
  })

  useEffect(() => {
    if (producto) {
      reset({
        codigo: producto.codigo,
        nombre: producto.nombre,
        descripcion: producto.descripcion || '',
        precioVenta: producto.precioVenta,
        precioCosto: producto.precioCosto,
        stockMinimo: producto.stockMinimo,
        unidadMedida: producto.unidadMedida,
        esServicio: producto.esServicio,
      })
    }
  }, [producto, reset])

  const saveMutation = useMutation({
    mutationFn: (data: ProductoRequest) => isEdit ? productoService.update(Number(id), data) : productoService.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['productos'] })
      navigate('/productos')
    },
  })

  const deleteMutation = useMutation({
    mutationFn: () => productoService.delete(Number(id)),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['productos'] })
      navigate('/productos')
    },
  })

  if (isLoading) return <Loading text="Cargando producto..." />

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" onClick={() => navigate('/productos')}><ArrowLeft size={20} /></Button>
        <h1 className="text-2xl font-bold text-gray-900">{isEdit ? 'Editar Producto' : 'Nuevo Producto'}</h1>
      </div>

      <Card>
        <form onSubmit={handleSubmit((data) => saveMutation.mutate(data))} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <Input label="Codigo" {...register('codigo')} error={errors.codigo?.message} />
            <Input label="Nombre" {...register('nombre')} error={errors.nombre?.message} />
            <Input label="Descripcion" {...register('descripcion')} />
            <Select label="Unidad de Medida" {...register('unidadMedida')} options={unidadOptions} error={errors.unidadMedida?.message} />
            <Input label="Precio de Venta" type="number" step="0.01" {...register('precioVenta')} error={errors.precioVenta?.message} />
            <Input label="Precio de Costo" type="number" step="0.01" {...register('precioCosto')} error={errors.precioCosto?.message} />
            <Input label="Stock Minimo" type="number" step="0.01" {...register('stockMinimo')} />
            <div className="flex items-center gap-2">
              <input type="checkbox" {...register('esServicio')} className="h-4 w-4 text-primary-500" />
              <label className="text-sm text-gray-700">Es un servicio (no maneja stock)</label>
            </div>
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
              <Button type="button" variant="secondary" onClick={() => navigate('/productos')}>Cancelar</Button>
              <Button type="submit" loading={saveMutation.isPending}><Save size={20} className="mr-2" />Guardar</Button>
            </div>
          </div>
        </form>
      </Card>
    </div>
  )
}
