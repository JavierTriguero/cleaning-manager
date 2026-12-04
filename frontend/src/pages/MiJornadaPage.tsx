import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useRef, useState } from 'react'

import { queryKeys } from '@/api/queryKeys'
import { fotosApi, jornadaApi } from '@/api/resources'
import type { MiParte } from '@/api/types'
import { useAuth } from '@/auth/useAuth'
import { Badge, EstadoParteBadge } from '@/components/Badge'
import { EmptyState, ErrorBanner, Loading } from '@/components/Feedback'
import { FotosGrid } from '@/components/Fotos'
import { addDays, today } from '@/lib/dates'
import { errorMessage } from '@/lib/errors'
import { emptyToNull, formatDate, formatDuration, formatLongDate, formatTime } from '@/lib/format'
import { reducirFoto } from '@/lib/images'
import { ui } from '@/lib/ui'

const DIAS_CONSULTA = 7

/**
 * La app del operario: sus trabajos del dia, uno debajo de otro, con lo necesario para
 * llegar, entrar y dejar constancia de lo hecho. Pensada para el movil y para usarla con
 * una mano: botones grandes y una sola accion principal por tarjeta.
 */
export function MiJornadaPage() {
  const { user } = useAuth()
  const [fecha, setFecha] = useState(today())
  const partes = useQuery({
    queryKey: queryKeys.jornada.partes(fecha),
    queryFn: () => jornadaApi.partes(fecha),
    // Al volver a la app (desde WhatsApp, por ejemplo) se recarga: la oficina puede haber cambiado algo.
    refetchOnWindowFocus: true,
  })

  const hechos = (partes.data ?? []).filter((p) => p.estado === 'REALIZADO').length
  const esHoy = fecha === today()
  // El backend deja consultar una semana hacia atras y otra hacia delante.
  const puedeAtras = fecha > addDays(today(), -DIAS_CONSULTA)
  const puedeAdelante = fecha < addDays(today(), DIAS_CONSULTA)

  return (
    <section className="mx-auto flex max-w-lg flex-col gap-4">
      <header>
        <h1 className="text-xl font-semibold">Hola, {user?.displayName.split(' ')[0]}</h1>
        <p className="text-sm capitalize text-slate-500 dark:text-slate-400">
          {formatLongDate(fecha)}
          {partes.data && partes.data.length > 0 && ` · ${hechos} de ${partes.data.length} hechos`}
        </p>
      </header>

      <div className="grid grid-cols-3 gap-2">
        <button
          type="button"
          className={ui.btnSecondary}
          disabled={!puedeAtras}
          onClick={() => setFecha(addDays(fecha, -1))}
        >
          ← Anterior
        </button>
        <button type="button" className={esHoy ? ui.btnPrimary : ui.btnSecondary} onClick={() => setFecha(today())}>
          Hoy
        </button>
        <button
          type="button"
          className={ui.btnSecondary}
          disabled={!puedeAdelante}
          onClick={() => setFecha(addDays(fecha, 1))}
        >
          Siguiente →
        </button>
      </div>

      <ErrorBanner error={partes.error} onRetry={() => partes.refetch()} />
      {partes.isPending && <Loading />}
      {partes.data?.length === 0 && <EmptyState>No tienes trabajos este dia.</EmptyState>}

      {partes.data?.map((parte) => (
        <ParteCard key={parte.id} parte={parte} accionesActivas={parte.fecha <= today()} />
      ))}

      <MisLlaves />
    </section>
  )
}

type Panel = 'terminar' | 'incidencia' | null

