import { DIAS_SEMANA, type DiaSemana } from '@/api/types'
import { DIA_CORTO, DIA_LARGO } from '@/lib/format'

interface DiasSelectorProps {
  value: DiaSemana[]
  onChange: (dias: DiaSemana[]) => void
  error?: string
}

/** Botones L M X J V S D que se activan y desactivan. Devuelve siempre de lunes a domingo. */
export function DiasSelector({ value, onChange, error }: DiasSelectorProps) {
  function toggle(dia: DiaSemana) {
    const next = value.includes(dia) ? value.filter((d) => d !== dia) : [...value, dia]
    onChange(DIAS_SEMANA.filter((d) => next.includes(d)))
  }

  return (
    <div>
      <div role="group" aria-label="Dias de la semana" className="flex gap-1">
        {DIAS_SEMANA.map((dia) => {
          const active = value.includes(dia)
          return (
            <button
              key={dia}
              type="button"
              title={DIA_LARGO[dia]}
              aria-label={DIA_LARGO[dia]}
              aria-pressed={active}
              onClick={() => toggle(dia)}
              className={`size-8 rounded-md text-sm font-semibold transition ${
                active
                  ? 'bg-brand text-white'
                  : 'border border-slate-300 bg-white text-slate-600 hover:bg-slate-100 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-300 dark:hover:bg-slate-800'
              }`}
            >
              {DIA_CORTO[dia]}
            </button>
          )
        })}
      </div>
      {error && <p className="mt-1 text-sm text-red-600 dark:text-red-400">{error}</p>}
    </div>
  )
}

/** Version de solo lectura: "L · J" */
export function DiasLabel({ dias }: { dias: DiaSemana[] }) {
  return (
    <span className="inline-flex gap-0.5" aria-label={dias.map((d) => DIA_LARGO[d]).join(', ')}>
      {DIAS_SEMANA.map((dia) => (
        <span
          key={dia}
          aria-hidden
          className={`inline-flex size-5 items-center justify-center rounded text-[11px] font-semibold ${
            dias.includes(dia)
              ? 'bg-brand text-white'
              : 'bg-slate-100 text-slate-400 dark:bg-slate-800 dark:text-slate-600'
          }`}
        >
          {DIA_CORTO[dia]}
        </span>
      ))}
    </span>
  )
}
