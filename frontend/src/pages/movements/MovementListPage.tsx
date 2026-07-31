import { useSearchParams, Link } from 'react-router-dom'
import { Plus, ArrowLeftRight } from 'lucide-react'
import { useMovements } from '@/hooks/useMovements'
import { useProducts } from '@/hooks/useProducts'
import { useCanEdit } from '@/hooks/usePermissions'
import { PageHeader } from '@/components/shared/PageHeader'
import { EmptyState } from '@/components/shared/EmptyState'
import { ROUTES } from '@/router/routes'
import type { MovementType } from '@/types/api'

const typeLabels: Record<MovementType, string> = { ENTRY: 'Entrada', EXIT: 'Saída' }
const typeColors: Record<MovementType, string> = {
  ENTRY: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
  EXIT: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
}

export function MovementListPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const productId = searchParams.get('productId') || undefined
  const canEdit = useCanEdit()

  const { data: movementsPage, isLoading: loadingMovements } = useMovements(productId)
  const { data: productsData } = useProducts({ page: 0, size: 100 })

  const formatDate = (date: string) =>
    new Date(date).toLocaleString('pt-BR')

  if (loadingMovements) {
    return (
      <div>
        <PageHeader title="Movimentações" action={
          canEdit ? <Link to={ROUTES.MOVEMENT_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" /> Nova Movimentação
          </Link> : undefined
        } />
        <div className="space-y-2">
          {[1, 2, 3].map((i) => <div key={i} className="h-12 animate-pulse rounded-md bg-muted" />)}
        </div>
      </div>
    )
  }

  const items = movementsPage?.items || []
  const products = productsData?.items || []

  const productMap = new Map(products.map((p) => [p.id, p.name]))

  return (
    <div>
      <PageHeader title="Movimentações" description={productId ? `Filtradas por produto` : `${items.length} movimentações`} action={
        canEdit ? <Link to={ROUTES.MOVEMENT_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
          <Plus className="h-4 w-4" /> Nova Movimentação
        </Link> : undefined
      } />

      {/* Product filter */}
      <div className="mb-4">
        <select
          value={productId || ''}
          onChange={(e) => {
            const params = new URLSearchParams(searchParams)
            if (e.target.value) params.set('productId', e.target.value)
            else params.delete('productId')
            setSearchParams(params)
          }}
          className="w-full max-w-xs rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring"
        >
          <option value="">Todos os produtos</option>
          {products.map((p) => (
            <option key={p.id} value={p.id}>{p.name} ({p.sku})</option>
          ))}
        </select>
      </div>

      {items.length === 0 ? (
        <EmptyState icon={ArrowLeftRight} title="Nenhuma movimentação" description={productId ? 'Este produto não possui movimentações.' : 'Registre a primeira movimentação.'} action={
          !productId && canEdit ? <Link to={ROUTES.MOVEMENT_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" /> Nova Movimentação
          </Link> : undefined
        } />
      ) : (
        <div className="overflow-x-auto rounded-lg border">
          <table className="w-full">
            <thead>
              <tr className="border-b bg-muted/50">
                <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground">Produto</th>
                <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground">Tipo</th>
                <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground">Quantidade</th>
                <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground hidden md:table-cell">Motivo</th>
                <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground hidden md:table-cell">Data</th>
              </tr>
            </thead>
            <tbody>
              {items.map((mov) => (
                <tr key={mov.id} className="border-b last:border-0 hover:bg-muted/30">
                  <td className="px-4 py-3 text-sm font-medium">{productMap.get(mov.productId) || mov.productId}</td>
                  <td className="px-4 py-3">
                    <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${typeColors[mov.type]}`}>
                      {typeLabels[mov.type]}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-sm">{mov.quantity}</td>
                  <td className="px-4 py-3 text-sm text-muted-foreground hidden md:table-cell">{mov.reason || '—'}</td>
                  <td className="px-4 py-3 text-sm text-muted-foreground hidden md:table-cell">{formatDate(mov.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
