import { Link } from 'react-router-dom'

export function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-3 bg-slate-50 px-4 text-center dark:bg-slate-950">
      <p className="text-4xl font-semibold text-slate-900 dark:text-slate-100">404</p>
      <p className="text-slate-500 dark:text-slate-400">Esta pagina no existe.</p>
      <Link to="/" className="text-sm font-medium underline">
        Volver al inicio
      </Link>
    </div>
  )
}
