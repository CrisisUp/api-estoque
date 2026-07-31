import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '@/context/AuthContext'

/**
 * Restringe o acesso a usuários ADMIN. Usuários VIEWER são redirecionados
 * para o dashboard (a UI deles não deve exibir ações de escrita).
 */
export function AdminRoute() {
  const { role } = useAuth()

  if (role !== 'ADMIN') {
    return <Navigate to="/" replace />
  }

  return <Outlet />
}
