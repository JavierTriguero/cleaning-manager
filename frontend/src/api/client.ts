import type { ApiErrorBody } from './types'

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api'
const TOKEN_STORAGE_KEY = 'cleaning-manager.token'

/** Error con la forma que devuelve el backend, para poder pintar mensajes por campo. */
export class ApiError extends Error {
  readonly status: number
  readonly fieldErrors: Record<string, string>

  constructor(status: number, message: string, fieldErrors: Record<string, string> = {}) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY)
}

export function setToken(token: string | null): void {
  if (token === null) {
    localStorage.removeItem(TOKEN_STORAGE_KEY)
  } else {
    localStorage.setItem(TOKEN_STORAGE_KEY, token)
  }
}

type UnauthorizedHandler = () => void

let onUnauthorized: UnauthorizedHandler = () => {}

/**
 * Permite que la capa de autenticacion reaccione a un 401 (token caducado o revocado)
 * sin que el cliente HTTP tenga que conocer el router ni el estado de React.
 */
export function setUnauthorizedHandler(handler: UnauthorizedHandler): void {
  onUnauthorized = handler
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
  body?: unknown
  /** Para endpoints publicos como el login, donde no queremos mandar un token viejo. */
  anonymous?: boolean
  signal?: AbortSignal
}

export async function apiFetch<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = 'GET', body, anonymous = false, signal } = options

  // Un FormData (subida de ficheros) se envia tal cual: el navegador pone el Content-Type
  // multipart con su "boundary". Cualquier otro cuerpo se manda como JSON.
  const isForm = body instanceof FormData
  const headers = authHeaders(anonymous)
  if (body !== undefined && !isForm) {
    headers.set('Content-Type', 'application/json')
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : isForm ? body : JSON.stringify(body),
    signal,
  })

  if (!response.ok) {
    throw await toApiError(response)
  }

  // 204 No Content y cuerpos vacios: no hay nada que parsear.
  if (response.status === 204 || response.headers.get('Content-Length') === '0') {
    return undefined as T
  }

  return (await response.json()) as T
}

/**
 * Descarga un binario protegido (una foto). Un <img src> no puede mandar el token, asi que
 * se pide con fetch y se muestra a partir del Blob.
 */
export async function apiFetchBlob(path: string, signal?: AbortSignal): Promise<Blob> {
  const response = await fetch(`${BASE_URL}${path}`, { headers: authHeaders(false), signal })
  if (!response.ok) {
    throw await toApiError(response)
  }
  return response.blob()
}

function authHeaders(anonymous: boolean): Headers {
  const headers = new Headers()
  if (!anonymous) {
    const token = getToken()
    if (token !== null) {
      headers.set('Authorization', `Bearer ${token}`)
    }
  }
  return headers
}

async function toApiError(response: Response): Promise<ApiError> {
  if (response.status === 401) {
    onUnauthorized()
  }

  let message = `Error ${response.status}`
  let fieldErrors: Record<string, string> = {}

  try {
    const body = (await response.json()) as Partial<ApiErrorBody>
    if (typeof body.message === 'string' && body.message.length > 0) {
      message = body.message
    }
    if (body.fieldErrors) {
      fieldErrors = body.fieldErrors
    }
  } catch {
    // El backend no siempre devuelve JSON (un 502 del proxy, por ejemplo).
  }

  return new ApiError(response.status, message, fieldErrors)
}
