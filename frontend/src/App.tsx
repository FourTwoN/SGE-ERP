import { Routes, Route, Navigate } from 'react-router-dom'
import { useAuth } from './context/AuthContext'
import Layout from './components/layout/Layout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Clientes from './pages/ventas/Clientes'
import ClienteForm from './pages/ventas/ClienteForm'
import Facturas from './pages/ventas/Facturas'
import FacturaForm from './pages/ventas/FacturaForm'
import Proveedores from './pages/compras/Proveedores'
import ProveedorForm from './pages/compras/ProveedorForm'
import FacturasCompra from './pages/compras/FacturasCompra'
import FacturaCompraForm from './pages/compras/FacturaCompraForm'
import Productos from './pages/stock/Productos'
import ProductoForm from './pages/stock/ProductoForm'
import Movimientos from './pages/stock/Movimientos'
import Caja from './pages/tesoreria/Caja'
import MovimientoForm from './pages/tesoreria/MovimientoForm'

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, loading } = useAuth()

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-500"></div>
      </div>
    )
  }

  return isAuthenticated ? <>{children}</> : <Navigate to="/login" />
}

function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />

      <Route
        path="/*"
        element={
          <PrivateRoute>
            <Layout>
              <Routes>
                <Route path="/" element={<Dashboard />} />
                <Route path="/clientes" element={<Clientes />} />
                <Route path="/clientes/nuevo" element={<ClienteForm />} />
                <Route path="/clientes/:id" element={<ClienteForm />} />
                <Route path="/facturas" element={<Facturas />} />
                <Route path="/facturas/nueva" element={<FacturaForm />} />
                <Route path="/facturas/:id" element={<FacturaForm />} />
                <Route path="/proveedores" element={<Proveedores />} />
                <Route path="/proveedores/nuevo" element={<ProveedorForm />} />
                <Route path="/proveedores/:id" element={<ProveedorForm />} />
                <Route path="/compras" element={<FacturasCompra />} />
                <Route path="/compras/nueva" element={<FacturaCompraForm />} />
                <Route path="/compras/:id" element={<FacturaCompraForm />} />
                <Route path="/productos" element={<Productos />} />
                <Route path="/productos/nuevo" element={<ProductoForm />} />
                <Route path="/productos/:id" element={<ProductoForm />} />
                <Route path="/stock/movimientos" element={<Movimientos />} />
                <Route path="/tesoreria" element={<Caja />} />
                <Route path="/tesoreria/movimiento" element={<MovimientoForm />} />
              </Routes>
            </Layout>
          </PrivateRoute>
        }
      />
    </Routes>
  )
}

export default App
