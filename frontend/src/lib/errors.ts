import { ApiError } from '@/api/client'

/** Mensaje legible para cualquier error que salga de una llamada a la API. */
export function errorMessage(error: unknown, fallback = 'Ha ocurrido un error'): string {
  if (error instanceof ApiError) return error.message
  if (error instanceof TypeError) return 'No se ha podido contactar con el servidor'
  return fallback
}

export function fieldErrorsOf(error: unknown): Record<string, string> {
  return error instanceof ApiError ? error.fieldErrors : {}
}
