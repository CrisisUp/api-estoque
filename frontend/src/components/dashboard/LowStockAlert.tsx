import { AlertTriangle } from 'lucide-react'
import { Link } from 'react-router-dom'
import { ROUTES } from '@/router/routes'
import type { ProductResponse } from '@/types/api'

interface LowStockAlertProps {
  products: ProductResponse[]
}

export function LowStockAlert({ products }: LowStockAlertProps) {
  if (products.length === 0) {
    return (
      <div className="flex items-center gap-2 rounded-lg border border-green-200 bg-green-50 p-4 text-sm text-green-700 dark:border-green-900 dark:bg-green-950 dark:text-green-400">
        <AlertTriangle className="h-4 w-4" />
        Nenhum produto com estoque baixo
      </div>
    )
  }

  return (
    <div className="space-y-2">
      {products.slice(0, 5).map((product) => (
        <Link
          key={product.id}
          to={ROUTES.PRODUCT_DETAIL.replace(':id', product.id)}
          className="flex items-center justify-between rounded-md border p-3 text-sm hover:bg-muted/50 transition-colors"
        >
          <div className="flex items-center gap-2">
            <AlertTriangle className="h-4 w-4 text-destructive" />
            <span className="font-medium">{product.name}</span>
          </div>
          <span className="font-bold text-destructive">{product.quantity}</span>
        </Link>
      ))}
    </div>
  )
}
