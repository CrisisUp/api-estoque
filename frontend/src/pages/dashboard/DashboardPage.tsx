import { Package, AlertTriangle, ArrowLeftRight, Building2 } from 'lucide-react'
import { useProducts } from '@/hooks/useProducts'
import { useSuppliers } from '@/hooks/useSuppliers'
import { useMovements } from '@/hooks/useMovements'
import { PageHeader } from '@/components/shared/PageHeader'
import { StatCard } from '@/components/dashboard/StatCard'
import { LowStockAlert } from '@/components/dashboard/LowStockAlert'
import { Link } from 'react-router-dom'
import { ROUTES } from '@/router/routes'
import type { MovementType } from '@/types/api'

const typeLabels: Record<MovementType, string> = { ENTRY: 'Entrada', EXIT: 'Saída' }
const typeColors: Record<MovementType, string> = {
  ENTRY: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
  EXIT: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
}

export function DashboardPage() {
  const { data: productsPage } = useProducts({ page: 0, size: 100 })
  const { data: suppliers } = useSuppliers()
  const { data: movementsPage } = useMovements(undefined, 0, 20)

  const products = productsPage?.items || []
  const lowStockProducts = products.filter((p) => p.quantity <= 5)
  const totalProducts = productsPage?.total || products.length
  const movements = movementsPage?.items || []
  const recentMovements = movements.slice(0, 5)

  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const todayMovements = movements.filter(
    (m) => new Date(m.createdAt) >= today
  ).length

  const formatDate = (date: string) =>
    new Date(date).toLocaleString('pt-BR')

  return (
    <div>
      <PageHeader title="Dashboard" description="Visão geral do estoque" />

      {/* Stats */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          title="Total de Produtos"
          value={totalProducts}
          icon={Package}
        />
        <StatCard
          title="Estoque Baixo"
          value={lowStockProducts.length}
          icon={AlertTriangle}
          description="Produtos com 5 ou menos unidades"
        />
        <StatCard
          title="Mov. Hoje"
          value={todayMovements}
          icon={ArrowLeftRight}
        />
        <StatCard
          title="Fornecedores"
          value={suppliers?.length || 0}
          icon={Building2}
        />
      </div>

      <div className="mt-8 grid gap-6 lg:grid-cols-2">
        {/* Recent movements */}
        <div className="rounded-lg border">
          <div className="border-b px-6 py-4">
            <div className="flex items-center justify-between">
              <h3 className="font-semibold">Movimentações Recentes</h3>
              <Link to={ROUTES.MOVEMENTS} className="text-sm text-primary hover:underline">
                Ver todas
              </Link>
            </div>
          </div>
          <div className="p-6">
            {recentMovements.length === 0 ? (
              <p className="text-sm text-muted-foreground">Nenhuma movimentação recente.</p>
            ) : (
              <div className="space-y-3">
                {recentMovements.map((mov) => (
                  <div key={mov.id} className="flex items-center justify-between text-sm">
                    <div className="flex items-center gap-2">
                      <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${typeColors[mov.type]}`}>
                        {typeLabels[mov.type]}
                      </span>
                      <span className="text-muted-foreground">{mov.quantity}x</span>
                    </div>
                    <span className="text-xs text-muted-foreground">{formatDate(mov.createdAt)}</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Low stock */}
        <div className="rounded-lg border">
          <div className="border-b px-6 py-4">
            <div className="flex items-center justify-between">
              <h3 className="font-semibold">Estoque Baixo</h3>
              <Link to={ROUTES.PRODUCTS} className="text-sm text-primary hover:underline">
                Ver produtos
              </Link>
            </div>
          </div>
          <div className="p-6">
            <LowStockAlert products={lowStockProducts} />
          </div>
        </div>
      </div>
    </div>
  )
}
