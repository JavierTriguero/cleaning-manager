import { apiFetch } from './client'
import type { AuthResponse, ChangePasswordRequest, LoginRequest, User } from './types'

export function login(credentials: LoginRequest): Promise<AuthResponse> {
  return apiFetch<AuthResponse>('/auth/login', {
    method: 'POST',
    body: credentials,
    anonymous: true,
  })
}

/** Valida el token guardado y devuelve el usuario al que pertenece. */
export function fetchCurrentUser(signal?: AbortSignal): Promise<User> {
  return apiFetch<User>('/auth/me', { signal })
}

export function changePassword(data: ChangePasswordRequest): Promise<void> {
  return apiFetch<void>('/auth/password', { method: 'POST', body: data })
}