function ParteCard({ parte, accionesActivas }: { parte: MiParte; accionesActivas: boolean }) {
  const queryClient = useQueryClient()
  const [panel, setPanel] = useState<Panel>(null)
  const refrescar = () => queryClient.invalidateQueries({ queryKey: queryKeys.jornada.all })

  const iniciar = useMutation({ mutationFn: () => jornadaApi.iniciar(parte.id), onSuccess: refrescar })
  const abierto = parte.estado === 'PENDIENTE' || parte.estado === 'EN_CURSO'
  const { sitio } = parte
  const direccion = [sitio.direccion, sitio.codigoPostal, sitio.poblacion].filter(Boolean).join(', ')

  return (
    <article
      className={`${ui.card} flex flex-col gap-3 ${parte.estado === 'EN_CURSO' ? 'ring-2 ring-brand' : ''} ${
        parte.estado === 'CANCELADO' ? 'opacity-60' : ''
      }`}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <p className="text-2xl font-semibold tabular-nums">{formatTime(parte.horaPrevista) || 'Sin hora'}</p>
          <h2 className="text-lg font-semibold leading-tight">{sitio.nombre}</h2>
        </div>
        <EstadoParteBadge estado={parte.estado} />
      </div>

      <a
        href={`https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(direccion)}`}
        target="_blank"
        rel="noreferrer"
        className="text-sm text-brand underline-offset-2 hover:underline"
      >
        📍 {direccion}
      </a>

      <p>
        {parte.descripcion}
        {parte.duracionMinutos && (
          <span className="text-slate-500"> · {formatDuration(parte.duracionMinutos)}</span>
        )}
      </p>

      {(sitio.tieneAlarma || sitio.instruccionesAcceso) && (
        <details className="rounded-md bg-slate-50 px-3 py-2 text-sm dark:bg-slate-800/60">
          <summary className="cursor-pointer font-medium">
            Como entrar {sitio.tieneAlarma && <Badge tone="amber">Tiene alarma</Badge>}
          </summary>
          <p className="mt-2 whitespace-pre-line text-slate-600 dark:text-slate-300">
            {sitio.instruccionesAcceso ?? 'Sin instrucciones. Si tienes dudas, llama a la oficina.'}
          </p>
        </details>
      )}

      <Resumen parte={parte} />
      <FotosGrid ids={parte.fotos} />

      {accionesActivas && abierto && panel === null && (
        <div className="grid grid-cols-2 gap-2">
          {parte.estado === 'PENDIENTE' ? (
            <button
              type="button"
              className={`${ui.btnPrimary} py-3 text-base`}
              disabled={iniciar.isPending}
              onClick={() => iniciar.mutate()}
            >
              Empezar
            </button>
          ) : (
            <button type="button" className={`${ui.btnPrimary} py-3 text-base`} onClick={() => setPanel('terminar')}>
              Terminar
            </button>
          )}
          <button type="button" className={`${ui.btnDanger} py-3 text-base`} onClick={() => setPanel('incidencia')}>
            Incidencia
          </button>
          {parte.estado === 'PENDIENTE' && (
            <button
              type="button"
              className={`${ui.btnLink} col-span-2 py-1 text-center`}
              onClick={() => setPanel('terminar')}
            >
              Se me olvido empezar: terminar ya
            </button>
          )}
        </div>
      )}
      {iniciar.isError && <p className="text-sm text-red-600">{errorMessage(iniciar.error)}</p>}

      {panel === 'terminar' && <TerminarPanel parte={parte} onDone={() => setPanel(null)} />}
      {panel === 'incidencia' && <IncidenciaPanel parte={parte} onDone={() => setPanel(null)} />}

      {accionesActivas && parte.estado !== 'CANCELADO' && <SubirFoto parte={parte} />}
    </article>
  )
}

/** Lo ya registrado: horas, lo realizado y la incidencia. */
function Resumen({ parte }: { parte: MiParte }) {
  if (parte.estado === 'EN_CURSO') {
    return <p className="text-sm font-medium text-sky-700 dark:text-sky-300">Empezado a las {formatTime(parte.horaInicioReal)}</p>
  }
  return (
    <>
      {parte.estado === 'REALIZADO' && (
        <p className="text-sm text-emerald-700 dark:text-emerald-400">
          Hecho {parte.horaInicioReal ? `de ${formatTime(parte.horaInicioReal)} ` : ''}a{' '}
          {formatTime(parte.horaFinReal)}
          {parte.trabajosRealizados && `: ${parte.trabajosRealizados}`}
        </p>
      )}
      {parte.incidencia && (
        <p className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-800 dark:bg-red-950 dark:text-red-200">
          Incidencia: {parte.incidencia}
        </p>
      )}
    </>
  )
}

