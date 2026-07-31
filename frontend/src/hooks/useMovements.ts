import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import api from '@/lib/api'
import type { MovementResponse, MovementRequest, PagedResponse } from '@/types/api'

export function useMovements(productId?: string, page = 0, size = 20) {
  return useQuery<PagedResponse<MovementResponse>>({
    queryKey: ['movements', { productId, page, size }],
    queryFn: () =>
      api
        .get('/movements', { params: { productId: productId || undefined, page, size } })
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
