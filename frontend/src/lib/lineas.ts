import type { LineaTrabajo, LineaTrabajoInput } from '@/api/types'

/** Linea en edicion: lleva una clave local estable para que React no mezcle filas al borrar. */
export interface LineaDraft extends LineaTrabajoInput {
  key: string
}

let nextKey = 0
function newKey(): string {
  nextKey += 1
  return `linea-${nextKey}`
}

export function emptyLinea(): LineaDraft {
  return {
    key: newKey(),
    id: null,
    descripcion: '',
    dias: [],
    horaInicio: null,
    duracionMinutos: 60,
    empleadoId: null,
  }
}

/**
 * Convierte las lineas del backend en borradores editables.
 * @param keepIds true en contratos: el backend empareja las lineas por id al guardar
 */
export function toDrafts(lineas: LineaTrabajo[] | undefined, keepIds: boolean): LineaDraft[] {
  return (lineas ?? []).map((l) => ({
    key: newKey(),
    id: keepIds ? l.id : null,
    descripcion: l.descripcion,
    dias: l.dias,
    horaInicio: l.horaInicio?.slice(0, 5) ?? null,
    duracionMinutos: l.duracionMinutos,
    empleadoId: l.empleado?.id ?? null,
  }))
}

export function toInputs(drafts: LineaDraft[]): LineaTrabajoInput[] {
  return drafts.map(({ key: _key, ...linea }) => ({ ...linea, descripcion: linea.descripcion.trim() }))
}
