import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { Plus, Search } from 'lucide-react'
import api from '../../services/api'
import Card from '../../components/ui/Card'
import Button from '../../components/ui/Button'
import Input from '../../components/ui/Input'
import Table from '../../components/ui/Table'
import Loading from '../../components/ui/Loading'
import Badge from '../../components/ui/Badge'
import { Proveedor, ApiResponse, PageResponse } from '../../types'

export default function Proveedores() {
  const navigate = useNavigate()
  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['proveedores', page, search],
    queryFn: async () => {
      const endpoint = search ? '/proveedores/buscar' : '/proveedores'
      const params = search ? { q: search, page, size: 10 } : { page, size: 10 }
      const response = await api.get<ApiResponse<PageResponse<Proveedor>>>(endpoint, { params })
      return response.data.data
    },
  })

  const columns = [
    { header: 'CUIT', accessor: 'cuit' as keyof Proveedor },
    { header: 'Razon Social', accessor: 'razonSocial' as keyof Proveedor },
    { header: 'Telefono', accessor: 'telefono' as keyof Proveedor },
    { header: 'Email', accessor: 'email' as keyof Proveedor },
    {
      header: 'Condicion IVA',
      accessor: (proveedor: Proveedor) => (
        <Badge variant="info">{proveedor.condicionIva.replace('_', ' ')}</Badge>
      ),
    },
  ]

  if (isLoading) return <Loading text="Cargando proveedores..." />

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">Proveedores</h1>
        <Button onClick={() => navigate('/proveedores/nuevo')}>
          <Plus size={20} className="mr-2" />
          Nuevo Proveedor
        </Button>
      </div>

      <Card>
        <div className="mb-4">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
            <Input
              placeholder="Buscar por razon social o CUIT..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="pl-10"
            />
          </div>
        </div>

        <Table
          columns={columns}
          data={data?.content || []}
          keyExtractor={(p) => p.id}
          onRowClick={(p) => navigate(`/proveedores/${p.id}`)}
        />

        {data && data.totalPages > 1 && (
          <div className="flex justify-between items-center mt-4 pt-4 border-t">
            <span className="text-sm text-gray-500">
              Mostrando {data.content.length} de {data.totalElements} resultados
            </span>
            <div className="flex gap-2">
              <Button variant="secondary" size="sm" onClick={() => setPage(page - 1)} disabled={page === 0}>
                Anterior
              </Button>
              <Button variant="secondary" size="sm" onClick={() => setPage(page + 1)} disabled={data.last}>
                Siguiente
              </Button>
            </div>
          </div>
        )}
      </Card>
    </div>
  )
}
