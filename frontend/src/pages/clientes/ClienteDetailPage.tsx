import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { clientesApi, contratosApi, llavesApi, presupuestosApi } from '@/api/resources'
import type { Cliente, Llave } from '@/api/types'
import { Badge, EstadoContratoBadge, EstadoPresupuestoBadge } from '@/components/Badge'
import { ContactLinks } from '@/components/ContactLinks'
import { EmptyState, ErrorBanner, Loading } from '@/components/Feedback'
import { PageHeader } from '@/components/PageHeader'
import { EmpleadoSelect } from '@/components/Selects'
import { TextField } from '@/components/TextField'
import { currentMonth } from '@/lib/dates'
import { errorMessage } from '@/lib/errors'
import { emptyToNull, formatDate, formatMoney, TIPO_CLIENTE } from '@/lib/format'
import { ui } from '@/lib/ui'

export function ClienteDetailPage() {
  const clienteId = Number(useParams().id)
  const cliente = useQuery({
    queryKey: queryKeys.clientes.detail(clienteId),
    queryFn: () => clientesApi.get(clienteId),
  })

  if (cliente.isPending) return <Loading />
  if (cliente.isError) return <ErrorBanner error={cliente.error} onRetry={() => cliente.refetch()} />

  const c = cliente.data
  return (
    <section className="flex flex-col gap-6">
      <PageHeader
        title={c.nombre}
        description={
          <span className="flex flex-wrap items-center gap-2">
            <Badge tone="blue">{TIPO_CLIENTE[c.tipo]}</Badge>
            <span className="tabular-nums">{c.cif}</span>
            <span>·</span>
            <span>
              {c.direccion}, {c.codigoPostal ? `${c.codigoPostal} ` : ''}
              {c.poblacion}
            </span>
            {!c.activo && <Badge tone="gray">Baja</Badge>}
          </span>
        }
        actions={
          <>
            <Link to={`/clientes/${c.id}/hoja-firmas?mes=${currentMonth()}`} className={ui.btnSecondary}>
              Hoja de firmas
            </Link>
            <Link to={`/clientes/${c.id}/editar`} className={ui.btnPrimary}>
              Editar
            </Link>
          </>
        }
      />

      <div className="grid gap-6 lg:grid-cols-2">
        <Facturacion cliente={c} />
        <Acceso cliente={c} />
      </div>

      <Llaves clienteId={c.id} />
      <Documentos clienteId={c.id} />
    </section>
  )
}

function Facturacion({ cliente: c }: { cliente: Cliente }) {
  return (
    <div className={`${ui.card} flex flex-col gap-4`}>
      <h2 className="font-semibold">Facturacion y contacto</h2>
      {c.destinatarioFactura === 'SIN_DATOS' && (
        <p className="rounded-md bg-amber-50 px-3 py-2 text-sm text-amber-800 dark:bg-amber-950 dark:text-amber-200">
          Falta indicar a quien se envian las facturas: anade el administrador o una persona de contacto.
        </p>
      )}
      <dl className="grid gap-4 text-sm sm:grid-cols-2">
        <div>
          <dt className="flex items-center gap-2 font-medium">
            Administrador
            {c.destinatarioFactura === 'ADMINISTRADOR' && <Badge tone="green">Recibe las facturas</Badge>}
          </dt>
          <dd className="mt-1 space-y-1 text-slate-600 dark:text-slate-300">
            <div>{c.administradorNombre ?? '—'}</div>
            {c.administradorTelefono && <ContactLinks phone={c.administradorTelefono} />}
            {c.administradorEmail && <div>{c.administradorEmail}</div>}
          </dd>
        </div>
        <div>
          <dt className="flex items-center gap-2 font-medium">
            {c.contactoCargo ?? 'Contacto'}
            {c.destinatarioFactura === 'CONTACTO' && <Badge tone="green">Recibe las facturas</Badge>}
          </dt>
          <dd className="mt-1 space-y-1 text-slate-600 dark:text-slate-300">
            <div>{c.contactoNombre ?? '—'}</div>
            {c.contactoTelefono && <ContactLinks phone={c.contactoTelefono} />}
            {c.contactoEmail && <div>{c.contactoEmail}</div>}
          </dd>
        </div>
      </dl>
    </div>
  )
}

