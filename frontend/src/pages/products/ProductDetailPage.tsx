import { useParams, Link, useNavigate } from 'react-router-dom'
import { ArrowLeft, Edit, Package, ShoppingCart } from 'lucide-react'
import { useProduct, useProductStock } from '@/hooks/useProducts'
import { useCanEdit } from '@/hooks/usePermissions'
import { PageHeader } from '@/components/shared/PageHeader'
import { ROUTES } from '@/router/routes'
import { formatCurrency } from '@/lib/format'

export function ProductDetailPage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const { data: product, isLoading, error } = useProduct(id || '')
  const { data: stock } = useProductStock(id || '')
  const canEdit = useCanEdit()

  if (isLoading) {
    return (
      <div>
        <PageHeader title="Detalhes do Produto" />
        <div className="h-64 animate-pulse rounded-md bg-muted" />
      </div>
    )
  }

  if (error || !product) {
    return (
      <div>
        <PageHeader title="Detalhes do Produto" />
        <div className="rounded-md bg-destructive/10 p-4 text-sm text-destructive">
          Produto não encontrado.
        </div>
        <Link to={ROUTES.PRODUCTS} className="mt-4 inline-flex items-center gap-1 text-sm text-primary hover:underline">
          <ArrowLeft className="h-4 w-4" /> Voltar
        </Link>
      </div>
    )
  }

  const formatPrice = formatCurrency

  return (
    <div>
      <PageHeader
        title={product.name}
        description={`SKU: ${product.sku}`}
        action={
          <div className="flex gap-2">
            <Link
              to={`${ROUTES.MOVEMENTS}?productId=${product.id}`}
              className="inline-flex items-center gap-1 rounded-md border border-input bg-background px-3 py-2 text-sm font-medium hover:bg-accent"
            >
              <ShoppingCart className="h-4 w-4" /> Movimentações
            </Link>
            {canEdit && (
              <Link
                to={ROUTES.PRODUCT_EDIT.replace(':id', product.id)}
                className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90"
              >
                <Edit className="h-4 w-4" /> Editar
              </Link>
            )}
          </div>
        }
      />

      <div className="grid gap-6 md:grid-cols-2">
        <div className="rounded-lg border p-6">
          <h3 className="mb-4 text-sm font-semibold text-muted-foreground uppercase tracking-wider">Informações</h3>
          <dl className="space-y-3">
            <div className="flex justify-between">
              <dt className="text-sm text-muted-foreground">Nome</dt>
              <dd className="text-sm font-medium">{product.name}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-sm text-muted-foreground">SKU</dt>
              <dd className="text-sm font-mono font-medium">{product.sku}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-sm text-muted-foreground">Preço</dt>
              <dd className="text-sm font-medium">{formatPrice(product.price)}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-sm text-muted-foreground">Descrição</dt>
              <dd className="text-sm text-right max-w-xs">{product.description || '—'}</dd>
            </div>
          </dl>
        </div>

        <div className="rounded-lg border p-6">
          <h3 className="mb-4 text-sm font-semibold text-muted-foreground uppercase tracking-wider">Estoque</h3>
          <dl className="space-y-3">
            <div className="flex justify-between">
              <dt className="text-sm text-muted-foreground">Quantidade</dt>
              <dd className="text-sm font-medium">
                <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${
                  (stock?.quantity ?? product.quantity) <= 5
                    ? 'bg-destructive/10 text-destructive'
                    : 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400'
                }`}>
                  {stock?.quantity ?? product.quantity}
                </span>
              </dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-sm text-muted-foreground">Categoria</dt>
              <dd className="text-sm font-medium">{product.category?.name || '—'}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-sm text-muted-foreground">Fornecedor</dt>
              <dd className="text-sm font-medium">{product.supplier?.name || '—'}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-sm text-muted-foreground">Criado em</dt>
              <dd className="text-sm font-medium">{new Date(product.createdAt).toLocaleDateString('pt-BR')}</dd>
            </div>
          </dl>
        </div>
      </div>

      <button
        onClick={() => navigate(ROUTES.PRODUCTS)}
        className="mt-6 inline-flex items-center gap-1 text-sm text-muted-foreground hover:text-foreground"
      >
        <ArrowLeft className="h-4 w-4" /> Voltar para lista
      </button>
    </div>
  )
}
