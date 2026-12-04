import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { presupuestosApi } from '@/api/resources'
import type { Presupuesto, PresupuestoInput } from '@/api/types'
import { EstadoPresupuestoBadge } from '@/components/Badge'
import { ErrorBanner, Loading } from '@/components/Feedback'
import { TextAreaField } from '@/components/Fields'
import { LineasEditor } from '@/components/LineasEditor'
import { Modal } from '@/components/Modal'
import { PageHeader } from '@/components/PageHeader'
import { ClienteSelect } from '@/components/Selects'
import { TextField } from '@/components/TextField'
import { today } from '@/lib/dates'
import { fieldErrorsOf } from '@/lib/errors'
import { emptyToNull } from '@/lib/format'
import { emptyLinea, toDrafts, toInputs, type LineaDraft } from '@/lib/lineas'
import { ui } from '@/lib/ui'

export function PresupuestoFormPage() {
  const { id } = useParams()
  const presupuestoId = id ? Number(id) : null
  const presupuesto = useQuery({
    queryKey: queryKeys.presupuestos.detail(presupuestoId ?? 0),
    queryFn: () => presupuestosApi.get(presupuestoId ?? 0),
    enabled: presupuestoId !== null,
  })

  if (presupuestoId !== null && presupuesto.isPending) return <Loading />
  if (presupuesto.isError) return <ErrorBanner error={presupuesto.error} />

  // La key incluye el estado: tras enviar o aceptar, el formulario se rehace con los datos nuevos.
  const key = presupuesto.data ? `${presupuesto.data.id}-${presupuesto.data.estado}` : 'nuevo'
  return <PresupuestoForm key={key} presupuesto={presupuesto.data} />
}

function PresupuestoForm({ presupuesto }: { presupuesto?: Presupuesto }) {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [searchParams] = useSearchParams()
  const editable = presupuesto?.editable ?? true

  const [clienteId, setClienteId] = useState<number | null>(
    presupuesto?.cliente.id ?? (searchParams.get('clienteId') ? Number(searchParams.get('clienteId')) : null),
  )
  const [fecha, setFecha] = useState(presupuesto?.fecha ?? today())
  const [importe, setImporte] = useState(presupuesto ? String(presupuesto.importeMensual) : '')
  const [notas, setNotas] = useState(presupuesto?.notas ?? '')
  const [lineas, setLineas] = useState<LineaDraft[]>(
    presupuesto ? toDrafts(presupuesto.lineas, false) : [emptyLinea()],
  )
  const [aceptando, setAceptando] = useState(false)

  const refresh = () => queryClient.invalidateQueries({ queryKey: queryKeys.presupuestos.all })

  const save = useMutation({
    mutationFn: (input: PresupuestoInput) =>
      presupuesto ? presupuestosApi.update(presupuesto.id, input) : presupuestosApi.create(input),
    onSuccess: async (saved) => {
      await refresh()
      if (!presupuesto) navigate(`/presupuestos/${saved.id}`, { replace: true })
    },
  })
  const enviar = useMutation({
    mutationFn: () => presupuestosApi.enviar(presupuesto?.id ?? 0),
    onSuccess: refresh,
  })
  const rechazar = useMutation({
    mutationFn: () => presupuestosApi.rechazar(presupuesto?.id ?? 0),
    onSuccess: refresh,
  })

  const errors = fieldErrorsOf(save.error)
  const actionError = enviar.error ?? rechazar.error

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (clienteId === null) return
    save.mutate({ clienteId, fecha, importeMensual: importe, notas: emptyToNull(notas), lineas: toInputs(lineas) })
  }

  return (
    <>
      <form onSubmit={handleSubmit} className="flex flex-col gap-6">
        <PageHeader
          title={presupuesto ? `Presupuesto ${presupuesto.numero}` : 'Nuevo presupuesto'}
          description={
            presupuesto && (
              <span className="flex items-center gap-2">
                <EstadoPresupuestoBadge estado={presupuesto.estado} />
                {presupuesto.contratoId && (
                  <Link to={`/contratos/${presupuesto.contratoId}`} className={ui.btnLink}>
                    Ver el contrato
                  </Link>
                )}
              </span>
            )
          }
          actions={
            <>
              <Link to="/presupuestos" className={ui.btnSecondary}>
                Volver
              </Link>
              {editable && (
                <button type="submit" className={ui.btnPrimary} disabled={save.isPending}>
                  {save.isPending ? 'Guardando...' : 'Guardar'}
                </button>
              )}
            </>
          }
        />

        {Object.keys(errors).length === 0 && <ErrorBanner error={save.error} />}
        <ErrorBanner error={actionError} />
        {save.isSuccess && presupuesto && (
          <p role="status" className="text-sm text-emerald-700 dark:text-emerald-400">
            Cambios guardados.
          </p>
        )}

        <fieldset disabled={!editable} className={`${ui.card} grid gap-4 sm:grid-cols-3`}>
          <legend className="sr-only">Datos del presupuesto</legend>
          <div className="sm:col-span-3">
            <ClienteSelect label="Cliente" value={clienteId} onChange={setClienteId} error={errors.clienteId} required />
          </div>
          <TextField
            label="Fecha"
            type="date"
            required
            value={fecha}
            error={errors.fecha}
            onChange={(e) => setFecha(e.target.value)}
          />
          <TextField
            label="Importe mensual (€)"
            type="number"
            min="0"
            step="0.01"
            required
            inputMode="decimal"
            value={importe}
            error={errors.importeMensual}
            onChange={(e) => setImporte(e.target.value)}
          />
          <div className="sm:col-span-3">
            <TextAreaField
              label="Condiciones y notas"
              maxLength={2000}
              value={notas}
              error={errors.notas}
              onChange={(e) => setNotas(e.target.value)}
            />
          </div>
        </fieldset>

        <div className={`${ui.card} flex flex-col gap-4`}>
          <h2 className="font-semibold">Trabajos y frecuencias</h2>
          <LineasEditor
            lineas={lineas}
            onChange={setLineas}
            withEmpleado={false}
            fieldErrors={errors}
            disabled={!editable}
          />
        </div>

        {presupuesto && editable && (
          <div className={`${ui.card} flex flex-wrap items-center gap-3`}>
            <p className={`${ui.muted} mr-auto`}>Guarda los cambios antes de cambiar el estado.</p>
            {presupuesto.estado === 'BORRADOR' && (
              <button type="button" className={ui.btnSecondary} onClick={() => enviar.mutate()}>
                Marcar como enviado
              </button>
            )}
            <button
              type="button"
              className={ui.btnDanger}
              onClick={() => {
                if (window.confirm('Marcar el presupuesto como rechazado? Ya no se podra modificar.')) rechazar.mutate()
              }}
            >
              Rechazado
            </button>
            <button type="button" className={ui.btnPrimary} onClick={() => setAceptando(true)}>
              Aceptado: crear contrato
            </button>
          </div>
        )}

      </form>
      {/* Fuera del <form>: si no, pulsar Intro dentro del modal enviaria el presupuesto. */}
      {aceptando && presupuesto && <AceptarModal presupuesto={presupuesto} onClose={() => setAceptando(false)} />}
    </>
  )
}

