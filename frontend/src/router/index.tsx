import { createBrowserRouter } from 'react-router-dom'
import { ROUTES } from './routes'
import { ProtectedRoute } from '@/components/guards/ProtectedRoute'
import { AppLayout } from '@/components/layout/AppLayout'
import { ErrorBoundary } from '@/components/shared/ErrorBoundary'
import { LoginPage } from '@/pages/LoginPage'
import { RegisterPage } from '@/pages/RegisterPage'
import { NotFoundPage } from '@/pages/NotFoundPage'
import { DashboardPage } from '@/pages/dashboard/DashboardPage'
import { ProductListPage } from '@/pages/products/ProductListPage'
import { ProductFormPage } from '@/pages/products/ProductFormPage'
import { ProductDetailPage } from '@/pages/products/ProductDetailPage'
import { CategoryListPage } from '@/pages/categories/CategoryListPage'
import { CategoryFormPage } from '@/pages/categories/CategoryFormPage'
import { SupplierListPage } from '@/pages/suppliers/SupplierListPage'
import { SupplierFormPage } from '@/pages/suppliers/SupplierFormPage'
import { MovementListPage } from '@/pages/movements/MovementListPage'
import { MovementFormPage } from '@/pages/movements/MovementFormPage'

export const router = createBrowserRouter([
  {
    path: ROUTES.LOGIN,
    element: <LoginPage />,
  },
  {
    path: ROUTES.REGISTER,
    element: <RegisterPage />,
  },
  {
    path: '/',
    element: <ProtectedRoute />,
    errorElement: <ErrorBoundary><NotFoundPage /></ErrorBoundary>,
    children: [
      {
        element: <AppLayout />,
        children: [
          { index: true, element: <DashboardPage /> },
          { path: 'products', element: <ProductListPage /> },
          { path: 'products/new', element: <ProductFormPage /> },
          { path: 'products/:id/edit', element: <ProductFormPage /> },
          { path: 'products/:id', element: <ProductDetailPage /> },
          { path: 'categories', element: <CategoryListPage /> },
          { path: 'categories/new', element: <CategoryFormPage /> },
          { path: 'categories/:id/edit', element: <CategoryFormPage /> },
          { path: 'suppliers', element: <SupplierListPage /> },
          { path: 'suppliers/new', element: <SupplierFormPage /> },
          { path: 'suppliers/:id/edit', element: <SupplierFormPage /> },
          { path: 'movements', element: <MovementListPage /> },
          { path: 'movements/new', element: <MovementFormPage /> },
        ],
      },
    ],
  },
  {
    path: '*',
    element: <NotFoundPage />,
  },
])
