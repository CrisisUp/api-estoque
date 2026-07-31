import { lazy, Suspense } from 'react'
import { createBrowserRouter } from 'react-router-dom'
import { ROUTES } from './routes'
import { ProtectedRoute } from '@/components/guards/ProtectedRoute'
import { AdminRoute } from '@/components/guards/AdminRoute'
import { AppLayout } from '@/components/layout/AppLayout'
import { ErrorBoundary } from '@/components/shared/ErrorBoundary'
import { PageLoader } from '@/components/shared/PageLoader'

const lazyNamed = <T extends Record<string, any>>(loader: () => Promise<T>, name: keyof T) =>
  lazy(async () => ({ default: (await loader())[name] }))

const LoginPage = lazyNamed(() => import('@/pages/LoginPage'), 'LoginPage')
const NotFoundPage = lazyNamed(() => import('@/pages/NotFoundPage'), 'NotFoundPage')
const DashboardPage = lazyNamed(() => import('@/pages/dashboard/DashboardPage'), 'DashboardPage')
const ProductListPage = lazyNamed(() => import('@/pages/products/ProductListPage'), 'ProductListPage')
const ProductFormPage = lazyNamed(() => import('@/pages/products/ProductFormPage'), 'ProductFormPage')
const ProductDetailPage = lazyNamed(() => import('@/pages/products/ProductDetailPage'), 'ProductDetailPage')
const CategoryListPage = lazyNamed(() => import('@/pages/categories/CategoryListPage'), 'CategoryListPage')
const CategoryFormPage = lazyNamed(() => import('@/pages/categories/CategoryFormPage'), 'CategoryFormPage')
const SupplierListPage = lazyNamed(() => import('@/pages/suppliers/SupplierListPage'), 'SupplierListPage')
const SupplierFormPage = lazyNamed(() => import('@/pages/suppliers/SupplierFormPage'), 'SupplierFormPage')
const MovementListPage = lazyNamed(() => import('@/pages/movements/MovementListPage'), 'MovementListPage')
const MovementFormPage = lazyNamed(() => import('@/pages/movements/MovementFormPage'), 'MovementFormPage')

// Envolve cada rota lazy num Suspense com fallback
const withSuspense = (element: React.ReactNode) => (
  <Suspense fallback={<PageLoader />}>{element}</Suspense>
)

export const router = createBrowserRouter([
  {
    path: ROUTES.LOGIN,
    element: withSuspense(<LoginPage />),
  },
  {
    path: '/',
    element: <ProtectedRoute />,
    errorElement: <ErrorBoundary><NotFoundPage /></ErrorBoundary>,
    children: [
      {
        element: <AppLayout />,
        children: [
          // Leituras acessíveis a todos os autenticados (VIEWER e ADMIN)
          { index: true, element: withSuspense(<DashboardPage />) },
          { path: 'products', element: withSuspense(<ProductListPage />) },
          { path: 'products/:id', element: withSuspense(<ProductDetailPage />) },
          { path: 'categories', element: withSuspense(<CategoryListPage />) },
          { path: 'suppliers', element: withSuspense(<SupplierListPage />) },
          { path: 'movements', element: withSuspense(<MovementListPage />) },
          // Escritas: apenas ADMIN
          {
            element: <AdminRoute />,
            children: [
              { path: 'products/new', element: withSuspense(<ProductFormPage />) },
              { path: 'products/:id/edit', element: withSuspense(<ProductFormPage />) },
              { path: 'categories/new', element: withSuspense(<CategoryFormPage />) },
              { path: 'categories/:id/edit', element: withSuspense(<CategoryFormPage />) },
              { path: 'suppliers/new', element: withSuspense(<SupplierFormPage />) },
              { path: 'suppliers/:id/edit', element: withSuspense(<SupplierFormPage />) },
              { path: 'movements/new', element: withSuspense(<MovementFormPage />) },
            ],
          },
        ],
      },
    ],
  },
  {
    path: '*',
    element: withSuspense(<NotFoundPage />),
  },
])
