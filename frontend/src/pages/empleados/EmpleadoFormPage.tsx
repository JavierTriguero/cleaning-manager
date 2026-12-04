import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { empleadosApi, llavesApi } from '@/api/resources'
import type { Empleado, EmpleadoInput } from '@/api/types'
import { ContactLinks } from '@/components/ContactLinks'
import { ErrorBanner, Loading } from '@/components/Feedback'
import { CheckboxField, TextAreaField } from '@/components/Fields'
import { PageHeader } from '@/components/PageHeader'
import { TextField } from '@/components/TextField'
import { today } from '@/lib/dates'
import { fieldErrorsOf } from '@/lib/errors'
import { emptyToNull, formatDate, whatsappUrl } from '@/lib/format'
import { ui } from '@/lib/ui'

export function EmpleadoFormPage() {
  const { id } = useParams()
  const empleadoId = id ? Number(id) : null
  const empleado = useQuery({
    queryKey: queryKeys.empleados.detail(empleadoId ?? 0),
    queryFn: () => empleadosApi.get(empleadoId ?? 0),
    enabled: empleadoId !== null,
  })

  if (empleadoId !== null && empleado.isPending) return <Loading />
  if (empleado.isError) return <ErrorBanner error={empleado.error} />

  return (
    <section className="flex flex-col gap-6">
      <EmpleadoForm key={empleadoId ?? 'nuevo'} empleado={empleado.data} />
      {empleado.data && (
        <div className="grid gap-6 lg:grid-cols-2">
          <AccesoPanel empleado={empleado.data} />
          <LlavesPanel empleadoId={empleado.data.id} />
        </div>
      )}
    </section>
  )
}

function EmpleadoForm({ empleado }: { empleado?: Empleado }) {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [form, setForm] = useState({
    nombre: empleado?.nombre ?? '',
    apellidos: empleado?.apellidos ?? '',
    dni: empleado?.dni ?? '',
    telefono: empleado?.telefono ?? '',
    fechaAlta: empleado?.fechaAlta ?? today(),
    activo: empleado?.activo ?? true,
    notas: empleado?.notas ?? '',
  })

  const save = useMutation({
    mutationFn: (input: EmpleadoInput) =>
      empleado ? empleadosApi.update(empleado.id, input) : empleadosApi.create(input),
    onSuccess: async (saved) => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.empleados.all })
      if (!empleado) navigate(`/empleados/${saved.id}`, { replace: true })
    },
  })
  const errors = fieldErrorsOf(save.error)

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    save.mutate({
      nombre: form.nombre.trim(),
      apellidos: form.apellidos.trim(),
      dni: emptyToNull(form.dni),
      telefono: form.telefono.trim(),
      fechaAlta: form.fechaAlta,
      activo: form.activo,
      notas: emptyToNull(form.notas),
    })
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-6">
      <PageHeader
        title={empleado ? empleado.nombreCompleto : 'Nuevo empleado'}
        description={empleado && <ContactLinks phone={empleado.telefono} />}
        actions={
          <>
            <Link to="/empleados" className={ui.btnSecondary}>
              Volver
            </Link>
            <button type="submit" className={ui.btnPrimary} disabled={save.isPending}>
              {save.isPending ? 'Guardando...' : 'Guardar'}
            </button>
          </>
        }
      />
      {Object.keys(errors).length === 0 && <ErrorBanner error={save.error} />}
      {save.isSuccess && empleado && (
        <p role="status" className="text-sm text-emerald-700 dark:text-emerald-400">
          Cambios guardados.
        </p>
      )}

      <fieldset className={`${ui.card} grid gap-4 sm:grid-cols-2`}>
        <legend className="sr-only">Datos personales</legend>
        <TextField
          label="Nombre"
          required
          maxLength={100}
          value={form.nombre}
          error={errors.nombre}
          onChange={(e) => setForm({ ...form, nombre: e.target.value })}
        />
        <TextField
          label="Apellidos"
          required
          maxLength={150}
          value={form.apellidos}
          error={errors.apellidos}
          onChange={(e) => setForm({ ...form, apellidos: e.target.value })}
        />
        <TextField
          label="Telefono (WhatsApp)"
          type="tel"
          required
          maxLength={20}
          value={form.telefono}
          error={errors.telefono}
          onChange={(e) => setForm({ ...form, telefono: e.target.value })}
        />
        <TextField
          label="DNI / NIE"
          maxLength={20}
          value={form.dni}
          error={errors.dni}
          onChange={(e) => setForm({ ...form, dni: e.target.value })}
        />
        <TextField
          label="Fecha de alta"
          type="date"
          required
          value={form.fechaAlta}
          error={errors.fechaAlta}
          onChange={(e) => setForm({ ...form, fechaAlta: e.target.value })}
        />
        <div className="flex items-end pb-2">
          <CheckboxField
            label="En plantilla"
            hint="Al dar de baja se le bloquea el acceso y deja de recibir partes."
            checked={form.activo}
            onChange={(activo) => setForm({ ...form, activo })}
          />
        </div>
        <div className="sm:col-span-2">
          <TextAreaField
            label="Notas"
            maxLength={2000}
            value={form.notas}
            error={errors.notas}
            onChange={(e) => setForm({ ...form, notas: e.target.value })}
          />
        </div>
      </fieldset>
    </form>
  )
}

