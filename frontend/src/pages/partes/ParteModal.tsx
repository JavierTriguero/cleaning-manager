import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'

import { queryKeys } from '@/api/queryKeys'
import { partesApi } from '@/api/resources'
import { ESTADOS_PARTE, type EstadoParte, type Parte, type ParteInput } from '@/api/types'
import { ErrorBanner } from '@/components/Feedback'
import { SelectField, TextAreaField } from '@/components/Fields'
import { FotosGrid } from '@/components/Fotos'
import { Modal } from '@/components/Modal'
import { ClienteSelect, EmpleadoSelect } from '@/components/Selects'
import { TextField } from '@/components/TextField'
import { fieldErrorsOf } from '@/lib/errors'
import { emptyToNull, ESTADO_PARTE, formatTime } from '@/lib/format'
import { ui } from '@/lib/ui'

interface ParteModalProps {
  /** Parte a editar; sin el, se crea uno puntual. */
  parte?: Parte
  /** Dia propuesto para un parte nuevo. */
  fecha: string
  onClose: () => void
}

/** Alta de un parte puntual o edicion de cualquier parte (planificacion y lo realizado). */
export function ParteModal({ parte, fecha, onClose }: ParteModalProps) {
  const queryClient = useQueryClient()
  const [form, setForm] = useState({
    fecha: parte?.fecha ?? fecha,
    clienteId: parte?.cliente.id ?? null,
    empleadoId: parte?.empleado?.id ?? null,
    descripcion: parte?.descripcion ?? '',
    horaPrevista: formatTime(parte?.horaPrevista),
    duracionMinutos: parte?.duracionMinutos ? String(parte.duracionMinutos) : '',
    estado: parte?.estado ?? 'PENDIENTE',
    horaInicioReal: formatTime(parte?.horaInicioReal),
    horaFinReal: formatTime(parte?.horaFinReal),
    trabajosRealizados: parte?.trabajosRealizados ?? '',
    incidencia: parte?.incidencia ?? '',
  })
  type Form = typeof form

  const done = async () => {
    await queryClient.invalidateQueries({ queryKey: queryKeys.partes.all })
    onClose()
  }
  const save = useMutation({
    mutationFn: (input: ParteInput) => (parte ? partesApi.update(parte.id, input) : partesApi.create(input)),
    onSuccess: done,
  })
  const remove = useMutation({ mutationFn: () => partesApi.remove(parte?.id ?? 0), onSuccess: done })
  const errors = fieldErrorsOf(save.error)

  function set<K extends keyof Form>(key: K, value: Form[K]) {
    setForm((prev) => ({ ...prev, [key]: value }))
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (form.clienteId === null) return
    save.mutate({
      fecha: form.fecha,
      clienteId: form.clienteId,
      empleadoId: form.empleadoId,
      descripcion: form.descripcion.trim(),
      horaPrevista: form.horaPrevista || null,
      duracionMinutos: form.duracionMinutos ? Number(form.duracionMinutos) : null,
      estado: parte ? form.estado : null,
      horaInicioReal: form.horaInicioReal || null,
      horaFinReal: form.horaFinReal || null,
      trabajosRealizados: emptyToNull(form.trabajosRealizados),
      incidencia: emptyToNull(form.incidencia),
    })
  }

  const borrable = parte && (parte.estado === 'PENDIENTE' || parte.estado === 'CANCELADO')

  return (
    <Modal title={parte ? 'Parte de trabajo' : 'Nuevo trabajo puntual'} onClose={onClose} size="lg">
      <form onSubmit={handleSubmit} className="flex flex-col gap-5">
        {parte?.recurrente && (
          <p className={ui.muted}>
            Sale de un contrato. Si no se va a hacer, marcalo como cancelado en lugar de borrarlo: asi no se vuelve
            a crear al generar la semana.
          </p>
        )}

        <div className="grid gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <ClienteSelect
              label="Cliente"
              value={form.clienteId}
              onChange={(id) => set('clienteId', id)}
              error={errors.clienteId}
              required
            />
          </div>
          <div className="sm:col-span-2">
            <TextField
              label="Trabajo"
              required
              maxLength={200}
              placeholder="Limpieza fin de obra, abrillantado, cristales..."
              value={form.descripcion}
              error={errors.descripcion}
              onChange={(e) => set('descripcion', e.target.value)}
            />
          </div>
          <TextField
            label="Fecha"
            type="date"
            required
            value={form.fecha}
            error={errors.fecha}
            onChange={(e) => set('fecha', e.target.value)}
          />
          <EmpleadoSelect label="Operario" value={form.empleadoId} onChange={(id) => set('empleadoId', id)} />
          <TextField
            label="Hora prevista"
            type="time"
            value={form.horaPrevista}
            onChange={(e) => set('horaPrevista', e.target.value)}
          />
          <TextField
            label="Duracion (min)"
            type="number"
            min={5}
            max={720}
            step={5}
            value={form.duracionMinutos}
            error={errors.duracionMinutos}
            onChange={(e) => set('duracionMinutos', e.target.value)}
          />
        </div>

        {parte && (
          <fieldset className="grid gap-4 rounded-lg border border-slate-200 p-4 sm:grid-cols-3 dark:border-slate-800">
            <legend className="px-1 text-sm font-semibold">Lo realizado</legend>
            <SelectField
              label="Estado"
              value={form.estado}
              onChange={(e) => set('estado', e.target.value as EstadoParte)}
            >
              {ESTADOS_PARTE.map((estado) => (
                <option key={estado} value={estado}>
                  {ESTADO_PARTE[estado]}
                </option>
              ))}
            </SelectField>
            <TextField
              label="Entrada"
              type="time"
              value={form.horaInicioReal}
              onChange={(e) => set('horaInicioReal', e.target.value)}
            />
            <TextField
              label="Salida"
              type="time"
              value={form.horaFinReal}
              onChange={(e) => set('horaFinReal', e.target.value)}
            />
            <div className="sm:col-span-3">
              <TextAreaField
                label="Trabajos realizados"
                hint="Aparece en la hoja de firmas: 'zaguan y escalera completa', 'terraza'..."
                maxLength={2000}
                rows={2}
                value={form.trabajosRealizados}
                onChange={(e) => set('trabajosRealizados', e.target.value)}
              />
            </div>
            <div className="sm:col-span-3">
              <TextAreaField
                label="Incidencia"
                maxLength={2000}
                rows={2}
                value={form.incidencia}
                onChange={(e) => set('incidencia', e.target.value)}
              />
            </div>
            {parte.fotos.length > 0 && (
              <div className="sm:col-span-3">
                <p className={`${ui.label} mb-1.5`}>Fotos del operario</p>
                <FotosGrid ids={parte.fotos} />
              </div>
            )}
          </fieldset>
        )}

        {Object.keys(errors).length === 0 && <ErrorBanner error={save.error ?? remove.error} />}

        <div className="flex flex-wrap justify-end gap-2">
          {borrable && (
            <button
              type="button"
              className={`${ui.btnDanger} mr-auto`}
              onClick={() => {
                if (window.confirm('Borrar este parte?')) remove.mutate()
              }}
            >
              Borrar
            </button>
          )}
          <button type="button" className={ui.btnSecondary} onClick={onClose}>
            Cancelar
          </button>
          <button type="submit" className={ui.btnPrimary} disabled={save.isPending}>
            {save.isPending ? 'Guardando...' : 'Guardar'}
          </button>
        </div>
      </form>
    </Modal>
  )
}
