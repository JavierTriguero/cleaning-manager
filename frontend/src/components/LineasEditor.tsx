import { formatDuration } from '@/lib/format'
import { emptyLinea, type LineaDraft } from '@/lib/lineas'
import { ui } from '@/lib/ui'
import { DiasSelector } from './DiasSelector'
import { EmpleadoSelect } from './Selects'
import { TextField } from './TextField'

interface LineasEditorProps {
  lineas: LineaDraft[]
  onChange: (lineas: LineaDraft[]) => void
  /** En contratos se asigna el operario habitual de cada trabajo. */
  withEmpleado: boolean
  /** Errores del backend, con claves como "lineas[0].dias". */
  fieldErrors: Record<string, string>
  disabled?: boolean
}

/**
 * Editor de los trabajos recurrentes de un presupuesto o contrato: "Zaguan y escalera,
 * L y J a las 8:00, 1 h". Es la pieza central de ambos formularios.
 */
export function LineasEditor({ lineas, onChange, withEmpleado, fieldErrors, disabled }: LineasEditorProps) {
  function update(index: number, patch: Partial<LineaDraft>) {
    onChange(lineas.map((linea, i) => (i === index ? { ...linea, ...patch } : linea)))
  }

  function move(index: number, delta: number) {
    const target = index + delta
    if (target < 0 || target >= lineas.length) return
    const next = [...lineas]
    const [item] = next.splice(index, 1)
    if (item) next.splice(target, 0, item)
    onChange(next)
  }

  const minutosSemana = lineas.reduce((total, l) => total + l.dias.length * (l.duracionMinutos || 0), 0)

  return (
    <div className="flex flex-col gap-3">
      {fieldErrors.lineas && <p className="text-sm text-red-600 dark:text-red-400">{fieldErrors.lineas}</p>}

      {lineas.map((linea, index) => {
        const err = (field: string) => fieldErrors[`lineas[${index}].${field}`]
        return (
          <fieldset
            key={linea.key}
            disabled={disabled}
            className="rounded-lg border border-slate-200 p-3 dark:border-slate-800"
          >
            <legend className="px-1 text-xs font-semibold uppercase tracking-wide text-slate-500">
              Trabajo {index + 1}
            </legend>
            <div className="grid gap-3 md:grid-cols-[2fr_auto]">
              <TextField
                label="Que se hace"
                placeholder="Zaguan, escalera completa, terraza..."
                value={linea.descripcion}
                maxLength={200}
                required
                error={err('descripcion')}
                onChange={(event) => update(index, { descripcion: event.target.value })}
              />
              <div className="flex flex-col gap-1.5">
                <span className={ui.label}>Dias</span>
                <DiasSelector value={linea.dias} onChange={(dias) => update(index, { dias })} error={err('dias')} />
              </div>
            </div>
            <div className="mt-3 grid gap-3 sm:grid-cols-2 md:grid-cols-4">
              <TextField
                label="Hora"
                type="time"
                value={linea.horaInicio ?? ''}
                error={err('horaInicio')}
                onChange={(event) => update(index, { horaInicio: event.target.value || null })}
              />
              <TextField
                label="Duracion (min)"
                type="number"
                min={5}
                max={720}
                step={5}
                required
                value={linea.duracionMinutos}
                error={err('duracionMinutos')}
                onChange={(event) => update(index, { duracionMinutos: Number(event.target.value) })}
              />
              {withEmpleado && (
                <div className="md:col-span-2">
                  <EmpleadoSelect
                    label="Operario habitual"
                    value={linea.empleadoId}
                    onChange={(empleadoId) => update(index, { empleadoId })}
                  />
                </div>
              )}
            </div>
            {!disabled && (
              <div className="mt-3 flex flex-wrap gap-3 text-sm">
                <button type="button" className={ui.btnLink} onClick={() => move(index, -1)} disabled={index === 0}>
                  Subir
                </button>
                <button
                  type="button"
                  className={ui.btnLink}
                  onClick={() => move(index, 1)}
                  disabled={index === lineas.length - 1}
                >
                  Bajar
                </button>
                <button
                  type="button"
                  className="text-sm font-medium text-red-600 hover:underline dark:text-red-400"
                  onClick={() => onChange(lineas.filter((_, i) => i !== index))}
                >
                  Quitar
                </button>
              </div>
            )}
          </fieldset>
        )
      })}

      <div className="flex flex-wrap items-center justify-between gap-3">
        {!disabled && (
          <button type="button" className={ui.btnSecondary} onClick={() => onChange([...lineas, emptyLinea()])}>
            + Anadir trabajo
          </button>
        )}
        {minutosSemana > 0 && (
          <p className={ui.muted}>
            Total: <strong>{formatDuration(minutosSemana)}</strong> a la semana
          </p>
        )}
      </div>
    </div>
  )
}
