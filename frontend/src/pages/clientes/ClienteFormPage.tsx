import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { clientesApi } from '@/api/resources'
import { TIPOS_CLIENTE, type Cliente, type ClienteInput, type TipoCliente } from '@/api/types'
import { ErrorBanner, Loading } from '@/components/Feedback'
import { CheckboxField, SelectField, TextAreaField } from '@/components/Fields'
import { PageHeader } from '@/components/PageHeader'
import { TextField } from '@/components/TextField'
import { fieldErrorsOf } from '@/lib/errors'
import { emptyToNull, TIPO_CLIENTE } from '@/lib/format'
import { ui } from '@/lib/ui'

/** El formulario trabaja con cadenas; los null se convierten al enviar. */
type FormState = { [K in keyof ClienteInput]: ClienteInput[K] extends boolean ? boolean : string }
type TextKey = { [K in keyof FormState]: FormState[K] extends string ? K : never }[keyof FormState]

function toForm(c?: Cliente): FormState {
  return {
    nombre: c?.nombre ?? '',
    cif: c?.cif ?? '',
    tipo: c?.tipo ?? 'COMUNIDAD',
    direccion: c?.direccion ?? '',
    codigoPostal: c?.codigoPostal ?? '',
    poblacion: c?.poblacion ?? 'Elche',
    administradorNombre: c?.administradorNombre ?? '',
    administradorTelefono: c?.administradorTelefono ?? '',
    administradorEmail: c?.administradorEmail ?? '',
    contactoNombre: c?.contactoNombre ?? '',
    contactoCargo: c?.contactoCargo ?? '',
    contactoTelefono: c?.contactoTelefono ?? '',
    contactoEmail: c?.contactoEmail ?? '',
    instruccionesAcceso: c?.instruccionesAcceso ?? '',
    tieneAlarma: c?.tieneAlarma ?? false,
    activo: c?.activo ?? true,
    notas: c?.notas ?? '',
  }
}

function toInput(f: FormState): ClienteInput {
  return {
    nombre: f.nombre.trim(),
    cif: f.cif.trim(),
    tipo: f.tipo as TipoCliente,
    direccion: f.direccion.trim(),
    codigoPostal: emptyToNull(f.codigoPostal),
    poblacion: f.poblacion.trim(),
    administradorNombre: emptyToNull(f.administradorNombre),
    administradorTelefono: emptyToNull(f.administradorTelefono),
    administradorEmail: emptyToNull(f.administradorEmail),
    contactoNombre: emptyToNull(f.contactoNombre),
    contactoCargo: emptyToNull(f.contactoCargo),
    contactoTelefono: emptyToNull(f.contactoTelefono),
    contactoEmail: emptyToNull(f.contactoEmail),
    instruccionesAcceso: emptyToNull(f.instruccionesAcceso),
    tieneAlarma: f.tieneAlarma,
    activo: f.activo,
    notas: emptyToNull(f.notas),
  }
}

export function ClienteFormPage() {
  const { id } = useParams()
  const clienteId = id ? Number(id) : null

  const cliente = useQuery({
    queryKey: queryKeys.clientes.detail(clienteId ?? 0),
    queryFn: () => clientesApi.get(clienteId ?? 0),
    enabled: clienteId !== null,
  })

  if (clienteId !== null && cliente.isPending) return <Loading />
  if (cliente.isError) return <ErrorBanner error={cliente.error} />

  // La key fuerza un formulario nuevo al cambiar de cliente, en lugar de sincronizar estado.
  return <ClienteForm key={clienteId ?? 'nuevo'} clienteId={clienteId} initial={toForm(cliente.data)} />
}

