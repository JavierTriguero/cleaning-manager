import { NavLink, Outlet } from 'react-router-dom'

import { useAuth } from '@/auth/useAuth'

const ADMIN_LINKS = [
  { to: '/partes', label: 'Partes' },
  { to: '/clientes', label: 'Clientes' },
  { to: '/presupuestos', label: 'Presupuestos' },
  { to: '/contratos', label: 'Contratos' },
  { to: '/empleados', label: 'Personal' },
] as const

const OPERARIO_LINKS = [{ to: '/mi-jornada', label: 'Mi jornada' }] as const

function navClass({ isActive }: { isActive: boolean }): string {
  return `whitespace-nowrap rounded-md px-3 py-1.5 transition ${
    isActive
      ? 'bg-brand text-white'
      : 'text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800'
  }`
}

/** Cascaron comun de las paginas autenticadas: cabecera, navegacion y salida de sesion. */
export function AppLayout() {
  const { user, isAdmin, signOut } = useAuth()
  const links = isAdmin ? ADMIN_LINKS : OPERARIO_LINKS

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-slate-100">
      <header className="no-print sticky top-0 z-10 border-b border-slate-200 bg-white/95 backdrop-blur dark:border-slate-800 dark:bg-slate-900/95">
        <div className="mx-auto flex max-w-6xl items-center gap-4 px-4 py-2.5">
          <span className="flex items-center gap-2 font-semibold">
            <span className="flex size-7 items-center justify-center rounded-lg bg-brand text-sm text-white">✦</span>
            <span className="hidden sm:inline">Limpiezas</span>
          </span>

          <nav className="-mx-1 flex flex-1 gap-1 overflow-x-auto px-1 text-sm" aria-label="Principal">
            {links.map((link) => (
              <NavLink key={link.to} to={link.to} className={navClass}>
                {link.label}
              </NavLink>
            ))}
          </nav>

          <div className="flex items-center gap-2 text-sm">
            <NavLink to="/cuenta" className={navClass} title="Mi cuenta">
              {user?.displayName}
            </NavLink>
            <button
              type="button"
              onClick={signOut}
              className="rounded-md border border-slate-300 px-3 py-1.5 transition hover:bg-slate-100 dark:border-slate-700 dark:hover:bg-slate-800"
            >
              Salir
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-4 py-6 sm:py-8">
        <Outlet />
      </main>
    </div>
  )
}