function Acceso({ cliente: c }: { cliente: Cliente }) {
  return (
    <div className={`${ui.card} flex flex-col gap-3`}>
      <h2 className="flex items-center gap-2 font-semibold">
        Acceso {c.tieneAlarma && <Badge tone="amber">Con alarma</Badge>}
      </h2>
      <p className="whitespace-pre-line text-sm text-slate-600 dark:text-slate-300">
        {c.instruccionesAcceso ?? 'Sin instrucciones de acceso.'}
      </p>
      {c.notas && (
        <>
          <h3 className="text-sm font-medium">Notas internas</h3>
          <p className="whitespace-pre-line text-sm text-slate-600 dark:text-slate-300">{c.notas}</p>
        </>
      )}
    </div>
  )
}

function Llaves({ clienteId }: { clienteId: number }) {
  const queryClient = useQueryClient()
  const llaves = useQuery({
    queryKey: queryKeys.llaves.byCliente(clienteId),
    queryFn: () => llavesApi.byCliente(clienteId),
  })
  const [etiqueta, setEtiqueta] = useState('')
  const [descripcion, setDescripcion] = useState('')

  const invalidate = () => queryClient.invalidateQueries({ queryKey: queryKeys.llaves.all })

  const create = useMutation({
    mutationFn: () => llavesApi.create(clienteId, { etiqueta: etiqueta.trim(), descripcion: emptyToNull(descripcion) }),
    onSuccess: async () => {
      setEtiqueta('')
      setDescripcion('')
      await invalidate()
    },
  })

  function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (etiqueta.trim()) create.mutate()
  }

  return (
    <div className={`${ui.card} flex flex-col gap-4`}>
      <div>
        <h2 className="font-semibold">Llaves</h2>
        <p className={ui.muted}>Quien tiene cada llave, mando o tarjeta de este cliente.</p>
      </div>

      <ErrorBanner error={llaves.error} />
      {llaves.data && llaves.data.length === 0 && <p className={ui.muted}>No hay llaves registradas.</p>}
      {llaves.data && llaves.data.length > 0 && (
        <ul className="divide-y divide-slate-100 dark:divide-slate-800">
          {llaves.data.map((llave) => (
            <LlaveRow key={llave.id} llave={llave} onChanged={invalidate} />
          ))}
        </ul>
      )}

      <form onSubmit={handleCreate} className="grid gap-3 sm:grid-cols-[10rem_1fr_auto] sm:items-end">
        <TextField
          label="Etiqueta"
          placeholder="MAYOR-12"
          maxLength={50}
          value={etiqueta}
          onChange={(event) => setEtiqueta(event.target.value)}
        />
        <TextField
          label="Que abre"
          placeholder="Portal y cuarto de limpieza"
          maxLength={200}
          value={descripcion}
          onChange={(event) => setDescripcion(event.target.value)}
        />
        <button type="submit" className={ui.btnSecondary} disabled={create.isPending || !etiqueta.trim()}>
          Anadir llave
        </button>
      </form>
      {create.isError && <p className="text-sm text-red-600">{errorMessage(create.error)}</p>}
    </div>
  )
}

