import type { EstadoContrato, EstadoPresupuesto, ParteFilters } from './types'

/**
 * Claves de React Query en un unico sitio. Cada recurso cuelga de su raiz (`clientes.all`),
 * asi que invalidar la raiz refresca listas y detalles de una vez.
 */
export const queryKeys = {
  currentUser: ['currentUser'] as const,
  clientes: {
    all: ['clientes'] as const,
    search: (q: string, soloActivos: boolean) => ['clientes', 'search', q, soloActivos] as const,
    detail: (id: number) => ['clientes', 'detail', id] as const,
  },
  llaves: {
    all: ['llaves'] as const,
    byCliente: (id: number) => ['llaves', 'cliente', id] as const,
    byEmpleado: (id: number) => ['llaves', 'empleado', id] as const,
  },
  empleados: {
    all: ['empleados'] as const,
    list: ['empleados', 'list'] as const,
    detail: (id: number) => ['empleados', 'detail', id] as const,
  },
  presupuestos: {
    all: ['presupuestos'] as const,
    search: (params: { clienteId?: number; estado?: EstadoPresupuesto }) =>
      ['presupuestos', 'search', params] as const,
    detail: (id: number) => ['presupuestos', 'detail', id] as const,
  },
  contratos: {
    all: ['contratos'] as const,
    search: (params: { clienteId?: number; estado?: EstadoContrato }) =>
      ['contratos', 'search', params] as const,
    detail: (id: number) => ['contratos', 'detail', id] as const,
  },
  partes: {
    all: ['partes'] as const,
    search: (filters: ParteFilters) => ['partes', 'search', filters] as const,
  },
  jornada: {
    all: ['jornada'] as const,
    partes: (fecha: string) => ['jornada', 'partes', fecha] as const,
    llaves: ['jornada', 'llaves'] as const,
  },
} as const
