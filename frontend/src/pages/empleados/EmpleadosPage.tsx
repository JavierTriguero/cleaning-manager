import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { empleadosApi } from '@/api/resources'
import { Badge } from '@/components/Badge'
import { ContactLinks } from '@/components/ContactLinks'
import { EmptyState, ErrorBanner, Loading } from '@/components/Feedback'
import { PageHeader } from '@/components/PageHeader'
import { ui } from '@/lib/ui'

export function EmpleadosPage() {
  const empleados = useQuery({ queryKey: queryKeys.empleados.list, queryFn: empleadosApi.list })

  return (
    <section className="flex flex-col gap-6">
      <PageHeader
        title="Personal"
        actions={
          <Link to="/empleados/nuevo" className={ui.btnPrimary}>
            Nuevo empleado
          </Link>
        }
      />

      <ErrorBanner error={empleados.error} onRetry={() => empleados.refetch()} />
      {empleados.isPending && <Loading />}
      {empleados.data?.length === 0 && <EmptyState>Aun no hay nadie dado de alta.</EmptyState>}

      {empleados.data && empleados.data.length > 0 && (
        <div className={`${ui.card} overflow-x-auto p-0 sm:p-0`}>
          <table className={ui.table}>
            <thead className="border-b border-slate-200 dark:border-slate-800">
              <tr>
                <th className={ui.th}>Nombre</th>
                <th className={ui.th}>Telefono</th>
                <th className={ui.th}>App</th>
                <th className={ui.th}>Estado</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {empleados.data.map((e) => (
                <tr key={e.id} className={e.activo ? '' : 'text-slate-400'}>
                  <td className={`${ui.td} font-medium`}>
                    <Link to={`/empleados/${e.id}`} className="hover:underline">
                      {e.nombreCompleto}
                    </Link>
                  </td>
                  <td className={ui.td}>
                    <ContactLinks phone={e.telefono} />
                  </td>
                  <td className={ui.td}>
                    {e.username ? (
                      <Badge tone={e.accesoActivo ? 'green' : 'gray'}>
                        {e.username}
                        {e.accesoActivo ? '' : ' (bloqueado)'}
                      </Badge>
                    ) : (
                      <span className="text-slate-400">Sin acceso</span>
                    )}
                  </td>
                  <td className={ui.td}>
                    <Badge tone={e.activo ? 'green' : 'gray'}>{e.activo ? 'Activo' : 'Baja'}</Badge>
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