function AccesoPanel({ empleado }: { empleado: Empleado }) {
  const queryClient = useQueryClient()
  const [username, setUsername] = useState(empleado.username ?? '')
  const [password, setPassword] = useState('')

  const onSuccess = async () => {
    setPassword('')
    await queryClient.invalidateQueries({ queryKey: queryKeys.empleados.all })
  }
  const grant = useMutation({
    mutationFn: () => empleadosApi.grantAccess(empleado.id, { username: username.trim(), password }),
    onSuccess,
  })
  const revoke = useMutation({ mutationFn: () => empleadosApi.revokeAccess(empleado.id), onSuccess })
  const errors = fieldErrorsOf(grant.error)

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    grant.mutate()
  }

  const mensaje =
    `Hola ${empleado.nombre}, ya tienes acceso a la aplicacion de la empresa.\n` +
    `Usuario: ${username.trim()}\nEntra en: ${window.location.origin}`

  return (
    <form onSubmit={handleSubmit} className={`${ui.card} flex flex-col gap-4`}>
      <div>
        <h2 className="font-semibold">Acceso a la aplicacion</h2>
        <p className={ui.muted}>
          {empleado.username
            ? empleado.accesoActivo
              ? `Puede entrar como "${empleado.username}".`
              : `La cuenta "${empleado.username}" esta bloqueada.`
            : 'Todavia no tiene cuenta.'}
        </p>
      </div>
      <TextField
        label="Usuario"
        autoComplete="off"
        autoCapitalize="none"
        required
        minLength={3}
        maxLength={50}
        hint="Letras, numeros, punto o guion. Por ejemplo: maria.lopez"
        value={username}
        error={errors.username}
        onChange={(e) => setUsername(e.target.value)}
      />
      <TextField
        label={empleado.username ? 'Nueva contrasena' : 'Contrasena'}
        type="text"
        autoComplete="off"
        required
        minLength={8}
        maxLength={72}
        hint="Minimo 8 caracteres. Se la puedes pasar por WhatsApp y que la cambie al entrar."
        value={password}
        error={errors.password}
        onChange={(e) => setPassword(e.target.value)}
      />
      {Object.keys(errors).length === 0 && <ErrorBanner error={grant.error ?? revoke.error} />}
      {grant.isSuccess && (
        <p role="status" className="text-sm text-emerald-700 dark:text-emerald-400">
          Acceso guardado.{' '}
          <a
            className="font-medium underline"
            target="_blank"
            rel="noreferrer"
            href={whatsappUrl(empleado.telefono, mensaje)}
          >
            Enviar el usuario por WhatsApp
          </a>
        </p>
      )}
      <div className="flex flex-wrap gap-2">
        <button type="submit" className={ui.btnPrimary} disabled={grant.isPending || !empleado.activo}>
          {empleado.username ? 'Cambiar usuario y contrasena' : 'Dar acceso'}
        </button>
        {empleado.accesoActivo && (
          <button type="button" className={ui.btnDanger} onClick={() => revoke.mutate()}>
            Bloquear acceso
          </button>
        )}
      </div>
      {!empleado.activo && <p className={ui.muted}>Esta de baja: reactivalo para darle acceso.</p>}
    </form>
  )
}

function LlavesPanel({ empleadoId }: { empleadoId: number }) {
  const llaves = useQuery({
    queryKey: queryKeys.llaves.byEmpleado(empleadoId),
    queryFn: () => llavesApi.byEmpleado(empleadoId),
  })

  return (
    <div className={`${ui.card} flex flex-col gap-3`}>
      <h2 className="font-semibold">Llaves en su poder</h2>
      <ErrorBanner error={llaves.error} />
      {llaves.data?.length === 0 && <p className={ui.muted}>No tiene ninguna llave.</p>}
      <ul className="divide-y divide-slate-100 text-sm dark:divide-slate-800">
        {llaves.data?.map((l) => (
          <li key={l.id} className="flex flex-wrap justify-between gap-2 py-2">
            <Link to={`/clientes/${l.clienteId}`} className="font-medium hover:underline">
              {l.clienteNombre}
            </Link>
            <span className="tabular-nums">{l.etiqueta}</span>
            <span className="text-slate-500">desde {formatDate(l.entregadaEl)}</span>
          </li>
        ))}
      </ul>
    </div>
  )
}
