import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { Plus, Search, AlertTriangle } from 'lucide-react'
import { productoService } from '../../services/productoService'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Input from '../../components/ui/Input'
import Table from '../../components/ui/Table'
import Loading from '../../components/ui/Loading'
import Badge from '../../components/ui/Badge'
import { Producto } from '../../types'

export default function Productos() {
  const navigate = useNavigate()
  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['productos', page, search],
    queryFn: () => search ? productoService.search(search, page, 10) : productoService.getAll(page, 10),
  })

  const formatCurrency = (value: number) => new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' }).format(value)

  const columns = [
    { header: 'Codigo', accessor: 'codigo' as keyof Producto },
    { header: 'Nombre', accessor: 'nombre' as keyof Producto },
    { header: 'Precio Venta', accessor: (p: Producto) => formatCurrency(p.precioVenta) },
    { header: 'Stock', accessor: (p: Producto) => (
      <div className="flex items-center gap-2">
        <span>{p.stockActual}</span>
        {p.stockBajo && <AlertTriangle size={16} className="text-orange-500" />}
      </div>
    )},
    { header: 'Tipo', accessor: (p: Producto) => <Badge variant={p.esServicio ? 'info' : 'default'}>{p.esServicio ? 'Servicio' : 'Producto'}</Badge> },
  ]

  if (isLoading) return <Loading text="Cargando productos..." />

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">Productos</h1>
        <Button onClick={() => navigate('/productos/nuevo')}><Plus size={20} className="mr-2" />Nuevo Producto</Button>
      </div>

      <Card>
        <div className="mb-4">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
            <Input placeholder="Buscar por nombre o codigo..." value={search} onChange={(e) => setSearch(e.target.value)} className="pl-10" />
          </div>
        </div>

        <Table columns={columns} data={data?.content || []} keyExtractor={(p) => p.id} onRowClick={(p) => navigate(`/productos/${p.id}`)} />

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
