import { useQuery } from '@tanstack/react-query'
import { useDeferredValue, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { clientesApi } from '@/api/resources'
import { Badge } from '@/components/Badge'
import { CheckboxField } from '@/components/Fields'
import { EmptyState, ErrorBanner, Loading } from '@/components/Feedback'
import { PageHeader } from '@/components/PageHeader'
import { TIPO_CLIENTE } from '@/lib/format'
import { ui } from '@/lib/ui'

export function ClientesPage() {
  const navigate = useNavigate()
  const [q, setQ] = useState('')
  const [soloActivos, setSoloActivos] = useState(true)
  // Mientras se escribe se sigue mostrando el resultado anterior: no parpadea en cada tecla.
  const deferredQ = useDeferredValue(q.trim())

  const clientes = useQuery({
    queryKey: queryKeys.clientes.search(deferredQ, soloActivos),
    queryFn: () => clientesApi.search(deferredQ, soloActivos),
    placeholderData: (previous) => previous,
  })

  return (
    <section className="flex flex-col gap-6">
      <PageHeader
        title="Clientes"
        description="Cada CIF es un cliente: la comunidad y su garaje, si tienen CIF distinto, van por separado."
        actions={
          <Link to="/clientes/nuevo" className={ui.btnPrimary}>
            Nuevo cliente
          </Link>
        }
      />

      <div className="flex flex-wrap items-center gap-4">
        <input
          type="search"
          aria-label="Buscar clientes"
          placeholder="Buscar por nombre, CIF, direccion o poblacion..."
          value={q}
          onChange={(event) => setQ(event.target.value)}
          className={`${ui.input} max-w-md`}
        />
        <CheckboxField label="Solo activos" checked={soloActivos} onChange={setSoloActivos} />
      </div>

      <ErrorBanner error={clientes.error} onRetry={() => clientes.refetch()} />
      {clientes.isPending && <Loading />}

      {clientes.data &&
        (clientes.data.length === 0 ? (
          <EmptyState>{q ? 'Ningun cliente coincide con la busqueda.' : 'Aun no hay clientes.'}</EmptyState>
        ) : (
          <div className={`${ui.card} overflow-x-auto p-0 sm:p-0`}>
            <table className={ui.table}>
              <thead className="border-b border-slate-200 dark:border-slate-800">
                <tr>
                  <th className={ui.th}>Cliente</th>
                  <th className={ui.th}>Tipo</th>
                  <th className={ui.th}>CIF</th>
                  <th className={ui.th}>Direccion</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {clientes.data.map((c) => (
                  <tr
                    key={c.id}
                    onClick={() => navigate(`/clientes/${c.id}`)}
                    className="cursor-pointer hover:bg-slate-50 dark:hover:bg-slate-800/50"
                  >
                    <td className={`${ui.td} font-medium`}>
                      <Link to={`/clientes/${c.id}`} className="hover:underline">
                        {c.nombre}
                      </Link>
                      {!c.activo && (
                        <span className="ml-2">
                          <Badge tone="gray">Baja</Badge>
                        </span>
                      )}
                    </td>
                    <td className={ui.td}>{TIPO_CLIENTE[c.tipo]}</td>
                    <td className={`${ui.td} tabular-nums`}>{c.cif}</td>
                    <td className={`${ui.td} text-slate-600 dark:text-slate-300`}>
                      {c.direccion}, {c.poblacion}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ))}
    </section>
  )
}
