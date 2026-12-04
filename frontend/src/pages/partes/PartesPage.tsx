import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'

import { queryKeys } from '@/api/queryKeys'
import { partesApi } from '@/api/resources'
import { ESTADOS_PARTE, type EstadoParte, type Parte, type ParteFilters } from '@/api/types'
import { Badge, EstadoParteBadge } from '@/components/Badge'
import { ErrorBanner, Loading } from '@/components/Feedback'
import { SelectField } from '@/components/Fields'
import { PageHeader } from '@/components/PageHeader'
import { ClienteSelect, EmpleadoSelect } from '@/components/Selects'
import { addDays, daysBetween, startOfWeek, today } from '@/lib/dates'
import { ESTADO_PARTE, formatDate, formatDuration, formatLongDate, formatTime, whatsappUrl } from '@/lib/format'
import { ui } from '@/lib/ui'
import { ParteModal } from './ParteModal'

type Editing = { parte?: Parte; fecha: string } | null

/**
 * Planificacion semanal: los partes de lunes a domingo, agrupados por dia. Desde aqui se
 * generan los partes de los contratos, se crean trabajos puntuales y se avisa a cada
 * operario por WhatsApp de lo que tiene ese dia.
 */
export function PartesPage() {
  const queryClient = useQueryClient()
  const [lunes, setLunes] = useState(() => startOfWeek(today()))
  const [empleadoId, setEmpleadoId] = useState<number | null>(null)
  const [clienteId, setClienteId] = useState<number | null>(null)
  const [estado, setEstado] = useState<EstadoParte | ''>('')
  const [editing, setEditing] = useState<Editing>(null)

  const domingo = addDays(lunes, 6)
  const filters: ParteFilters = {
    desde: lunes,
    hasta: domingo,
    empleadoId: empleadoId ?? undefined,
    clienteId: clienteId ?? undefined,
    estado: estado || undefined,
  }
  const partes = useQuery({
    queryKey: queryKeys.partes.search(filters),
    queryFn: () => partesApi.search(filters),
    placeholderData: (previous) => previous,
  })

  const generar = useMutation({
    mutationFn: () => partesApi.generar(lunes, domingo),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: queryKeys.partes.all }),
  })

  const porDia = new Map<string, Parte[]>()
  for (const parte of partes.data ?? []) {
    porDia.set(parte.fecha, [...(porDia.get(parte.fecha) ?? []), parte])
  }
  const sinAsignar = (partes.data ?? []).filter((p) => !p.empleado && p.estado === 'PENDIENTE').length

  return (
    <section className="flex flex-col gap-6">
      <PageHeader
        title="Partes de trabajo"
        description={`Semana del ${formatDate(lunes)} al ${formatDate(domingo)}`}
        actions={
          <>
            <button
              type="button"
              className={ui.btnSecondary}
              disabled={generar.isPending}
              onClick={() => generar.mutate()}
              title="Crea los partes de los contratos en vigor que aun no existan"
            >
              {generar.isPending ? 'Generando...' : 'Generar partes de la semana'}
            </button>
            <button type="button" className={ui.btnPrimary} onClick={() => setEditing({ fecha: today() })}>
              Trabajo puntual
            </button>
          </>
        }
      />

      <div className="flex flex-wrap items-end gap-3">
        <div className="flex gap-1">
          <button type="button" className={ui.btnSecondary} onClick={() => setLunes(addDays(lunes, -7))}>
            ← Anterior
          </button>
          <button type="button" className={ui.btnSecondary} onClick={() => setLunes(startOfWeek(today()))}>
            Hoy
          </button>
          <button type="button" className={ui.btnSecondary} onClick={() => setLunes(addDays(lunes, 7))}>
            Siguiente →
          </button>
        </div>
        <div className="w-48">
          <EmpleadoSelect label="Operario" value={empleadoId} onChange={setEmpleadoId} emptyLabel="Todos" />
        </div>
        <div className="w-64">
          <ClienteSelect label="Cliente" value={clienteId} onChange={setClienteId} emptyLabel="Todos" />
        </div>
        <div className="w-40">
          <SelectField label="Estado" value={estado} onChange={(e) => setEstado(e.target.value as EstadoParte | '')}>
            <option value="">Todos</option>
            {ESTADOS_PARTE.map((value) => (
              <option key={value} value={value}>
                {ESTADO_PARTE[value]}
              </option>
            ))}
          </SelectField>
        </div>
      </div>

      {generar.isSuccess && (
        <p role="status" className="text-sm text-emerald-700 dark:text-emerald-400">
          {generar.data.creados === 0
            ? 'No habia partes nuevos que crear: la semana ya estaba al dia.'
            : `Se han creado ${generar.data.creados} partes.`}
        </p>
      )}
      <ErrorBanner error={generar.error} />
      <ErrorBanner error={partes.error} onRetry={() => partes.refetch()} />
      {sinAsignar > 0 && (
        <p className="rounded-md bg-amber-50 px-4 py-3 text-sm text-amber-900 dark:bg-amber-950 dark:text-amber-200">
          Hay {sinAsignar} {sinAsignar === 1 ? 'parte pendiente' : 'partes pendientes'} sin operario asignado.
        </p>
      )}
      {partes.isPending && <Loading />}

      {partes.data && (
        <div className="flex flex-col gap-4">
          {daysBetween(lunes, domingo).map((dia) => (
            <DiaCard
              key={dia}
              dia={dia}
              partes={porDia.get(dia) ?? []}
              onOpen={(parte) => setEditing({ parte, fecha: dia })}
              onNew={() => setEditing({ fecha: dia })}
            />
          ))}
        </div>
      )}

      {editing && <ParteModal parte={editing.parte} fecha={editing.fecha} onClose={() => setEditing(null)} />}
    </section>
  )
}

