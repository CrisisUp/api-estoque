import type { ProductResponse } from '@/types/api'

// Converte texto para formato CSV (escapa aspas e vírgulas)
function csvEscape(value: string | number | null | undefined): string {
  if (value === null || value === undefined) return ''
  const str = String(value)
  if (str.includes('"') || str.includes(',') || str.includes('\n')) {
    return `"${str.replace(/"/g, '""')}"`
  }
  return str
}

export function productsToCsv(products: ProductResponse[]): string {
  const header = [
    'ID',
    'Nome',
    'SKU',
    'Preço',
    'Quantidade',
    'Categoria',
    'Fornecedor',
    'Criado em',
    'Atualizado em',
  ].join(',')

  const rows = products.map((p) =>
    [
      p.id,
      p.name,
      p.sku,
      p.price.toFixed(2).replace('.', ','), // formato brasileiro: 199,90
      p.quantity,
      p.category?.name || '',
      p.supplier?.name || '',
      p.createdAt ? new Date(p.createdAt).toLocaleString('pt-BR') : '',
      p.updatedAt ? new Date(p.updatedAt).toLocaleString('pt-BR') : '',
    ]
      .map(csvEscape)
      .join(',')
  )

  return [header, ...rows].join('\r\n')
}

// Dispara o download do CSV no navegador
export function downloadCsv(filename: string, csv: string): void {
  // BOM para o Excel abrir corretamente com acentos
  const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}
