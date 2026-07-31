// Formata CNPJ para XX.XXX.XXX/XXXX-XX
export function formatCnpj(value: string): string {
  const digits = value.replace(/\D/g, '').slice(0, 14)
  let result = digits
  if (digits.length > 12) result = `${digits.slice(0, 2)}.${digits.slice(2, 5)}.${digits.slice(5, 8)}/${digits.slice(8, 12)}-${digits.slice(12)}`
  else if (digits.length > 8) result = `${digits.slice(0, 2)}.${digits.slice(2, 5)}.${digits.slice(5, 8)}/${digits.slice(8)}`
  else if (digits.length > 5) result = `${digits.slice(0, 2)}.${digits.slice(2, 5)}.${digits.slice(5)}`
  else if (digits.length > 2) result = `${digits.slice(0, 2)}.${digits.slice(2)}`
  return result
}

// Formata moeda BRL: 199.90 -> R$ 199,90
export function formatCurrency(value: number): string {
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  }).format(value)
}

// Remove máscara e retorna apenas dígitos
export function onlyDigits(value: string): string {
  return value.replace(/\D/g, '')
}
