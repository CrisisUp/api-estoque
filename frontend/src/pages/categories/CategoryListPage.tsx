import { Link } from 'react-router-dom'
import { Plus } from 'lucide-react'
import { useCategories, useDeleteCategory } from '@/hooks/useCategories'
import { useCanEdit } from '@/hooks/usePermissions'
import { PageHeader } from '@/components/shared/PageHeader'
import { EmptyState } from '@/components/shared/EmptyState'
import { ConfirmDeleteDialog } from '@/components/shared/ConfirmDeleteDialog'
import { ROUTES } from '@/router/routes'
import { toast } from 'sonner'
import { Tags } from 'lucide-react'

export function CategoryListPage() {
  const { data: categories, isLoading, error } = useCategories()
  const deleteCategory = useDeleteCategory()
  const canEdit = useCanEdit()

  const handleDelete = async (id: string) => {
    try {
      await deleteCategory.mutateAsync(id)
      toast.success('Categoria excluída com sucesso')
    } catch (err: any) {
      toast.error(err?.response?.data?.error || 'Erro ao excluir categoria')
    }
  }

  if (isLoading) {
    return (
      <div>
        <PageHeader title="Categorias" action={
          canEdit ? <Link to={ROUTES.CATEGORY_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" /> Nova Categoria
          </Link> : undefined
        } />
        <div className="space-y-2">
          {[1, 2, 3].map((i) => (
            <div key={i} className="h-12 animate-pulse rounded-md bg-muted" />
          ))}
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div>
        <PageHeader title="Categorias" />
        <div className="rounded-md bg-destructive/10 p-4 text-sm text-destructive">
          Erro ao carregar categorias. Tente novamente.
        </div>
      </div>
    )
  }

  if (!categories || categories.length === 0) {
    return (
      <div>
        <PageHeader title="Categorias" action={
          canEdit ? <Link to={ROUTES.CATEGORY_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" /> Nova Categoria
          </Link> : undefined
        } />
        <EmptyState icon={Tags} title="Nenhuma categoria" description="Crie sua primeira categoria para organizar os produtos." />
      </div>
    )
  }

  return (
    <div>
      <PageHeader title="Categorias" description={`${categories.length} categorias`} action={
        canEdit ? <Link to={ROUTES.CATEGORY_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
          <Plus className="h-4 w-4" /> Nova Categoria
        </Link> : undefined
      } />

      <div className="overflow-hidden rounded-lg border">
        <table className="w-full">
          <thead>
            <tr className="border-b bg-muted/50">
              <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground">Nome</th>
              <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground">Descrição</th>
              <th className="px-4 py-3 text-right text-sm font-medium text-muted-foreground">Ações</th>
            </tr>
          </thead>
          <tbody>
            {categories.map((cat) => (
              <tr key={cat.id} className="border-b last:border-0 hover:bg-muted/30">
                <td className="px-4 py-3 text-sm font-medium">{cat.name}</td>
                <td className="px-4 py-3 text-sm text-muted-foreground">{cat.description || '—'}</td>
                <td className="px-4 py-3 text-right">
                  <div className="flex items-center justify-end gap-3">
                    {canEdit && (
                      <>
                        <Link to={ROUTES.CATEGORY_EDIT.replace(':id', cat.id)} className="text-sm text-primary hover:underline">
                          Editar
                        </Link>
                        <ConfirmDeleteDialog
                          description={`Tem certeza que deseja excluir a categoria "${cat.name}"?`}
                          onConfirm={() => handleDelete(cat.id)}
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
    </div>
  )
}
