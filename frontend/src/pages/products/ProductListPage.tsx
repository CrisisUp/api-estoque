import { Link, useSearchParams } from 'react-router-dom'
import { useEffect, useState } from 'react'
import { Plus, Search, ArrowUpDown, Download, Package } from 'lucide-react'
import { useProducts, useDeleteProduct } from '@/hooks/useProducts'
import { useCanEdit } from '@/hooks/usePermissions'
import { PageHeader } from '@/components/shared/PageHeader'
import { EmptyState } from '@/components/shared/EmptyState'
import { ConfirmDeleteDialog } from '@/components/shared/ConfirmDeleteDialog'
import { ROUTES } from '@/router/routes'
import { toast } from 'sonner'
import { formatCurrency } from '@/lib/format'
import { productsToCsv, downloadCsv } from '@/lib/csv'

export function ProductListPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const canEdit = useCanEdit()
  const page = parseInt(searchParams.get('page') || '0')
  const size = parseInt(searchParams.get('size') || '10')
  const sort = searchParams.get('sort') || 'name'
  const dir = searchParams.get('dir') || 'asc'
  const search = searchParams.get('search') || ''

  const updateParam = (key: string, value: string) => {
    const params = new URLSearchParams(searchParams)
    if (key === 'page') params.set('page', value)
    else {
      params.set(key, value)
      if (key !== 'search') params.set('page', '0')
    }
    setSearchParams(params)
  }

  // Debounce: atualiza a URL apenas após 300ms sem digitação
  const [searchInput, setSearchInput] = useState(search)
  useEffect(() => {
    const timer = setTimeout(() => {
      updateParam('search', searchInput)
    }, 300)
    return () => clearTimeout(timer)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [searchInput])

  const { data, isLoading, error } = useProducts({ page, size, sort, dir, search })
  const deleteProduct = useDeleteProduct()

  const handleDelete = async (id: string) => {
    try {
      await deleteProduct.mutateAsync(id)
      toast.success('Produto excluído com sucesso')
    } catch (err: any) {
      toast.error(err?.response?.data?.error || 'Erro ao excluir produto')
    }
  }

  const toggleSort = (field: string) => {
    const params = new URLSearchParams(searchParams)
    if (sort === field) {
      params.set('dir', dir === 'asc' ? 'desc' : 'asc')
    } else {
      params.set('sort', field)
      params.set('dir', 'asc')
    }
    params.set('page', '0')
    setSearchParams(params)
  }

  const formatPrice = formatCurrency

  if (isLoading) {
    return (
      <div>
        <PageHeader title="Produtos" action={
          canEdit ? <Link to={ROUTES.PRODUCT_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" /> Novo Produto
          </Link> : undefined
        } />
        <div className="space-y-2">
          {[1, 2, 3, 4, 5].map((i) => <div key={i} className="h-12 animate-pulse rounded-md bg-muted" />)}
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div>
        <PageHeader title="Produtos" />
        <div className="rounded-md bg-destructive/10 p-4 text-sm text-destructive">
          Erro ao carregar produtos. Tente novamente.
        </div>
      </div>
    )
  }

  const items = data?.items || []
  const totalPages = data?.totalPages || 0

  const handleExportCsv = () => {
    downloadCsv(`produtos-${new Date().toISOString().slice(0, 10)}.csv`, productsToCsv(items))
    toast.success(`Exportado ${items.length} produtos`)
  }

  return (
    <div>
      <PageHeader
        title="Produtos"
        description={data ? `${data.total} produtos` : undefined}
        action={
          <div className="flex gap-2">
            <button
              onClick={handleExportCsv}
              disabled={items.length === 0}
              className="inline-flex items-center gap-1 rounded-md border border-input bg-background px-3 py-2 text-sm font-medium hover:bg-accent disabled:opacity-50"
              title="Exportar produtos para CSV"
            >
              <Download className="h-4 w-4" /> Exportar CSV
            </button>
            {canEdit && (
              <Link to={ROUTES.PRODUCT_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
                <Plus className="h-4 w-4" /> Novo Produto
              </Link>
            )}
          </div>
        }
      />

      {/* Search */}
      <div className="relative mb-4">
        <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
        <input
          type="text"
          placeholder="Buscar por nome ou SKU..."
          value={searchInput}
          onChange={(e) => setSearchInput(e.target.value)}
          className="w-full max-w-sm rounded-md border border-input bg-background pl-10 pr-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring"
        />
      </div>

      {items.length === 0 ? (
        <EmptyState icon={Package} title="Nenhum produto encontrado" description={search ? 'Tente outros termos de busca.' : 'Cadastre seu primeiro produto.'} action={
          !search && canEdit ? <Link to={ROUTES.PRODUCT_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" /> Novo Produto
          </Link> : undefined
        } />
      ) : (
        <>
          <div className="overflow-x-auto rounded-lg border">
            <table className="w-full">
              <thead>
                <tr className="border-b bg-muted/50">
                  {[
                    { key: 'name', label: 'Nome' },
                    { key: 'sku', label: 'SKU' },
                    { key: 'price', label: 'Preço' },
                    { key: 'quantity', label: 'Qtd' },
                  ].map((col) => (
                    <th key={col.key} className="px-4 py-3 text-left text-sm font-medium text-muted-foreground cursor-pointer hover:text-foreground" onClick={() => toggleSort(col.key)}>
                      <div className="flex items-center gap-1">
                        {col.label}
                        <ArrowUpDown className="h-3 w-3" />
                      </div>
                    </th>
                  ))}
                  <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground">Categoria</th>
                  <th className="px-4 py-3 text-right text-sm font-medium text-muted-foreground">Ações</th>
                </tr>
              </thead>
              <tbody>
                {items.map((product) => (
                  <tr key={product.id} className="border-b last:border-0 hover:bg-muted/30">
                    <td className="px-4 py-3 text-sm font-medium">{product.name}</td>
                    <td className="px-4 py-3 text-sm text-muted-foreground font-mono">{product.sku}</td>
                    <td className="px-4 py-3 text-sm">{formatPrice(product.price)}</td>
                    <td className="px-4 py-3">
                      <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${
                        product.quantity <= 5 ? 'bg-destructive/10 text-destructive' : 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400'
                      }`}>
                        {product.quantity}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-sm text-muted-foreground">{product.category?.name || '—'}</td>
                    <td className="px-4 py-3 text-right">
                      <div className="flex items-center justify-end gap-3">
                        <Link to={ROUTES.PRODUCT_DETAIL.replace(':id', product.id)} className="text-sm text-primary hover:underline">
                          Detalhes
                        </Link>
                        {canEdit && (
                          <>
                            <Link to={ROUTES.PRODUCT_EDIT.replace(':id', product.id)} className="text-sm text-primary hover:underline">
                              Editar
                            </Link>
                            <ConfirmDeleteDialog
                              description={`Tem certeza que deseja excluir "${product.name}"?`}
                              onConfirm={() => handleDelete(product.id)}
                            />
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="mt-4 flex items-center justify-between text-sm text-muted-foreground">
              <span>Página {page + 1} de {totalPages}</span>
              <div className="flex gap-2">
                <button
                  disabled={page <= 0}
                  onClick={() => updateParam('page', String(page - 1))}
                  className="rounded-md border border-input px-3 py-1.5 text-sm hover:bg-accent disabled:opacity-50"
                >
                  Anterior
                </button>
                <button
                  disabled={page >= totalPages - 1}
                  onClick={() => updateParam('page', String(page + 1))}
                  className="rounded-md border border-input px-3 py-1.5 text-sm hover:bg-accent disabled:opacity-50"
                >
                  Próximo
                </button>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  )
}
