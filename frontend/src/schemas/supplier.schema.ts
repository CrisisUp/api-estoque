import { z } from 'zod'

function validateCnpj(cnpj: string): boolean {
  const clean = cnpj.replace(/\D/g, '')
  if (clean.length !== 14) return false
  if (new Set(clean).size === 1) return false

  const pesos1 = [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2]
  const pesos2 = [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2]
  const digits = clean.split('').map(Number)

  let sum1 = 0
  for (let i = 0; i < 12; i++) sum1 += digits[i] * pesos1[i]
  let dv1 = 11 - (sum1 % 11)
  if (dv1 >= 10) dv1 = 0
  if (digits[12] !== dv1) return false

  let sum2 = 0
  for (let i = 0; i < 13; i++) sum2 += digits[i] * pesos2[i]
  let dv2 = 11 - (sum2 % 11)
  if (dv2 >= 10) dv2 = 0
  if (digits[13] !== dv2) return false

  return true
}

export const supplierSchema = z.object({
  name: z.string().min(1, 'Nome é obrigatório'),
  cnpj: z
    .string()
    .min(1, 'CNPJ é obrigatório')
    .refine((val) => validateCnpj(val), 'CNPJ inválido'),
  contact: z.string().optional().or(z.literal('')),
  email: z.string().email('Email inválido').optional().or(z.literal('')),
  phone: z.string().optional().or(z.literal('')),
})

export type SupplierFormData = z.infer<typeof supplierSchema>