function TerminarPanel({ parte, onDone }: { parte: MiParte; onDone: () => void }) {
  const queryClient = useQueryClient()
  const [trabajos, setTrabajos] = useState(parte.descripcion)
  const [horaInicio, setHoraInicio] = useState('')
  const olvidado = parte.estado === 'PENDIENTE'

  const finalizar = useMutation({
    mutationFn: () =>
      jornadaApi.finalizar(parte.id, { trabajosRealizados: emptyToNull(trabajos), horaInicio: horaInicio || null }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.jornada.all })
      onDone()
    },
  })

  return (
    <div className="flex flex-col gap-3 rounded-lg border border-slate-200 p-3 dark:border-slate-700">
      <label className="flex flex-col gap-1.5">
        <span className={ui.label}>Que has hecho</span>
        <textarea
          className={ui.input}
          rows={2}
          maxLength={2000}
          value={trabajos}
          onChange={(e) => setTrabajos(e.target.value)}
        />
      </label>
      {olvidado && (
        <label className="flex flex-col gap-1.5">
          <span className={ui.label}>A que hora llegaste</span>
          <input type="time" className={ui.input} value={horaInicio} onChange={(e) => setHoraInicio(e.target.value)} />
        </label>
      )}
      {finalizar.isError && <p className="text-sm text-red-600">{errorMessage(finalizar.error)}</p>}
      <div className="grid grid-cols-2 gap-2">
        <button type="button" className={ui.btnSecondary} onClick={onDone}>
          Volver
        </button>
        <button
          type="button"
          className={`${ui.btnPrimary} py-3`}
          disabled={finalizar.isPending}
          onClick={() => finalizar.mutate()}
        >
          Terminado
        </button>
      </div>
    </div>
  )
}

function IncidenciaPanel({ parte, onDone }: { parte: MiParte; onDone: () => void }) {
  const queryClient = useQueryClient()
  const [descripcion, setDescripcion] = useState('')
  const reportar = useMutation({
    mutationFn: () => jornadaApi.incidencia(parte.id, descripcion.trim()),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.jornada.all })
      onDone()
    },
  })

  return (
    <div className="flex flex-col gap-3 rounded-lg border border-red-200 p-3 dark:border-red-900">
      <label className="flex flex-col gap-1.5">
        <span className={ui.label}>Que ha pasado</span>
        <textarea
          className={ui.input}
          rows={3}
          maxLength={2000}
          placeholder="No se puede entrar, falta material, el ascensor esta averiado..."
          value={descripcion}
          onChange={(e) => setDescripcion(e.target.value)}
        />
      </label>
      <p className={ui.muted}>Despues puedes anadir fotos. Si es urgente, llama tambien a la oficina.</p>
      {reportar.isError && <p className="text-sm text-red-600">{errorMessage(reportar.error)}</p>}
      <div className="grid grid-cols-2 gap-2">
        <button type="button" className={ui.btnSecondary} onClick={onDone}>
          Volver
        </button>
        <button
          type="button"
          className={`${ui.btnDanger} py-3`}
          disabled={reportar.isPending || descripcion.trim().length === 0}
          onClick={() => reportar.mutate()}
        >
          Enviar incidencia
        </button>
      </div>
    </div>
  )
}

/** Boton de camara: en el movil abre directamente la camara trasera. */
function SubirFoto({ parte }: { parte: MiParte }) {
  const queryClient = useQueryClient()
  const input = useRef<HTMLInputElement>(null)
  const subir = useMutation({
    mutationFn: async (file: File) => fotosApi.subir(parte.id, await reducirFoto(file)),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: queryKeys.jornada.all }),
  })

  if (parte.fotos.length >= 5) return null
  return (
    <div>
      <input
        ref={input}
        type="file"
        accept="image/*"
        capture="environment"
        className="hidden"
        onChange={(event) => {
          const file = event.target.files?.[0]
          if (file) subir.mutate(file)
          event.target.value = ''
        }}
      />
      <button
        type="button"
        className={`${ui.btnSecondary} w-full`}
        disabled={subir.isPending}
        onClick={() => input.current?.click()}
      >
        {subir.isPending ? 'Subiendo foto...' : '📷 Anadir foto'}
      </button>
      {subir.isError && <p className="mt-1 text-sm text-red-600">{errorMessage(subir.error, 'No se ha podido subir la foto')}</p>}
    </div>
  )
}

function MisLlaves() {
  const llaves = useQuery({ queryKey: queryKeys.jornada.llaves, queryFn: jornadaApi.llaves })
  if (!llaves.data || llaves.data.length === 0) return null

  return (
    <details className={ui.card}>
      <summary className="cursor-pointer font-semibold">Mis llaves ({llaves.data.length})</summary>
      <ul className="mt-3 divide-y divide-slate-100 text-sm dark:divide-slate-800">
        {llaves.data.map((l) => (
          <li key={l.id} className="flex justify-between gap-2 py-2">
            <span>
              <span className="font-medium">{l.clienteNombre}</span>
              {l.descripcion && <span className="text-slate-500"> · {l.descripcion}</span>}
            </span>
            <span className="text-right">
              <span className="block tabular-nums">{l.etiqueta}</span>
              <span className="text-xs text-slate-500">desde {formatDate(l.entregadaEl)}</span>
            </span>
          </li>
        ))}
      </ul>
    </details>
  )
}
