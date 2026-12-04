import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { Link } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { presupuestosApi } from '@/api/resources'
import type { EstadoPresupuesto } from '@/api/types'
import { EstadoPresupuestoBadge } from '@/components/Badge'
import { EmptyState, ErrorBanner, Loading } from '@/components/Feedback'
import { PageHeader } from '@/components/PageHeader'
import { ESTADO_PRESUPUESTO, formatDate, formatMoney } from '@/lib/format'
import { ui } from '@/lib/ui'

const FILTROS: (EstadoPresupuesto | undefined)[] = [undefined, 'BORRADOR', 'ENVIADO', 'ACEPTADO', 'RECHAZADO']

export function PresupuestosPage() {
  const [estado, setEstado] = useState<EstadoPresupuesto | undefined>(undefined)
  const params = { estado }
  const presupuestos = useQuery({
    queryKey: queryKeys.presupuestos.search(params),
    queryFn: () => presupuestosApi.search(params),
  })

  return (
    <section className="flex flex-col gap-6">
      <PageHeader
        title="Presupuestos"
        description="Se pueden modificar mientras se negocian. Al aceptarlos se crea el contrato."
        actions={
          <Link to="/presupuestos/nuevo" className={ui.btnPrimary}>
            Nuevo presupuesto
          </Link>
        }
      />

      <div className="flex flex-wrap gap-1 text-sm" role="group" aria-label="Filtrar por estado">
        {FILTROS.map((value) => (
          <button
            key={value ?? 'todos'}
            type="button"
            aria-pressed={estado === value}
            onClick={() => setEstado(value)}
            className={`rounded-md px-3 py-1.5 transition ${
              estado === value ? 'bg-brand text-white' : 'hover:bg-slate-200 dark:hover:bg-slate-800'
            }`}
          >
            {value ? ESTADO_PRESUPUESTO[value] : 'Todos'}
          </button>
        ))}
      </div>

      <ErrorBanner error={presupuestos.error} onRetry={() => presupuestos.refetch()} />
      {presupuestos.isPending && <Loading />}
      {presupuestos.data?.length === 0 && <EmptyState>No hay presupuestos.</EmptyState>}

      {presupuestos.data && presupuestos.data.length > 0 && (
        <div className={`${ui.card} overflow-x-auto p-0 sm:p-0`}>
          <table className={ui.table}>
            <thead className="border-b border-slate-200 dark:border-slate-800">
              <tr>
                <th className={ui.th}>Numero</th>
                <th className={ui.th}>Cliente</th>
                <th className={ui.th}>Fecha</th>
                <th className={`${ui.th} text-right`}>Importe/mes</th>
                <th className={ui.th}>Estado</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {presupuestos.data.map((p) => (
                <tr key={p.id}>
                  <td className={`${ui.td} font-medium tabular-nums`}>
                    <Link to={`/presupuestos/${p.id}`} className="hover:underline">
                      {p.numero}
                    </Link>
                  </td>
                  <td className={ui.td}>{p.cliente.nombre}</td>
                  <td className={ui.td}>{formatDate(p.fecha)}</td>
                  <td className={`${ui.td} text-right tabular-nums`}>{formatMoney(p.importeMensual)}</td>
                  <td className={ui.td}>
                    <EstadoPresupuestoBadge estado={p.estado} />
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