function AceptarModal({ presupuesto, onClose }: { presupuesto: Presupuesto; onClose: () => void }) {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [fechaFirma, setFechaFirma] = useState(today())
  const [fechaInicio, setFechaInicio] = useState(today())

  const aceptar = useMutation({
    mutationFn: () => presupuestosApi.aceptar(presupuesto.id, { fechaFirma: fechaFirma || null, fechaInicio }),
    onSuccess: async (result) => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.presupuestos.all })
      await queryClient.invalidateQueries({ queryKey: queryKeys.contratos.all })
      navigate(result.contratoId ? `/contratos/${result.contratoId}` : `/presupuestos/${presupuesto.id}`)
    },
  })

  return (
    <Modal title="Crear el contrato" onClose={onClose}>
      <div className="flex flex-col gap-4">
        <p className={ui.muted}>
          Se creara un contrato con los mismos trabajos, frecuencias e importe. Despues podras asignar el operario
          de cada trabajo.
        </p>
        <TextField label="Fecha de firma" type="date" value={fechaFirma} onChange={(e) => setFechaFirma(e.target.value)} />
        <TextField
          label="Primer dia de servicio"
          type="date"
          required
          value={fechaInicio}
          onChange={(e) => setFechaInicio(e.target.value)}
        />
        <ErrorBanner error={aceptar.error} />
        <div className="flex justify-end gap-2">
          <button type="button" className={ui.btnSecondary} onClick={onClose}>
            Cancelar
          </button>
          <button
            type="button"
            className={ui.btnPrimary}
            disabled={aceptar.isPending || !fechaInicio}
            onClick={() => aceptar.mutate()}
          >
            Crear contrato
          </button>
        </div>
      </div>
    </Modal>
  )
}
