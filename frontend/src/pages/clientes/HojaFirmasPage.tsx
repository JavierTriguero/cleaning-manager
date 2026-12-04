import { useQuery } from '@tanstack/react-query'
import { Link, useParams, useSearchParams } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { clientesApi, partesApi } from '@/api/resources'
import { ErrorBanner, Loading } from '@/components/Feedback'
import { currentMonth, monthRange, parseIsoDate } from '@/lib/dates'
import { formatMonth, formatTime } from '@/lib/format'

const weekday = new Intl.DateTimeFormat('es-ES', { weekday: 'short', day: '2-digit', month: '2-digit' })

/**
 * Hoja de firmas mensual de un cliente, lista para imprimir en A4. Recoge cada visita del
 * mes con su trabajo y operario; las horas salen rellenas si el parte ya se cerro y en
 * blanco si no, para completarlas a mano.
 *
 * Esta pagina usa colores claros fijos (sin variantes dark:) porque es un documento en papel.
 */
export function HojaFirmasPage() {
  const clienteId = Number(useParams().id)
  const [searchParams, setSearchParams] = useSearchParams()
  const mes = searchParams.get('mes') ?? currentMonth()
  const range = monthRange(mes)

  const cliente = useQuery({
    queryKey: queryKeys.clientes.detail(clienteId),
    queryFn: () => clientesApi.get(clienteId),
  })
  const filters = { ...range, clienteId }
  const partes = useQuery({ queryKey: queryKeys.partes.search(filters), queryFn: () => partesApi.search(filters) })

  const filas = (partes.data ?? []).filter((p) => p.estado !== 'CANCELADO')

  return (
    <div className="min-h-screen bg-white text-slate-900">
      <div className="no-print flex flex-wrap items-center gap-3 border-b border-slate-200 bg-slate-50 px-6 py-3 text-sm">
        <Link to={`/clientes/${clienteId}`} className="font-medium text-brand hover:underline">
          ← Volver al cliente
        </Link>
        <label className="ml-auto flex items-center gap-2">
          Mes
          <input
            type="month"
            value={mes}
            onChange={(event) => event.target.value && setSearchParams({ mes: event.target.value })}
            className="rounded-md border border-slate-300 bg-white px-2 py-1"
          />
        </label>
        <button
          type="button"
          onClick={() => window.print()}
          className="rounded-md bg-brand px-4 py-1.5 font-medium text-white hover:bg-brand-dark"
        >
          Imprimir
        </button>
      </div>

      <div className="mx-auto max-w-4xl px-6 py-8 print:max-w-none print:p-0">
        {(cliente.isPending || partes.isPending) && <Loading />}
        <ErrorBanner error={cliente.error ?? partes.error} />

        {cliente.data && partes.data && (
          <>
            <header className="mb-6 flex items-start justify-between gap-6 border-b-2 border-slate-900 pb-4">
              <div>
                <h1 className="text-xl font-bold uppercase tracking-wide">Hoja de firmas</h1>
                <p className="mt-1 text-base capitalize">{formatMonth(mes)}</p>
              </div>
              <div className="text-right text-sm">
                <p className="font-semibold">{cliente.data.nombre}</p>
                <p>CIF {cliente.data.cif}</p>
                <p>
                  {cliente.data.direccion}, {cliente.data.poblacion}
                </p>
              </div>
            </header>

            {filas.length === 0 ? (
              <p className="py-10 text-center text-sm text-slate-500">
                No hay trabajos planificados este mes. Genera los partes desde la pantalla de Partes.
              </p>
            ) : (
              <table className="w-full border-collapse text-sm">
                <thead>
                  <tr className="bg-slate-100 text-left">
                    <th className="border border-slate-400 px-2 py-1.5">Fecha</th>
                    <th className="border border-slate-400 px-2 py-1.5">Trabajo realizado</th>
                    <th className="border border-slate-400 px-2 py-1.5">Operario/a</th>
                    <th className="w-16 border border-slate-400 px-2 py-1.5">Entrada</th>
                    <th className="w-16 border border-slate-400 px-2 py-1.5">Salida</th>
                    <th className="w-32 border border-slate-400 px-2 py-1.5">Firma</th>
                  </tr>
                </thead>
                <tbody>
                  {filas.map((p) => (
                    <tr key={p.id} className="break-inside-avoid">
                      <td className="whitespace-nowrap border border-slate-400 px-2 py-2 capitalize">
                        {weekday.format(parseIsoDate(p.fecha))}
                      </td>
                      <td className="border border-slate-400 px-2 py-2">
                        {p.descripcion}
                        {p.trabajosRealizados && (
                          <span className="block text-xs text-slate-600">{p.trabajosRealizados}</span>
                        )}
                      </td>
                      <td className="border border-slate-400 px-2 py-2">{p.empleado?.nombre ?? ''}</td>
                      <td className="border border-slate-400 px-2 py-2 tabular-nums">
                        {formatTime(p.horaInicioReal)}
                      </td>
                      <td className="border border-slate-400 px-2 py-2 tabular-nums">{formatTime(p.horaFinReal)}</td>
                      <td className="h-10 border border-slate-400 px-2 py-2" />
                    </tr>
                  ))}
                </tbody>
              </table>
            )}

            <footer className="mt-10 grid grid-cols-2 gap-10 text-sm">
              <div className="border-t border-slate-400 pt-2">Conforme, por la comunidad / cliente</div>
              <div className="border-t border-slate-400 pt-2">Por la empresa de limpieza</div>
            </footer>
          </>
        )}
      </div>
    </div>
  )
}
