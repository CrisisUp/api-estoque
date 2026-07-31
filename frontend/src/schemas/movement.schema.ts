import { z } from 'zod'

export const movementSchema = z.object({
  productId: z.string().min(1, 'Produto é obrigatório'),
  type: z.enum(['ENTRY', 'EXIT'], { required_error: 'Tipo é obrigatório' }),
  quantity: z.coerce.number().int('Quantidade deve ser inteiro').positive('Quantidade deve ser positiva'),
  reason: z.string().optional().or(z.literal('')),
})

export type MovementFormData = z.infer<typeof movementSchema>
