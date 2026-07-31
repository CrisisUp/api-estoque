import { Menu, Moon, Sun, LogOut, User } from 'lucide-react'
import { useAuth } from '@/context/AuthContext'
import { cn } from '@/lib/utils'

interface TopbarProps {
  onMenuClick: () => void
  dark: boolean
  onToggleDark: () => void
}

export function Topbar({ onMenuClick, dark, onToggleDark }: TopbarProps) {
  const { username, logout } = useAuth()

  return (
    <header className="flex h-14 items-center justify-between border-b bg-background px-4 lg:px-6">
      <button onClick={onMenuClick} className="lg:hidden">
        <Menu className="h-5 w-5" />
      </button>

      <div className="hidden lg:block" />

      <div className="flex items-center gap-4">
        <button
          onClick={onToggleDark}
          className="rounded-md p-2 text-muted-foreground hover:bg-accent hover:text-accent-foreground"
          title={dark ? 'Modo claro' : 'Modo escuro'}
        >
          {dark ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
        </button>

        <div className="flex items-center gap-2 text-sm text-muted-foreground">
          <User className="h-4 w-4" />
          <span className="hidden sm:inline">{username}</span>
        </div>

        <button
          onClick={logout}
          className="rounded-md p-2 text-muted-foreground hover:bg-accent hover:text-accent-foreground"
          title="Sair"
        >
          <LogOut className="h-4 w-4" />
        </button>
      </div>
    </header>
  )
}
