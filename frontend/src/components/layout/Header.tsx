import { useAuth } from '../../context/AuthContext'
import { LogOut, User } from 'lucide-react'

export default function Header() {
  const { user, logout } = useAuth()

  return (
    <header className="bg-white shadow-sm h-16 flex items-center justify-between px-6">
      <h2 className="text-lg font-semibold text-gray-700">
        Sistema de Gestion Empresarial
      </h2>

      <div className="flex items-center gap-4">
        <div className="flex items-center gap-2 text-gray-600">
          <User size={20} />
          <span>{user?.nombre}</span>
          <span className="text-xs bg-primary-100 text-primary-700 px-2 py-1 rounded">
            {user?.rol}
          </span>
        </div>

        <button
          onClick={logout}
          className="flex items-center gap-2 text-gray-500 hover:text-red-500 transition-colors"
        >
          <LogOut size={20} />
          <span>Salir</span>
        </button>
      </div>
    </header>
  )
}
