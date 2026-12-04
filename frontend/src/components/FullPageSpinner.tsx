interface FullPageSpinnerProps {
  label?: string
}

export function FullPageSpinner({ label = 'Cargando...' }: FullPageSpinnerProps) {
  return (
    <div className="flex min-h-screen items-center justify-center gap-3 text-slate-600 dark:text-slate-300">
      <span
        className="size-5 animate-spin rounded-full border-2 border-current border-t-transparent"
        aria-hidden="true"
      />
      <span role="status">{label}</span>
    </div>
  )
}
