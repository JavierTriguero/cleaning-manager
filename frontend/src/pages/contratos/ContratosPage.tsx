import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { Link } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { contratosApi } from '@/api/resources'
import type { EstadoContrato } from '@/api/types'
import { EstadoContratoBadge } from '@/components/Badge'
import { EmptyState, ErrorBanner, Loading } from '@/components/Feedback'
import { PageHeader } from '@/components/PageHeader'
import { formatDate, formatMoney } from '@/lib/format'
import { ui } from '@/lib/ui'

export function ContratosPage() {
  const [estado, setEstado] = useState<EstadoContrato | undefined>('ACTIVO')
  const params = { estado }
  const contratos = useQuery({
    queryKey: queryKeys.contratos.search(params),
    queryFn: () => contratosApi.search(params),
  })

  const totalMensual = (contratos.data ?? [])
    .filter((c) => c.estado === 'ACTIVO')
    .reduce((sum, c) => sum + Number(c.importeMensual), 0)

  return (
    <section className="flex flex-col gap-6">
      <PageHeader
        title="Contratos"
        description={
          estado === 'ACTIVO' && contratos.data
            ? `${contratos.data.length} contratos activos · ${formatMoney(totalMensual)} al mes`
            : undefined
        }
        actions={
          <Link to="/contratos/nuevo" className={ui.btnPrimary}>
            Nuevo contrato
          </Link>
        }
      />

      <div className="flex gap-1 text-sm" role="group" aria-label="Filtrar por estado">
        {([['ACTIVO', 'Activos'], ['FINALIZADO', 'Finalizados'], [undefined, 'Todos']] as const).map(
          ([value, label]) => (
            <button
              key={label}
              type="button"
              aria-pressed={estado === value}
              onClick={() => setEstado(value)}
              className={`rounded-md px-3 py-1.5 transition ${
                estado === value ? 'bg-brand text-white' : 'hover:bg-slate-200 dark:hover:bg-slate-800'
              }`}
            >
              {label}
            </button>
          ),
        )}
      </div>

      <ErrorBanner error={contratos.error} onRetry={() => contratos.refetch()} />
      {contratos.isPending && <Loading />}
      {contratos.data?.length === 0 && <EmptyState>No hay contratos.</EmptyState>}

      {contratos.data && contratos.data.length > 0 && (
        <div className={`${ui.card} overflow-x-auto p-0 sm:p-0`}>
          <table className={ui.table}>
            <thead className="border-b border-slate-200 dark:border-slate-800">
              <tr>
                <th className={ui.th}>Numero</th>
                <th className={ui.th}>Cliente</th>
                <th className={ui.th}>Vigencia</th>
                <th className={`${ui.th} text-right`}>Importe/mes</th>
                <th className={ui.th}>Estado</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {contratos.data.map((c) => (
                <tr key={c.id}>
                  <td className={`${ui.td} font-medium tabular-nums`}>
                    <Link to={`/contratos/${c.id}`} className="hover:underline">
                      {c.numero}
                    </Link>
                  </td>
                  <td className={ui.td}>
                    <Link to={`/clientes/${c.cliente.id}`} className="hover:underline">
                      {c.cliente.nombre}
                    </Link>
                  </td>
                  <td className={ui.td}>
                    {formatDate(c.fechaInicio)}
                    {c.fechaFin && ` → ${formatDate(c.fechaFin)}`}
                  </td>
                  <td className={`${ui.td} text-right tabular-nums`}>{formatMoney(c.importeMensual)}</td>
                  <td className={ui.td}>
                    <EstadoContratoBadge estado={c.estado} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
