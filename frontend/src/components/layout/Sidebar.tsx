import { Link, useLocation } from 'react-router-dom'
import {
  LayoutDashboard,
  Users,
  FileText,
  Truck,
  ShoppingCart,
  Package,
  ArrowLeftRight,
  Wallet,
  ChevronDown,
  ChevronRight,
} from 'lucide-react'
import { useState } from 'react'
import clsx from 'clsx'

interface MenuItem {
  name: string
  path?: string
  icon: React.ReactNode
  children?: { name: string; path: string }[]
}

const menuItems: MenuItem[] = [
  { name: 'Dashboard', path: '/', icon: <LayoutDashboard size={20} /> },
  {
    name: 'Ventas',
    icon: <FileText size={20} />,
    children: [
      { name: 'Clientes', path: '/clientes' },
      { name: 'Facturas', path: '/facturas' },
    ],
  },
  {
    name: 'Compras',
    icon: <ShoppingCart size={20} />,
    children: [
      { name: 'Proveedores', path: '/proveedores' },
      { name: 'Facturas Compra', path: '/compras' },
    ],
  },
  {
    name: 'Stock',
    icon: <Package size={20} />,
    children: [
      { name: 'Productos', path: '/productos' },
      { name: 'Movimientos', path: '/stock/movimientos' },
    ],
  },
  { name: 'Tesoreria', path: '/tesoreria', icon: <Wallet size={20} /> },
]

export default function Sidebar() {
  const location = useLocation()
  const [openMenus, setOpenMenus] = useState<string[]>(['Ventas', 'Compras', 'Stock'])

  const toggleMenu = (name: string) => {
    setOpenMenus((prev) =>
      prev.includes(name) ? prev.filter((m) => m !== name) : [...prev, name]
    )
  }

  const isActive = (path: string) => location.pathname === path

  return (
    <aside className="w-64 bg-primary-500 text-white flex flex-col">
      <div className="p-4 border-b border-primary-400">
        <h1 className="text-xl font-bold">ERP 42N x Stratio</h1>
      </div>

      <nav className="flex-1 overflow-y-auto py-4">
        {menuItems.map((item) => (
          <div key={item.name}>
            {item.path ? (
              <Link
                to={item.path}
                className={clsx(
                  'flex items-center px-4 py-3 hover:bg-primary-400 transition-colors',
                  isActive(item.path) && 'bg-primary-400 border-r-4 border-white'
                )}
              >
                {item.icon}
                <span className="ml-3">{item.name}</span>
              </Link>
            ) : (
              <>
                <button
                  onClick={() => toggleMenu(item.name)}
                  className="w-full flex items-center justify-between px-4 py-3 hover:bg-primary-400 transition-colors"
                >
                  <div className="flex items-center">
                    {item.icon}
                    <span className="ml-3">{item.name}</span>
                  </div>
                  {openMenus.includes(item.name) ? (
                    <ChevronDown size={16} />
                  ) : (
                    <ChevronRight size={16} />
                  )}
                </button>
                {openMenus.includes(item.name) && item.children && (
                  <div className="bg-primary-600">
                    {item.children.map((child) => (
                      <Link
                        key={child.path}
                        to={child.path}
                        className={clsx(
                          'block pl-12 pr-4 py-2 hover:bg-primary-400 transition-colors',
                          isActive(child.path) && 'bg-primary-400'
                        )}
                      >
                        {child.name}
                      </Link>
                    ))}
                  </div>
                )}
              </>
            )}
          </div>
        ))}
      </nav>

      <div className="p-4 border-t border-primary-400 text-sm text-primary-200">
        v1.0.0
      </div>
    </aside>
  )
}
