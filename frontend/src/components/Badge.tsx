import type { ReactNode } from 'react'

import type { EstadoContrato, EstadoParte, EstadoPresupuesto } from '@/api/types'
import { ESTADO_PARTE, ESTADO_PRESUPUESTO } from '@/lib/format'

type Tone = 'gray' | 'blue' | 'amber' | 'green' | 'red'

const TONES: Record<Tone, string> = {
  gray: 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300',
  blue: 'bg-sky-100 text-sky-800 dark:bg-sky-950 dark:text-sky-300',
  amber: 'bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300',
  green: 'bg-emerald-100 text-emerald-800 dark:bg-emerald-950 dark:text-emerald-300',
  red: 'bg-red-100 text-red-800 dark:bg-red-950 dark:text-red-300',
}

export function Badge({ tone, children }: { tone: Tone; children: ReactNode }) {
  return (
    <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${TONES[tone]}`}>
      {children}
    </span>
  )
}

const PARTE_TONE: Record<EstadoParte, Tone> = {
  PENDIENTE: 'gray',
  EN_CURSO: 'blue',
  REALIZADO: 'green',
  INCIDENCIA: 'red',
  CANCELADO: 'amber',
}

export function EstadoParteBadge({ estado }: { estado: EstadoParte }) {
  return <Badge tone={PARTE_TONE[estado]}>{ESTADO_PARTE[estado]}</Badge>
}

const PRESUPUESTO_TONE: Record<EstadoPresupuesto, Tone> = {
  BORRADOR: 'gray',
  ENVIADO: 'blue',
  ACEPTADO: 'green',
  RECHAZADO: 'red',
}

export function EstadoPresupuestoBadge({ estado }: { estado: EstadoPresupuesto }) {
  return <Badge tone={PRESUPUESTO_TONE[estado]}>{ESTADO_PRESUPUESTO[estado]}</Badge>
}

export function EstadoContratoBadge({ estado }: { estado: EstadoContrato }) {
  return <Badge tone={estado === 'ACTIVO' ? 'green' : 'gray'}>{estado === 'ACTIVO' ? 'Activo' : 'Finalizado'}</Badge>
}
