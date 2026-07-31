import { z } from 'zod'

export const loginSchema = z.object({
  username: z.string().min(1, 'Usuário é obrigatório'),
  password: z.string().min(1, 'Senha é obrigatória'),
})

export type LoginFormData = z.infer<typeof loginSchema>

export const registerSchema = z.object({
  username: z
    .string()
    .min(3, 'Usuário deve ter no mínimo 3 caracteres')
    .max(50, 'Máximo 50 caracteres'),
  password: z
    .string()
    .min(4, 'Senha deve ter no mínimo 4 caracteres')
    .max(100, 'Máximo 100 caracteres'),
  confirmPassword: z.string().min(1, 'Confirme a senha'),
}).refine((data) => data.password === data.confirmPassword, {
  message: 'As senhas não coincidem',
  path: ['confirmPassword'],
})

export type RegisterFormData = z.infer<typeof registerSchema>
