import { useNavigate, useParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect } from 'react'
import { toast } from 'sonner'
import { categorySchema, type CategoryFormData } from '@/schemas/category.schema'
import { useCategory, useCreateCategory, useUpdateCategory } from '@/hooks/useCategories'
import { PageHeader } from '@/components/shared/PageHeader'
import { ROUTES } from '@/router/routes'

export function CategoryFormPage() {
  const { id } = useParams()
  const isEdit = !!id
  const navigate = useNavigate()

  const { data: category, isLoading: loadingCategory } = useCategory(id || '')
  const createCategory = useCreateCategory()
  const updateCategory = useUpdateCategory(id || '')

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
  } = useForm<CategoryFormData>({
    resolver: zodResolver(categorySchema),
  })

  useEffect(() => {
    if (category) {
      reset({
        name: category.name,
        description: category.description || '',
      })
    }
  }, [category, reset])

  const onSubmit = async (data: CategoryFormData) => {
    try {
      if (isEdit) {
        await updateCategory.mutateAsync(data)
        toast.success('Categoria atualizada com sucesso')
      } else {
        await createCategory.mutateAsync(data)
        toast.success('Categoria criada com sucesso')
      }
      navigate(ROUTES.CATEGORIES)
    } catch (err: any) {
      toast.error(err?.response?.data?.error || 'Erro ao salvar categoria')
    }
  }

  if (isEdit && loadingCategory) {
    return (
      <div>
        <PageHeader title="Editar Categoria" />
        <div className="h-48 animate-pulse rounded-md bg-muted" />
      </div>
    )
  }

  return (
    <div>
      <PageHeader title={isEdit ? 'Editar Categoria' : 'Nova Categoria'} />

      <div className="max-w-lg rounded-lg border p-6">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div>
            <label htmlFor="name" className="block text-sm font-medium mb-1">
              Nome <span className="text-destructive">*</span>
            </label>
            <input
              id="name"
              type="text"
              {...register('name')}
              className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring"
            />
            {errors.name && <p className="mt-1 text-xs text-destructive">{errors.name.message}</p>}
          </div>

          <div>
            <label htmlFor="description" className="block text-sm font-medium mb-1">
              Descrição
            </label>
            <textarea
              id="description"
              rows={3}
              {...register('description')}
              className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring"
            />
            {errors.description && <p className="mt-1 text-xs text-destructive">{errors.description.message}</p>}
          </div>

          <div className="flex gap-3 pt-2">
            <button
              type="submit"
              disabled={isSubmitting}
              className="inline-flex items-center rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90 disabled:opacity-50"
            >
              {isSubmitting ? 'Salvando...' : 'Salvar'}
            </button>
            <button
              type="button"
              onClick={() => navigate(ROUTES.CATEGORIES)}
              className="inline-flex items-center rounded-md border border-input bg-background px-4 py-2 text-sm font-medium hover:bg-accent"
            >
              Cancelar
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
