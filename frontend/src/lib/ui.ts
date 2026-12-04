/**
 * Clases de Tailwind compartidas. Mantenerlas aqui evita que cada pagina tenga su propia
 * version de "boton principal" con un tono ligeramente distinto.
 */
export const ui = {
  btnPrimary:
    'inline-flex items-center justify-center gap-2 rounded-md bg-brand px-4 py-2 text-sm font-medium text-white transition hover:bg-brand-dark disabled:cursor-not-allowed disabled:opacity-60',
  btnSecondary:
    'inline-flex items-center justify-center gap-2 rounded-md border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 transition hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-60 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800',
  btnDanger:
    'inline-flex items-center justify-center gap-2 rounded-md border border-red-300 bg-white px-4 py-2 text-sm font-medium text-red-700 transition hover:bg-red-50 disabled:cursor-not-allowed disabled:opacity-60 dark:border-red-800 dark:bg-slate-900 dark:text-red-400 dark:hover:bg-red-950',
  btnLink: 'text-sm font-medium text-brand underline-offset-2 hover:underline',
  input:
    'w-full rounded-md border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 outline-none transition placeholder:text-slate-400 focus:ring-2 focus:ring-brand/40 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-100 dark:placeholder:text-slate-500',
  label: 'text-sm font-medium text-slate-700 dark:text-slate-200',
  card: 'rounded-xl border border-slate-200 bg-white p-4 shadow-sm dark:border-slate-800 dark:bg-slate-900 sm:p-6',
  muted: 'text-sm text-slate-500 dark:text-slate-400',
  table: 'w-full text-left text-sm',
  th: 'px-3 py-2 text-xs font-semibold uppercase tracking-wide text-slate-500 dark:text-slate-400',
  td: 'px-3 py-2 align-top',
} as const
