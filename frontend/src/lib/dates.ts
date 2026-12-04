/**
 * Fechas como texto ISO local ('YYYY-MM-DD'), que es lo que espera el backend.
 *
 * Ojo con `toISOString()`: convierte a UTC, y a las 00:30 en Espana devolveria el dia
 * anterior. Por eso aqui se construye la cadena a mano con los componentes locales.
 */

export function toIsoDate(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

/** Interpreta 'YYYY-MM-DD' como medianoche local (new Date('2026-12-01') seria UTC). */
export function parseIsoDate(iso: string): Date {
  const [y, m, d] = iso.split('-').map(Number)
  return new Date(y ?? 1970, (m ?? 1) - 1, d ?? 1)
}

export function today(): string {
  return toIsoDate(new Date())
}

export function addDays(iso: string, days: number): string {
  const date = parseIsoDate(iso)
  date.setDate(date.getDate() + days)
  return toIsoDate(date)
}

/** Lunes de la semana de `iso`. */
export function startOfWeek(iso: string): string {
  const date = parseIsoDate(iso)
  const offset = (date.getDay() + 6) % 7 // getDay(): 0 domingo .. 6 sabado
  return addDays(iso, -offset)
}

/** Primer y ultimo dia del mes 'YYYY-MM'. */
export function monthRange(month: string): { desde: string; hasta: string } {
  const [y, m] = month.split('-').map(Number)
  const first = new Date(y ?? 1970, (m ?? 1) - 1, 1)
  const last = new Date(y ?? 1970, m ?? 1, 0)
  return { desde: toIsoDate(first), hasta: toIsoDate(last) }
}

export function currentMonth(): string {
  return today().slice(0, 7)
}

/** Lista de dias entre dos fechas, ambas incluidas. */
export function daysBetween(desde: string, hasta: string): string[] {
  const days: string[] = []
  for (let day = desde; day <= hasta; day = addDays(day, 1)) {
    days.push(day)
  }
  return days
}
