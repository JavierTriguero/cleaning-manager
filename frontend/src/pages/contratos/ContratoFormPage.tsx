import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'

import { queryKeys } from '@/api/queryKeys'
import { contratosApi } from '@/api/resources'
import type { Contrato, ContratoInput } from '@/api/types'
import { EstadoContratoBadge } from '@/components/Badge'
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

export function ContratoFormPage() {
  const { id } = useParams()
  const contratoId = id ? Number(id) : null
  const contrato = useQuery({
    queryKey: queryKeys.contratos.detail(contratoId ?? 0),
    queryFn: () => contratosApi.get(contratoId ?? 0),
    enabled: contratoId !== null,
  })

  if (contratoId !== null && contrato.isPending) return <Loading />
  if (contrato.isError) return <ErrorBanner error={contrato.error} />

  const key = contrato.data ? `${contrato.data.id}-${contrato.data.estado}` : 'nuevo'
  return <ContratoForm key={key} contrato={contrato.data} />
}

function ContratoForm({ contrato }: { contrato?: Contrato }) {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [searchParams] = useSearchParams()
  const editable = contrato?.estado !== 'FINALIZADO'

  const [clienteId, setClienteId] = useState<number | null>(
    contrato?.cliente.id ?? (searchParams.get('clienteId') ? Number(searchParams.get('clienteId')) : null),
  )
  const [fechaFirma, setFechaFirma] = useState(contrato?.fechaFirma ?? '')
  const [fechaInicio, setFechaInicio] = useState(contrato?.fechaInicio ?? today())
  const [fechaFin, setFechaFin] = useState(contrato?.fechaFin ?? '')
  const [importe, setImporte] = useState(contrato ? String(contrato.importeMensual) : '')
  const [notas, setNotas] = useState(contrato?.notas ?? '')
  const [lineas, setLineas] = useState<LineaDraft[]>(contrato ? toDrafts(contrato.lineas, true) : [emptyLinea()])
  const [finalizando, setFinalizando] = useState(false)

  const save = useMutation({
    mutationFn: (input: ContratoInput) =>
      contrato ? contratosApi.update(contrato.id, input) : contratosApi.create(input),
    onSuccess: async (saved) => {
      // Guardar un contrato rehace sus partes pendientes: hay que refrescar tambien la planificacion.
      await queryClient.invalidateQueries({ queryKey: queryKeys.contratos.all })
      await queryClient.invalidateQueries({ queryKey: queryKeys.partes.all })
      if (contrato) {
        setLineas(toDrafts(saved.lineas, true))
      } else {
        navigate(`/contratos/${saved.id}`, { replace: true })
      }
    },
  })
  const errors = fieldErrorsOf(save.error)

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (clienteId === null) return
    save.mutate({
      clienteId,
      fechaFirma: emptyToNull(fechaFirma),
      fechaInicio,
      fechaFin: emptyToNull(fechaFin),
      importeMensual: importe,
      notas: emptyToNull(notas),
      lineas: toInputs(lineas),
    })
  }

  return (
    <>
      <form onSubmit={handleSubmit} className="flex flex-col gap-6">
        <PageHeader
          title={contrato ? `Contrato ${contrato.numero}` : 'Nuevo contrato'}
          description={
            contrato && (
              <span className="flex flex-wrap items-center gap-2">
                <EstadoContratoBadge estado={contrato.estado} />
                <Link to={`/clientes/${contrato.cliente.id}`} className={ui.btnLink}>
                  {contrato.cliente.nombre}
                </Link>
                {contrato.presupuestoId && (
                  <Link to={`/presupuestos/${contrato.presupuestoId}`} className={ui.btnLink}>
                    Presupuesto {contrato.presupuestoNumero}
                  </Link>
                )}
              </span>
            )
          }
          actions={
            <>
              <Link to="/contratos" className={ui.btnSecondary}>
                Volver
              </Link>
              {contrato && editable && (
                <button type="button" className={ui.btnDanger} onClick={() => setFinalizando(true)}>
                  Finalizar
                </button>
              )}
              {editable && (
                <button type="submit" className={ui.btnPrimary} disabled={save.isPending}>
                  {save.isPending ? 'Guardando...' : 'Guardar'}
                </button>
              )}
            </>
          }
        />

        {Object.keys(errors).length === 0 && <ErrorBanner error={save.error} />}
        {save.isSuccess && contrato && (
          <p role="status" className="text-sm text-emerald-700 dark:text-emerald-400">
            Contrato guardado y partes pendientes actualizados.
          </p>
        )}
        {contrato && editable && (
          <p className="rounded-md bg-sky-50 px-4 py-3 text-sm text-sky-900 dark:bg-sky-950 dark:text-sky-200">
            Al guardar, los partes <strong>pendientes</strong> desde hoy se rehacen con estos dias, horas y operarios.
            Los que ya estan en curso o hechos no se tocan.
          </p>
        )}

        <fieldset disabled={!editable} className={`${ui.card} grid gap-4 sm:grid-cols-2 lg:grid-cols-4`}>
          <legend className="sr-only">Datos del contrato</legend>
          <div className="sm:col-span-2 lg:col-span-4">
            <ClienteSelect label="Cliente" value={clienteId} onChange={setClienteId} error={errors.clienteId} required />
          </div>
          <TextField
            label="Fecha de firma"
            type="date"
            value={fechaFirma}
            error={errors.fechaFirma}
            onChange={(e) => setFechaFirma(e.target.value)}
          />
          <TextField
            label="Inicio del servicio"
            type="date"
            required
            value={fechaInicio}
            error={errors.fechaInicio}
            onChange={(e) => setFechaInicio(e.target.value)}
          />
          <TextField
            label="Fin (si se conoce)"
            type="date"
            value={fechaFin}
            error={errors.fechaFin}
            onChange={(e) => setFechaFin(e.target.value)}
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
          <div className="sm:col-span-2 lg:col-span-4">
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
          <h2 className="font-semibold">Trabajos recurrentes</h2>
          <LineasEditor lineas={lineas} onChange={setLineas} withEmpleado fieldErrors={errors} disabled={!editable} />
        </div>
      </form>

      {finalizando && contrato && <FinalizarModal contrato={contrato} onClose={() => setFinalizando(false)} />}
    </>
  )
}

function FinalizarModal({ contrato, onClose }: { contrato: Contrato; onClose: () => void }) {
  const queryClient = useQueryClient()
  const [fechaFin, setFechaFin] = useState(today())
  const finalizar = useMutation({
    mutationFn: () => contratosApi.finalizar(contrato.id, fechaFin),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.contratos.all })
      await queryClient.invalidateQueries({ queryKey: queryKeys.partes.all })
      onClose()
    },
  })

  return (
    <Modal title={`Finalizar ${contrato.numero}`} onClose={onClose}>
      <div className="flex flex-col gap-4">
        <p className={ui.muted}>
          Se borraran los partes pendientes posteriores a esta fecha y el contrato ya no se podra modificar.
        </p>
        <TextField
          label="Ultimo dia de servicio"
          type="date"
          required
          value={fechaFin}
          onChange={(e) => setFechaFin(e.target.value)}
        />
        <ErrorBanner error={finalizar.error} />
        <div className="flex justify-end gap-2">
          <button type="button" className={ui.btnSecondary} onClick={onClose}>
            Cancelar
          </button>
          <button
            type="button"
            className={ui.btnDanger}
            disabled={finalizar.isPending || !fechaFin}
            onClick={() => finalizar.mutate()}
          >
            Finalizar contrato
          </button>
        </div>
      </div>
    </Modal>
  )
}
