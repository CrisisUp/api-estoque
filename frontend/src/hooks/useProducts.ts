import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import api from '@/lib/api'
import type { ProductResponse, ProductRequest, PagedResponse, StockResponse } from '@/types/api'

interface ProductListParams {
  page?: number
  size?: number
  sort?: string
  dir?: string
  search?: string
}

export function useProducts(params: ProductListParams) {
  return useQuery<PagedResponse<ProductResponse>>({
    queryKey: ['products', params],
    queryFn: () =>
      api
        .get('/products', { params })
        .then((r) => r.data),
    staleTime: 15_000,
  })
}

export function useProduct(id: string) {
  return useQuery<ProductResponse>({
    queryKey: ['products', id],
    queryFn: () => api.get(`/products/${id}`).then((r) => r.data),
    enabled: !!id,
  })
}

export function useProductStock(id: string) {
  return useQuery<StockResponse>({
    queryKey: ['products', id, 'stock'],
    queryFn: () => api.get(`/products/${id}/stock`).then((r) => r.data),
    enabled: !!id,
  })
}

export function useCreateProduct() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (data: ProductRequest) =>
      api.post('/products', data).then((r) => r.data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['products'] })
    },
  })
}

export function useUpdateProduct(id: string) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (data: ProductRequest) =>
      api.put(`/products/${id}`, data).then((r) => r.data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['products'] })
    },
  })
}

export function useDeleteProduct() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => api.delete(`/products/${id}`),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['products'] })
    },
  })
}