function ClienteForm({ clienteId, initial }: { clienteId: number | null; initial: FormState }) {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [form, setForm] = useState<FormState>(initial)

  const save = useMutation({
    mutationFn: (input: ClienteInput) =>
      clienteId === null ? clientesApi.create(input) : clientesApi.update(clienteId, input),
    onSuccess: async (saved) => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.clientes.all })
      navigate(`/clientes/${saved.id}`)
    },
  })

  const errors = fieldErrorsOf(save.error)

  function set<K extends keyof FormState>(key: K, value: FormState[K]) {
    setForm((prev) => ({ ...prev, [key]: value }))
  }

  /** Props comunes de un campo de texto: valor, error del backend y onChange. */
  function text(key: TextKey) {
    return {
      value: form[key],
      error: errors[key],
      onChange: (event: { target: { value: string } }) => set(key, event.target.value),
    }
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    save.mutate(toInput(form))
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-6">
      <PageHeader
        title={clienteId === null ? 'Nuevo cliente' : `Editar ${initial.nombre}`}
        actions={
          <>
            <Link to={clienteId === null ? '/clientes' : `/clientes/${clienteId}`} className={ui.btnSecondary}>
              Cancelar
            </Link>
            <button type="submit" className={ui.btnPrimary} disabled={save.isPending}>
              {save.isPending ? 'Guardando...' : 'Guardar'}
            </button>
          </>
        }
      />

      {Object.keys(errors).length === 0 && <ErrorBanner error={save.error} />}

      <fieldset className={`${ui.card} grid gap-4 sm:grid-cols-2`}>
        <legend className="sr-only">Datos del cliente</legend>
        <div className="sm:col-span-2">
          <TextField label="Nombre" required maxLength={200} placeholder="CP Calle Mayor 12" {...text('nombre')} />
        </div>
        <TextField label="CIF / NIF" required maxLength={20} {...text('cif')} />
        <SelectField
          label="Tipo"
          value={form.tipo}
          error={errors.tipo}
          onChange={(event) => set('tipo', event.target.value)}
        >
          {TIPOS_CLIENTE.map((tipo) => (
            <option key={tipo} value={tipo}>
              {TIPO_CLIENTE[tipo]}
            </option>
          ))}
        </SelectField>
        <div className="sm:col-span-2">
          <TextField label="Direccion" required maxLength={255} {...text('direccion')} />
        </div>
        <TextField label="Codigo postal" maxLength={10} inputMode="numeric" {...text('codigoPostal')} />
        <TextField label="Poblacion" required maxLength={100} {...text('poblacion')} />
      </fieldset>

      <div className="grid gap-6 lg:grid-cols-2">
        <fieldset className={`${ui.card} flex flex-col gap-4`}>
          <legend className="sr-only">Administrador de fincas</legend>
          <div>
            <h2 className="font-semibold">Administrador de fincas</h2>
            <p className={ui.muted}>Si hay administrador, las facturas se le envian a el.</p>
          </div>
          <TextField label="Nombre o despacho" maxLength={150} {...text('administradorNombre')} />
          <TextField label="Telefono" type="tel" maxLength={20} {...text('administradorTelefono')} />
          <TextField label="Email" type="email" maxLength={255} {...text('administradorEmail')} />
        </fieldset>

        <fieldset className={`${ui.card} flex flex-col gap-4`}>
          <legend className="sr-only">Persona de contacto</legend>
          <div>
            <h2 className="font-semibold">Persona de contacto</h2>
            <p className={ui.muted}>Presidente/a de la comunidad o responsable del local.</p>
          </div>
          <div className="grid gap-4 sm:grid-cols-2">
            <TextField label="Nombre" maxLength={150} {...text('contactoNombre')} />
            <TextField label="Cargo" maxLength={100} placeholder="Presidenta" {...text('contactoCargo')} />
          </div>
          <TextField label="Telefono" type="tel" maxLength={20} {...text('contactoTelefono')} />
          <TextField label="Email" type="email" maxLength={255} {...text('contactoEmail')} />
        </fieldset>
      </div>

      <fieldset className={`${ui.card} flex flex-col gap-4`}>
        <legend className="sr-only">Acceso y notas</legend>
        <h2 className="font-semibold">Acceso</h2>
        <TextAreaField
          label="Instrucciones de acceso"
          maxLength={2000}
          hint="Donde esta el cuarto de limpieza, el contador de agua, a quien avisar... No apuntes aqui los codigos de alarma."
          {...text('instruccionesAcceso')}
        />
        <CheckboxField
          label="Tiene alarma"
          checked={form.tieneAlarma}
          onChange={(checked) => set('tieneAlarma', checked)}
        />
        <TextAreaField label="Notas internas" maxLength={2000} {...text('notas')} />
        <CheckboxField
          label="Cliente activo"
          hint="Desmarcalo para darlo de baja sin perder su historial."
          checked={form.activo}
          onChange={(checked) => set('activo', checked)}
        />
      </fieldset>
    </form>
  )
}
