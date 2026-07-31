import { useNavigate, useParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect } from 'react'
import { toast } from 'sonner'
import { productSchema, type ProductFormData } from '@/schemas/product.schema'
import { useProduct, useCreateProduct, useUpdateProduct } from '@/hooks/useProducts'
import { useCategories } from '@/hooks/useCategories'
import { useSuppliers } from '@/hooks/useSuppliers'
import { PageHeader } from '@/components/shared/PageHeader'
import { ROUTES } from '@/router/routes'
import { formatCurrency } from '@/lib/format'

export function ProductFormPage() {
  const { id } = useParams()
  const isEdit = !!id
  const navigate = useNavigate()

  const { data: product, isLoading: loadingProduct } = useProduct(id || '')
  const { data: categories } = useCategories()
  const { data: suppliers } = useSuppliers()
  const createProduct = useCreateProduct()
  const updateProduct = useUpdateProduct(id || '')

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
    setError,
  } = useForm<ProductFormData>({
    resolver: zodResolver(productSchema),
  })

  useEffect(() => {
    if (product) {
      reset({
        name: product.name,
        description: product.description || '',
        sku: product.sku,
        price: product.price,
        quantity: product.quantity,
        categoryId: product.category?.id || '',
        supplierId: product.supplier?.id || '',
      })
    }
  }, [product, reset])

  const onSubmit = async (data: ProductFormData) => {
    try {
      const payload = {
        ...data,
        categoryId: data.categoryId || undefined,
        supplierId: data.supplierId || undefined,
      }

      if (isEdit) {
        await updateProduct.mutateAsync(payload as any)
        toast.success('Produto atualizado com sucesso')
      } else {
        await createProduct.mutateAsync(payload as any)
        toast.success('Produto criado com sucesso')
      }
      navigate(ROUTES.PRODUCTS)
    } catch (err: any) {
      const msg = err?.response?.data?.error || ''
      if (msg.toLowerCase().includes('sku')) {
        setError('sku', { message: 'SKU já existe' })
      } else {
        toast.error(msg || 'Erro ao salvar produto')
      }
    }
  }

  if (isEdit && loadingProduct) {
    return (
      <div>
        <PageHeader title="Editar Produto" />
        <div className="h-64 animate-pulse rounded-md bg-muted" />
      </div>
    )
  }

  return (
    <div>
      <PageHeader title={isEdit ? 'Editar Produto' : 'Novo Produto'} />

      <div className="max-w-lg rounded-lg border p-6">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div>
            <label htmlFor="name" className="block text-sm font-medium mb-1">Nome <span className="text-destructive">*</span></label>
            <input id="name" type="text" {...register('name')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
            {errors.name && <p className="mt-1 text-xs text-destructive">{errors.name.message}</p>}
          </div>

          <div>
            <label htmlFor="description" className="block text-sm font-medium mb-1">Descrição</label>
            <textarea id="description" rows={3} {...register('description')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label htmlFor="sku" className="block text-sm font-medium mb-1">SKU <span className="text-destructive">*</span></label>
              <input id="sku" type="text" {...register('sku')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
              {errors.sku && <p className="mt-1 text-xs text-destructive">{errors.sku.message}</p>}
            </div>
            <div>
              <label htmlFor="price" className="block text-sm font-medium mb-1">Preço (R$) <span className="text-destructive">*</span></label>
              <div className="relative">
                <span className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-sm text-muted-foreground">R$</span>
                <input id="price" type="number" step="0.01" min="0" {...register('price')} placeholder="0,00" className="w-full rounded-md border border-input bg-background pl-9 pr-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
              </div>
              {errors.price && <p className="mt-1 text-xs text-destructive">{errors.price.message}</p>}
            </div>
          </div>

          <div>
            <label htmlFor="quantity" className="block text-sm font-medium mb-1">Quantidade <span className="text-destructive">*</span></label>
            <input id="quantity" type="number" {...register('quantity')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
            {errors.quantity && <p className="mt-1 text-xs text-destructive">{errors.quantity.message}</p>}
          </div>

          <div>
            <label htmlFor="categoryId" className="block text-sm font-medium mb-1">Categoria</label>
            <select id="categoryId" {...register('categoryId')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring">
              <option value="">Sem categoria</option>
              {categories?.map((cat) => (
                <option key={cat.id} value={cat.id}>{cat.name}</option>
              ))}
            </select>
          </div>

          <div>
            <label htmlFor="supplierId" className="block text-sm font-medium mb-1">Fornecedor</label>
            <select id="supplierId" {...register('supplierId')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring">
              <option value="">Sem fornecedor</option>
              {suppliers?.map((sup) => (
                <option key={sup.id} value={sup.id}>{sup.name}</option>
              ))}
            </select>
          </div>

          <div className="flex gap-3 pt-2">
            <button type="submit" disabled={isSubmitting} className="inline-flex items-center rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90 disabled:opacity-50">
              {isSubmitting ? 'Salvando...' : 'Salvar'}
            </button>
            <button type="button" onClick={() => navigate(ROUTES.PRODUCTS)} className="inline-flex items-center rounded-md border border-input bg-background px-4 py-2 text-sm font-medium hover:bg-accent">
              Cancelar
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
