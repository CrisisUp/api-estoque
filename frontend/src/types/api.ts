// === Pagination ===
export interface PagedResponse<T> {
  items: T[]
  page: number
  size: number
  total: number
  totalPages: number
}

// === Category ===
export interface CategoryResponse {
  id: string
  name: string
  description: string
}

export interface CategoryRequest {
  name: string
  description?: string
}

// === Supplier ===
export interface SupplierResponse {
  id: string
  name: string
  cnpj: string
  contact: string | null
  email: string | null
  phone: string | null
}

export interface SupplierRequest {
  name: string
  cnpj: string
  contact?: string
  email?: string
  phone?: string
}

// === Product ===
export interface ProductResponse {
  id: string
  name: string
  description: string
  sku: string
  price: number
  quantity: number
  category: CategoryResponse | null
  supplier: SupplierResponse | null
  createdAt: string
  updatedAt: string
}

export interface ProductRequest {
  name: string
  description?: string
  sku: string
  price: number
  quantity: number
  categoryId?: string
  supplierId?: string
}

export interface StockResponse {
  productId: string
  productName: string
  sku: string
  quantity: number
}

// === Movement ===
export type MovementType = 'ENTRY' | 'EXIT'

export interface MovementResponse {
  id: string
  productId: string
  type: MovementType
  quantity: number
  reason: string
  createdAt: string
}

export interface MovementRequest {
  productId: string
  type: MovementType
  quantity: number
  reason?: string
}

// === Auth ===
export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  type: string
}

export interface ApiError {
  error: string
}
