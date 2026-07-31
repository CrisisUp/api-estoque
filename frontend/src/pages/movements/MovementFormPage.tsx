import { useNavigate, useSearchParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { toast } from 'sonner'
import { movementSchema, type MovementFormData } from '@/schemas/movement.schema'
import { useCreateMovement } from '@/hooks/useMovements'
import { useProducts } from '@/hooks/useProducts'
import { PageHeader } from '@/components/shared/PageHeader'
import { ROUTES } from '@/router/routes'

export function MovementFormPage() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const preselectedProductId = searchParams.get('productId') || ''

  const { data: productsData } = useProducts({ page: 0, size: 100 })
  const createMovement = useCreateMovement()

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<MovementFormData>({
    resolver: zodResolver(movementSchema),
    defaultValues: {
      productId: preselectedProductId,
      type: undefined,
      quantity: undefined,
      reason: '',
    },
  })

  const onSubmit = async (data: MovementFormData) => {
    try {
      await createMovement.mutateAsync({
        productId: data.productId,
        type: data.type,
        quantity: data.quantity,
        reason: data.reason || undefined,
      })
      toast.success('Movimentação registrada com sucesso')
      navigate(ROUTES.MOVEMENTS)
    } catch (err: any) {
      const msg = err?.response?.data?.error || ''
      if (msg.toLowerCase().includes('estoque insuficiente')) {
        toast.error('Estoque insuficiente para saída')
      } else {
        toast.error(msg || 'Erro ao registrar movimentação')
      }
    }
  }

  const products = productsData?.items || []

  return (
    <div>
      <PageHeader title="Nova Movimentação" />

      <div className="max-w-lg rounded-lg border p-6">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div>
            <label htmlFor="productId" className="block text-sm font-medium mb-1">Produto <span className="text-destructive">*</span></label>
            <select id="productId" {...register('productId')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring">
              <option value="">Selecione um produto</option>
              {products.map((p) => (
                <option key={p.id} value={p.id}>{p.name} (SKU: {p.sku})</option>
              ))}
            </select>
            {errors.productId && <p className="mt-1 text-xs text-destructive">{errors.productId.message}</p>}
          </div>

          <div>
            <label htmlFor="type" className="block text-sm font-medium mb-1">Tipo <span className="text-destructive">*</span></label>
            <select id="type" {...register('type')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring">
              <option value="">Selecione o tipo</option>
              <option value="ENTRY">Entrada</option>
              <option value="EXIT">Saída</option>
            </select>
            {errors.type && <p className="mt-1 text-xs text-destructive">{errors.type.message}</p>}
          </div>

          <div>
            <label htmlFor="quantity" className="block text-sm font-medium mb-1">Quantidade <span className="text-destructive">*</span></label>
            <input id="quantity" type="number" min="1" {...register('quantity')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
            {errors.quantity && <p className="mt-1 text-xs text-destructive">{errors.quantity.message}</p>}
          </div>

          <div>
            <label htmlFor="reason" className="block text-sm font-medium mb-1">Motivo</label>
            <textarea id="reason" rows={3} {...register('reason')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" placeholder="Ex: Compra, venda, ajuste..." />
          </div>

          <div className="flex gap-3 pt-2">
            <button type="submit" disabled={isSubmitting} className="inline-flex items-center rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90 disabled:opacity-50">
              {isSubmitting ? 'Registrando...' : 'Registrar'}
            </button>
            <button type="button" onClick={() => navigate(ROUTES.MOVEMENTS)} className="inline-flex items-center rounded-md border border-input bg-background px-4 py-2 text-sm font-medium hover:bg-accent">
              Cancelar
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
