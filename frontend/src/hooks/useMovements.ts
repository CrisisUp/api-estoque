import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import api from '@/lib/api'
import type { MovementResponse, MovementRequest } from '@/types/api'

export function useMovements(productId?: string) {
  return useQuery<MovementResponse[]>({
    queryKey: ['movements', { productId }],
    queryFn: () =>
      api
        .get('/movements', { params: productId ? { productId } : {} })
        .then((r) => r.data),
    staleTime: 15_000,
  })
}

export function useCreateMovement() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (data: MovementRequest) =>
      api.post('/movements', data).then((r) => r.data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['movements'] })
      qc.invalidateQueries({ queryKey: ['products'] })
    },
  })
}
