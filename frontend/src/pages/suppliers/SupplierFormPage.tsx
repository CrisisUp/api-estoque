import { useNavigate, useParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect } from 'react'
import { toast } from 'sonner'
import { supplierSchema, type SupplierFormData } from '@/schemas/supplier.schema'
import { useSupplier, useCreateSupplier, useUpdateSupplier } from '@/hooks/useSuppliers'
import { PageHeader } from '@/components/shared/PageHeader'
import { ROUTES } from '@/router/routes'
import { formatCnpj, onlyDigits } from '@/lib/format'

export function SupplierFormPage() {
  const { id } = useParams()
  const isEdit = !!id
  const navigate = useNavigate()

  const { data: supplier, isLoading: loadingSupplier } = useSupplier(id || '')
  const createSupplier = useCreateSupplier()
  const updateSupplier = useUpdateSupplier(id || '')

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
    setError,
    setValue,
  } = useForm<SupplierFormData>({
    resolver: zodResolver(supplierSchema),
  })

  useEffect(() => {
    if (supplier) {
      reset({
        name: supplier.name,
        cnpj: formatCnpj(supplier.cnpj),
        contact: supplier.contact || '',
        email: supplier.email || '',
        phone: supplier.phone || '',
      })
    }
  }, [supplier, reset])

  const onSubmit = async (data: SupplierFormData) => {
    try {
      // Envia apenas dígitos do CNPJ (o backend valida com ou sem máscara)
      const payload = { ...data, cnpj: onlyDigits(data.cnpj) }
      if (isEdit) {
        await updateSupplier.mutateAsync(payload)
        toast.success('Fornecedor atualizado com sucesso')
      } else {
        await createSupplier.mutateAsync(payload)
        toast.success('Fornecedor criado com sucesso')
      }
      navigate(ROUTES.SUPPLIERS)
    } catch (err: any) {
      const msg = err?.response?.data?.error || ''
      if (msg.toLowerCase().includes('cnpj')) {
        setError('cnpj', { message: 'CNPJ já cadastrado' })
      } else {
        toast.error(msg || 'Erro ao salvar fornecedor')
      }
    }
  }

  if (isEdit && loadingSupplier) {
    return (
      <div>
        <PageHeader title="Editar Fornecedor" />
        <div className="h-48 animate-pulse rounded-md bg-muted" />
      </div>
    )
  }

  return (
    <div>
      <PageHeader title={isEdit ? 'Editar Fornecedor' : 'Novo Fornecedor'} />

      <div className="max-w-lg rounded-lg border p-6">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div>
            <label htmlFor="name" className="block text-sm font-medium mb-1">Nome <span className="text-destructive">*</span></label>
            <input id="name" type="text" {...register('name')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
            {errors.name && <p className="mt-1 text-xs text-destructive">{errors.name.message}</p>}
          </div>

          <div>
            <label htmlFor="cnpj" className="block text-sm font-medium mb-1">CNPJ <span className="text-destructive">*</span></label>
            <input
              id="cnpj"
              type="text"
              {...register('cnpj', {
                onChange: (e) => {
                  setValue('cnpj', formatCnpj(e.target.value), { shouldValidate: true })
                },
              })}
              placeholder="00.000.000/0000-00"
              maxLength={18}
              className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring font-mono"
            />
            {errors.cnpj && <p className="mt-1 text-xs text-destructive">{errors.cnpj.message}</p>}
          </div>

          <div>
            <label htmlFor="contact" className="block text-sm font-medium mb-1">Contato</label>
            <input id="contact" type="text" {...register('contact')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
          </div>

          <div>
            <label htmlFor="email" className="block text-sm font-medium mb-1">Email</label>
            <input id="email" type="email" {...register('email')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
            {errors.email && <p className="mt-1 text-xs text-destructive">{errors.email.message}</p>}
          </div>

          <div>
            <label htmlFor="phone" className="block text-sm font-medium mb-1">Telefone</label>
            <input id="phone" type="text" {...register('phone')} className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background focus:outline-none focus:ring-2 focus:ring-ring" />
          </div>

          <div className="flex gap-3 pt-2">
            <button type="submit" disabled={isSubmitting} className="inline-flex items-center rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90 disabled:opacity-50">
              {isSubmitting ? 'Salvando...' : 'Salvar'}
            </button>
            <button type="button" onClick={() => navigate(ROUTES.SUPPLIERS)} className="inline-flex items-center rounded-md border border-input bg-background px-4 py-2 text-sm font-medium hover:bg-accent">
              Cancelar
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