function LlaveRow({ llave, onChanged }: { llave: Llave; onChanged: () => Promise<unknown> }) {
  const [empleadoId, setEmpleadoId] = useState<number | null>(null)
  const entregar = useMutation({
    mutationFn: (id: number) => llavesApi.entregar(llave.id, id),
    onSuccess: onChanged,
  })
  const devolver = useMutation({ mutationFn: () => llavesApi.devolver(llave.id), onSuccess: onChanged })
  const remove = useMutation({ mutationFn: () => llavesApi.remove(llave.id), onSuccess: onChanged })
  const error = entregar.error ?? devolver.error ?? remove.error

  return (
    <li className="flex flex-col gap-2 py-3 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <span className="font-medium tabular-nums">{llave.etiqueta}</span>
        {llave.descripcion && <span className="text-slate-500"> · {llave.descripcion}</span>}
        <div className="text-sm">
          {llave.empleado ? (
            <span>
              La tiene <strong>{llave.empleado.nombre}</strong> desde el {formatDate(llave.entregadaEl)}
            </span>
          ) : (
            <span className="text-emerald-700 dark:text-emerald-400">En la oficina</span>
          )}
        </div>
        {error && <p className="text-sm text-red-600">{errorMessage(error)}</p>}
      </div>
      <div className="flex flex-wrap items-end gap-2">
        {llave.empleado ? (
          <button type="button" className={ui.btnSecondary} onClick={() => devolver.mutate()}>
            Devuelta a oficina
          </button>
        ) : (
          <>
            <div className="w-48">
              <EmpleadoSelect label="Entregar a" value={empleadoId} onChange={setEmpleadoId} emptyLabel="Elige..." />
            </div>
            <button
              type="button"
              className={ui.btnSecondary}
              disabled={empleadoId === null}
              onClick={() => empleadoId !== null && entregar.mutate(empleadoId)}
            >
              Entregar
            </button>
            <button
              type="button"
              className="px-2 text-sm text-red-600 hover:underline"
              onClick={() => {
                if (window.confirm(`Borrar la llave ${llave.etiqueta}?`)) remove.mutate()
              }}
            >
              Borrar
            </button>
          </>
        )}
      </div>
    </li>
  )
}

function Documentos({ clienteId }: { clienteId: number }) {
  const contratos = useQuery({
    queryKey: queryKeys.contratos.search({ clienteId }),
    queryFn: () => contratosApi.search({ clienteId }),
  })
  const presupuestos = useQuery({
    queryKey: queryKeys.presupuestos.search({ clienteId }),
    queryFn: () => presupuestosApi.search({ clienteId }),
  })

  return (
    <div className="grid gap-6 lg:grid-cols-2">
      <div className={`${ui.card} flex flex-col gap-3`}>
        <div className="flex items-center justify-between">
          <h2 className="font-semibold">Contratos</h2>
          <Link to={`/contratos/nuevo?clienteId=${clienteId}`} className={ui.btnLink}>
            Nuevo contrato
          </Link>
        </div>
        {contratos.data?.length === 0 && <EmptyState>Sin contratos.</EmptyState>}
        <ul className="divide-y divide-slate-100 text-sm dark:divide-slate-800">
          {contratos.data?.map((c) => (
            <li key={c.id} className="flex items-center justify-between gap-2 py-2">
              <Link to={`/contratos/${c.id}`} className="font-medium hover:underline">
                {c.numero}
              </Link>
              <span className="text-slate-500">desde {formatDate(c.fechaInicio)}</span>
              <span className="tabular-nums">{formatMoney(c.importeMensual)}/mes</span>
              <EstadoContratoBadge estado={c.estado} />
            </li>
          ))}
        </ul>
      </div>
      <div className={`${ui.card} flex flex-col gap-3`}>
        <div className="flex items-center justify-between">
          <h2 className="font-semibold">Presupuestos</h2>
          <Link to={`/presupuestos/nuevo?clienteId=${clienteId}`} className={ui.btnLink}>
            Nuevo presupuesto
          </Link>
        </div>
        {presupuestos.data?.length === 0 && <EmptyState>Sin presupuestos.</EmptyState>}
        <ul className="divide-y divide-slate-100 text-sm dark:divide-slate-800">
          {presupuestos.data?.map((p) => (
            <li key={p.id} className="flex items-center justify-between gap-2 py-2">
              <Link to={`/presupuestos/${p.id}`} className="font-medium hover:underline">
                {p.numero}
              </Link>
              <span className="text-slate-500">{formatDate(p.fecha)}</span>
              <span className="tabular-nums">{formatMoney(p.importeMensual)}/mes</span>
              <EstadoPresupuestoBadge estado={p.estado} />
            </li>
          ))}
        </ul>
      </div>
    </div>
  )
}
