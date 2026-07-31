import { z } from 'zod'

export const productSchema = z.object({
  name: z.string().min(1, 'Nome é obrigatório').max(100, 'Máximo 100 caracteres'),
  description: z.string().max(500, 'Máximo 500 caracteres').optional().or(z.literal('')),
  sku: z.string().min(1, 'SKU é obrigatório').max(50, 'Máximo 50 caracteres'),
  price: z.coerce.number().positive('Preço deve ser positivo'),
  quantity: z.coerce.number().int('Quantidade deve ser inteiro').min(0, 'Quantidade não pode ser negativa'),
  categoryId: z.string().optional().or(z.literal('')),
  supplierId: z.string().optional().or(z.literal('')),
})

export type ProductFormData = z.infer<typeof productSchema>
