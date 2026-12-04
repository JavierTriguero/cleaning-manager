/**
 * Llamadas a la API agrupadas por recurso. Son funciones finas sobre `apiFetch`: toda la
 * logica de errores y token esta en el cliente, y la de cache en React Query.
 */
import { apiFetch, apiFetchBlob } from './client'
import type {
  AccesoInput,
  AceptarPresupuestoInput,
  Cliente,
  ClienteInput,
  ClienteRef,
  Contrato,
  ContratoInput,
  Empleado,
  EmpleadoInput,
  EstadoContrato,
  EstadoPresupuesto,
  FinalizarInput,
  Llave,
  LlaveInput,
  MiParte,
  Parte,
  ParteFilters,
  ParteInput,
  Presupuesto,
  PresupuestoInput,
} from './types'

/** Construye ?a=1&b=2 omitiendo los valores vacios. */
function query(params: Record<string, string | number | boolean | undefined | null>): string {
  const search = new URLSearchParams()
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && value !== '') {
      search.set(key, String(value))
    }
  }
  const text = search.toString()
  return text.length > 0 ? `?${text}` : ''
}

export const clientesApi = {
  search: (q?: string, soloActivos = false) =>
    apiFetch<ClienteRef[]>(`/clientes${query({ q, soloActivos })}`),
  get: (id: number) => apiFetch<Cliente>(`/clientes/${id}`),
  create: (input: ClienteInput) => apiFetch<Cliente>('/clientes', { method: 'POST', body: input }),
  update: (id: number, input: ClienteInput) =>
    apiFetch<Cliente>(`/clientes/${id}`, { method: 'PUT', body: input }),
}

export const llavesApi = {
  byCliente: (clienteId: number) => apiFetch<Llave[]>(`/clientes/${clienteId}/llaves`),
  byEmpleado: (empleadoId: number) => apiFetch<Llave[]>(`/empleados/${empleadoId}/llaves`),
  create: (clienteId: number, input: LlaveInput) =>
    apiFetch<Llave>(`/clientes/${clienteId}/llaves`, { method: 'POST', body: input }),
  entregar: (id: number, empleadoId: number) =>
    apiFetch<Llave>(`/llaves/${id}/entrega`, { method: 'POST', body: { empleadoId } }),
  devolver: (id: number) => apiFetch<Llave>(`/llaves/${id}/devolucion`, { method: 'POST' }),
  remove: (id: number) => apiFetch<void>(`/llaves/${id}`, { method: 'DELETE' }),
}

export const empleadosApi = {
  list: () => apiFetch<Empleado[]>('/empleados'),
  get: (id: number) => apiFetch<Empleado>(`/empleados/${id}`),
  create: (input: EmpleadoInput) => apiFetch<Empleado>('/empleados', { method: 'POST', body: input }),
  update: (id: number, input: EmpleadoInput) =>
    apiFetch<Empleado>(`/empleados/${id}`, { method: 'PUT', body: input }),
  grantAccess: (id: number, input: AccesoInput) =>
    apiFetch<Empleado>(`/empleados/${id}/acceso`, { method: 'PUT', body: input }),
  revokeAccess: (id: number) => apiFetch<Empleado>(`/empleados/${id}/acceso`, { method: 'DELETE' }),
}

export const presupuestosApi = {
  search: (params: { clienteId?: number; estado?: EstadoPresupuesto } = {}) =>
    apiFetch<Presupuesto[]>(`/presupuestos${query(params)}`),
  get: (id: number) => apiFetch<Presupuesto>(`/presupuestos/${id}`),
  create: (input: PresupuestoInput) =>
    apiFetch<Presupuesto>('/presupuestos', { method: 'POST', body: input }),
  update: (id: number, input: PresupuestoInput) =>
    apiFetch<Presupuesto>(`/presupuestos/${id}`, { method: 'PUT', body: input }),
  enviar: (id: number) => apiFetch<Presupuesto>(`/presupuestos/${id}/envio`, { method: 'POST' }),
  rechazar: (id: number) => apiFetch<Presupuesto>(`/presupuestos/${id}/rechazo`, { method: 'POST' }),
  aceptar: (id: number, input: AceptarPresupuestoInput) =>
    apiFetch<Presupuesto>(`/presupuestos/${id}/aceptacion`, { method: 'POST', body: input }),
}

export const contratosApi = {
  search: (params: { clienteId?: number; estado?: EstadoContrato } = {}) =>
    apiFetch<Contrato[]>(`/contratos${query(params)}`),
  get: (id: number) => apiFetch<Contrato>(`/contratos/${id}`),
  create: (input: ContratoInput) => apiFetch<Contrato>('/contratos', { method: 'POST', body: input }),
  update: (id: number, input: ContratoInput) =>
    apiFetch<Contrato>(`/contratos/${id}`, { method: 'PUT', body: input }),
  finalizar: (id: number, fechaFin: string) =>
    apiFetch<Contrato>(`/contratos/${id}/finalizacion`, { method: 'POST', body: { fechaFin } }),
}

export const partesApi = {
  search: (filters: ParteFilters) => apiFetch<Parte[]>(`/partes${query({ ...filters })}`),
  create: (input: ParteInput) => apiFetch<Parte>('/partes', { method: 'POST', body: input }),
  update: (id: number, input: ParteInput) =>
    apiFetch<Parte>(`/partes/${id}`, { method: 'PUT', body: input }),
  remove: (id: number) => apiFetch<void>(`/partes/${id}`, { method: 'DELETE' }),
  generar: (desde: string, hasta: string) =>
    apiFetch<{ creados: number }>('/partes/generacion', { method: 'POST', body: { desde, hasta } }),
}

export const jornadaApi = {
  partes: (fecha: string) => apiFetch<MiParte[]>(`/mi-jornada/partes${query({ fecha })}`),
  llaves: () => apiFetch<Llave[]>('/mi-jornada/llaves'),
  iniciar: (id: number) => apiFetch<MiParte>(`/mi-jornada/partes/${id}/inicio`, { method: 'POST' }),
  finalizar: (id: number, input: FinalizarInput) =>
    apiFetch<MiParte>(`/mi-jornada/partes/${id}/fin`, { method: 'POST', body: input }),
  incidencia: (id: number, descripcion: string) =>
    apiFetch<MiParte>(`/mi-jornada/partes/${id}/incidencia`, { method: 'POST', body: { descripcion } }),
}

export const fotosApi = {
  subir: (parteId: number, foto: Blob) => {
    const form = new FormData()
    form.append('foto', foto, 'foto.jpg')
    return apiFetch<{ id: number }>(`/partes/${parteId}/fotos`, { method: 'POST', body: form })
  },
  descargar: (id: number, signal?: AbortSignal) => apiFetchBlob(`/fotos/${id}`, signal),
}
