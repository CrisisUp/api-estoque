import { Link } from 'react-router-dom'
import { Plus } from 'lucide-react'
import { useSuppliers, useDeleteSupplier } from '@/hooks/useSuppliers'
import { useCanEdit } from '@/hooks/usePermissions'
import { PageHeader } from '@/components/shared/PageHeader'
import { EmptyState } from '@/components/shared/EmptyState'
import { ConfirmDeleteDialog } from '@/components/shared/ConfirmDeleteDialog'
import { ROUTES } from '@/router/routes'
import { toast } from 'sonner'
import { Building2 } from 'lucide-react'

function formatCnpj(cnpj: string): string {
  const digits = cnpj.replace(/\D/g, '')
  if (digits.length !== 14) return cnpj
  return `${digits.slice(0, 2)}.${digits.slice(2, 5)}.${digits.slice(5, 8)}/${digits.slice(8, 12)}-${digits.slice(12)}`
}

export function SupplierListPage() {
  const { data: suppliers, isLoading, error } = useSuppliers()
  const deleteSupplier = useDeleteSupplier()
  const canEdit = useCanEdit()

  const handleDelete = async (id: string) => {
    try {
      await deleteSupplier.mutateAsync(id)
      toast.success('Fornecedor excluído com sucesso')
    } catch (err: any) {
      toast.error(err?.response?.data?.error || 'Erro ao excluir fornecedor')
    }
  }

  if (isLoading) {
    return (
      <div>
        <PageHeader title="Fornecedores" action={
          canEdit ? <Link to={ROUTES.SUPPLIER_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" /> Novo Fornecedor
          </Link> : undefined
        } />
        <div className="space-y-2">
          {[1, 2, 3].map((i) => <div key={i} className="h-12 animate-pulse rounded-md bg-muted" />)}
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div>
        <PageHeader title="Fornecedores" />
        <div className="rounded-md bg-destructive/10 p-4 text-sm text-destructive">
          Erro ao carregar fornecedores. Tente novamente.
        </div>
      </div>
    )
  }

  if (!suppliers || suppliers.length === 0) {
    return (
      <div>
        <PageHeader title="Fornecedores" action={
          canEdit ? <Link to={ROUTES.SUPPLIER_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
            <Plus className="h-4 w-4" /> Novo Fornecedor
          </Link> : undefined
        } />
        <EmptyState icon={Building2} title="Nenhum fornecedor" description="Cadastre fornecedores para associar aos produtos." />
      </div>
    )
  }

  return (
    <div>
      <PageHeader title="Fornecedores" description={`${suppliers.length} fornecedores`} action={
        canEdit ? <Link to={ROUTES.SUPPLIER_NEW} className="inline-flex items-center gap-1 rounded-md bg-primary px-3 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90">
          <Plus className="h-4 w-4" /> Novo Fornecedor
        </Link> : undefined
      } />

      <div className="overflow-x-auto rounded-lg border">
        <table className="w-full">
          <thead>
            <tr className="border-b bg-muted/50">
              <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground">Nome</th>
              <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground">CNPJ</th>
              <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground hidden md:table-cell">Contato</th>
              <th className="px-4 py-3 text-left text-sm font-medium text-muted-foreground hidden md:table-cell">Email</th>
              <th className="px-4 py-3 text-right text-sm font-medium text-muted-foreground">Ações</th>
            </tr>
          </thead>
          <tbody>
            {suppliers.map((sup) => (
              <tr key={sup.id} className="border-b last:border-0 hover:bg-muted/30">
                <td className="px-4 py-3 text-sm font-medium">{sup.name}</td>
                <td className="px-4 py-3 text-sm text-muted-foreground">{formatCnpj(sup.cnpj)}</td>
                <td className="px-4 py-3 text-sm text-muted-foreground hidden md:table-cell">{sup.contact || '—'}</td>
                <td className="px-4 py-3 text-sm text-muted-foreground hidden md:table-cell">{sup.email || '—'}</td>
                <td className="px-4 py-3 text-right">
                  <div className="flex items-center justify-end gap-3">
                    {canEdit && (
                      <>
                        <Link to={ROUTES.SUPPLIER_EDIT.replace(':id', sup.id)} className="text-sm text-primary hover:underline">
                          Editar
                        </Link>
                        <ConfirmDeleteDialog
                          description={`Tem certeza que deseja excluir o fornecedor "${sup.name}"?`}
                          onConfirm={() => handleDelete(sup.id)}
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
