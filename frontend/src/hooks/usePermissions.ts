import { useAuth } from '@/context/AuthContext'

/** true se o usuário pode executar operações de escrita (ADMIN). */
export function useCanEdit(): boolean {
  const { role } = useAuth()
  return role === 'ADMIN'
}
