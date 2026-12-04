import { parseIsoDate } from './dates'
import type { DiaSemana, EstadoParte, EstadoPresupuesto, TipoCliente } from '@/api/types'

const dateFormatter = new Intl.DateTimeFormat('es-ES', { day: 'numeric', month: 'short', year: 'numeric' })
const longDateFormatter = new Intl.DateTimeFormat('es-ES', {
  weekday: 'long',
  day: 'numeric',
  month: 'long',
})
const monthFormatter = new Intl.DateTimeFormat('es-ES', { month: 'long', year: 'numeric' })
const moneyFormatter = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' })

export function formatDate(iso: string | undefined | null): string {
  return iso ? dateFormatter.format(parseIsoDate(iso)) : '—'
}

/** "lunes, 7 de diciembre" */
export function formatLongDate(iso: string): string {
  return longDateFormatter.format(parseIsoDate(iso))
}

export function formatMonth(month: string): string {
  return monthFormatter.format(parseIsoDate(`${month}-01`))
}

export function formatMoney(value: number | string): string {
  return moneyFormatter.format(Number(value))
}

/** '08:00:00' -> '08:00' */
export function formatTime(time: string | undefined | null): string {
  return time ? time.slice(0, 5) : ''
}

export function formatDuration(minutes: number | undefined | null): string {
  if (!minutes) {
    return ''
  }
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  if (h === 0) return `${m} min`
  return m === 0 ? `${h} h` : `${h} h ${m} min`
}

export const DIA_CORTO: Record<DiaSemana, string> = {
  MONDAY: 'L',
  TUESDAY: 'M',
  WEDNESDAY: 'X',
  THURSDAY: 'J',
  FRIDAY: 'V',
  SATURDAY: 'S',
  SUNDAY: 'D',
}

export const DIA_LARGO: Record<DiaSemana, string> = {
  MONDAY: 'Lunes',
  TUESDAY: 'Martes',
  WEDNESDAY: 'Miercoles',
  THURSDAY: 'Jueves',
  FRIDAY: 'Viernes',
  SATURDAY: 'Sabado',
  SUNDAY: 'Domingo',
}

export const TIPO_CLIENTE: Record<TipoCliente, string> = {
  COMUNIDAD: 'Comunidad',
  GARAJE: 'Garaje',
  OFICINA: 'Oficina',
  LOCAL: 'Local',
  PARTICULAR: 'Particular',
  OTRO: 'Otro',
}

export const ESTADO_PARTE: Record<EstadoParte, string> = {
  PENDIENTE: 'Pendiente',
  EN_CURSO: 'En curso',
  REALIZADO: 'Realizado',
  INCIDENCIA: 'Incidencia',
  CANCELADO: 'Cancelado',
}

export const ESTADO_PRESUPUESTO: Record<EstadoPresupuesto, string> = {
  BORRADOR: 'Borrador',
  ENVIADO: 'Enviado',
  ACEPTADO: 'Aceptado',
  RECHAZADO: 'Rechazado',
}

/** Solo los digitos; anade el prefijo de Espana a los numeros de 9 cifras. */
function internationalDigits(phone: string): string {
  const digits = phone.replace(/\D/g, '')
  return digits.length === 9 ? `34${digits}` : digits
}

/** Enlace que abre un chat de WhatsApp con ese numero (en el movil o en WhatsApp Web). */
export function whatsappUrl(phone: string, text?: string): string {
  const base = `https://wa.me/${internationalDigits(phone)}`
  return text ? `${base}?text=${encodeURIComponent(text)}` : base
}

export function telUrl(phone: string): string {
  return `tel:+${internationalDigits(phone)}`
}

/** '' -> null, para enviar al backend los campos opcionales vacios como ausentes. */
export function emptyToNull(value: string): string | null {
  const trimmed = value.trim()
  return trimmed.length === 0 ? null : trimmed
}