interface DiaCardProps {
  dia: string
  partes: Parte[]
  onOpen: (parte: Parte) => void
  onNew: () => void
}

function DiaCard({ dia, partes, onOpen, onNew }: DiaCardProps) {
  const esHoy = dia === today()
  const operarios = agruparPorOperario(partes.filter((p) => p.estado !== 'CANCELADO'))

  return (
    <article className={`${ui.card} p-0 sm:p-0 ${esHoy ? 'ring-2 ring-brand' : ''}`}>
      <header className="flex flex-wrap items-center gap-x-4 gap-y-2 border-b border-slate-100 px-4 py-3 dark:border-slate-800">
        <h2 className="font-semibold capitalize">
          {formatLongDate(dia)} {esHoy && <Badge tone="blue">Hoy</Badge>}
        </h2>
        <span className={ui.muted}>
          {partes.length} {partes.length === 1 ? 'parte' : 'partes'}
        </span>
        <div className="flex flex-wrap gap-x-3 gap-y-1 text-sm">
          {operarios.map(({ nombre, telefono, partes: suyos }) => (
            <a
              key={telefono}
              href={whatsappUrl(telefono, mensajeDelDia(nombre, dia, suyos))}
              target="_blank"
              rel="noreferrer"
              className="font-medium text-emerald-700 hover:underline dark:text-emerald-400"
              title={`Enviar a ${nombre} sus trabajos del dia por WhatsApp`}
            >
              WhatsApp a {nombre.split(' ')[0]} ({suyos.length})
            </a>
          ))}
        </div>
        <button type="button" className={`${ui.btnLink} ml-auto`} onClick={onNew}>
          + Puntual
        </button>
      </header>

      {partes.length === 0 ? (
        <p className="px-4 py-3 text-sm text-slate-400">Sin trabajos.</p>
      ) : (
        <ul className="divide-y divide-slate-100 dark:divide-slate-800">
          {partes.map((parte) => (
            <li key={parte.id}>
              <button
                type="button"
                onClick={() => onOpen(parte)}
                className={`grid w-full grid-cols-[3.5rem_1fr] gap-x-3 gap-y-1 px-4 py-2.5 text-left text-sm transition hover:bg-slate-50 sm:grid-cols-[3.5rem_2fr_2fr_1.5fr_auto] sm:items-center dark:hover:bg-slate-800/50 ${
                  parte.estado === 'CANCELADO' ? 'opacity-50' : ''
                }`}
              >
                <span className="font-medium tabular-nums">{formatTime(parte.horaPrevista) || '—'}</span>
                <span className="min-w-0">
                  <span className="block truncate font-medium">{parte.cliente.nombre}</span>
                  <span className="block truncate text-xs text-slate-500">{parte.cliente.direccion}</span>
                </span>
                <span className="col-start-2 min-w-0 sm:col-start-auto">
                  {parte.descripcion}
                  {parte.duracionMinutos && (
                    <span className="text-slate-500"> · {formatDuration(parte.duracionMinutos)}</span>
                  )}
                  {!parte.recurrente && (
                    <span className="ml-1">
                      <Badge tone="blue">Puntual</Badge>
                    </span>
                  )}
                </span>
                <span className="col-start-2 sm:col-start-auto">
                  {parte.empleado?.nombre ?? <span className="text-amber-700 dark:text-amber-400">Sin asignar</span>}
                </span>
                <span className="col-start-2 flex items-center gap-1 sm:col-start-auto">
                  <EstadoParteBadge estado={parte.estado} />
                  {parte.fotos.length > 0 && (
                    <span title={`${parte.fotos.length} fotos`} aria-label={`${parte.fotos.length} fotos`}>
                      📷
                    </span>
                  )}
                </span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </article>
  )
}

function agruparPorOperario(partes: Parte[]) {
  const grupos = new Map<number, { nombre: string; telefono: string; partes: Parte[] }>()
  for (const parte of partes) {
    if (!parte.empleado) continue
    const grupo = grupos.get(parte.empleado.id) ?? {
      nombre: parte.empleado.nombre,
      telefono: parte.empleado.telefono,
      partes: [],
    }
    grupo.partes.push(parte)
    grupos.set(parte.empleado.id, grupo)
  }
  return [...grupos.values()]
}

/** Texto del WhatsApp: "Hola Carmen, tus trabajos del lunes 7 de diciembre: ..." */
function mensajeDelDia(nombre: string, dia: string, partes: Parte[]): string {
  const lineas = partes.map((p) => {
    const hora = formatTime(p.horaPrevista)
    return `• ${hora ? `${hora} ` : ''}${p.cliente.nombre} (${p.cliente.direccion}): ${p.descripcion}`
  })
  return [`Hola ${nombre.split(' ')[0]}, tus trabajos del ${formatLongDate(dia)}:`, ...lineas].join('\n')
}
