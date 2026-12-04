import { useQuery } from '@tanstack/react-query'

import { queryKeys } from '@/api/queryKeys'
import { clientesApi, empleadosApi } from '@/api/resources'
import { SelectField } from './Fields'

interface IdSelectProps {
  label: string
  value: number | null
  onChange: (id: number | null) => void
  error?: string
  /** Texto de la opcion vacia; si no se indica, el campo es obligatorio. */
  emptyLabel?: string
  required?: boolean
}

function parseId(value: string): number | null {
  return value === '' ? null : Number(value)
}

/** Desplegable de clientes activos (y el seleccionado, aunque se haya dado de baja). */
export function ClienteSelect({ label, value, onChange, error, emptyLabel, required }: IdSelectProps) {
  const clientes = useQuery({
    queryKey: queryKeys.clientes.search('', false),
    queryFn: () => clientesApi.search(),
  })
  const options = (clientes.data ?? []).filter((c) => c.activo || c.id === value)

  return (
    <SelectField
      label={label}
      value={value ?? ''}
      onChange={(event) => onChange(parseId(event.target.value))}
      error={error}
      required={required}
    >
      <option value="">{clientes.isPending ? 'Cargando...' : (emptyLabel ?? 'Elige un cliente')}</option>
      {options.map((c) => (
        <option key={c.id} value={c.id}>
          {c.nombre} · {c.cif}
        </option>
      ))}
    </SelectField>
  )
}

/** Desplegable de empleados activos (y el seleccionado, aunque este de baja). */
export function EmpleadoSelect({ label, value, onChange, error, emptyLabel, required }: IdSelectProps) {
  const empleados = useQuery({ queryKey: queryKeys.empleados.list, queryFn: empleadosApi.list })
  const options = (empleados.data ?? []).filter((e) => e.activo || e.id === value)

  return (
    <SelectField
      label={label}
      value={value ?? ''}
      onChange={(event) => onChange(parseId(event.target.value))}
      error={error}
      required={required}
    >
      <option value="">{empleados.isPending ? 'Cargando...' : (emptyLabel ?? 'Sin asignar')}</option>
      {options.map((e) => (
        <option key={e.id} value={e.id}>
          {e.nombreCompleto}
          {e.activo ? '' : ' (baja)'}
        </option>
      ))}
    </SelectField>
  )
}
