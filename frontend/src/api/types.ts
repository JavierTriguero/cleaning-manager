/**
 * Espejo en TypeScript de los DTO del backend.
 *
 * Si tocas un record de los paquetes `dto` del backend, actualiza tambien este fichero.
 * Las fechas viajan como texto ISO: 'YYYY-MM-DD' para dias y 'HH:mm[:ss]' para horas.
 */

/** Cuerpo de error unico que devuelve `GlobalExceptionHandler`. */
export interface ApiErrorBody {
  timestamp: string
  status: number
  error: string
  message: string
  path: string
  /** Presente solo en errores de validacion (400). */
  fieldErrors?: Record<string, string>
}

export type Role = 'ADMIN' | 'OPERARIO'

export interface User {
  id: number
  username: string
  displayName: string
  roles: Role[]
}

export interface AuthResponse {
  token: string
  tokenType: string
  /** Segundos de validez del token. */
  expiresIn: number
  user: User
}

export interface LoginRequest {
  username: string
  password: string
}

export interface ChangePasswordRequest {
  currentPassword: string
  newPassword: string
}

// --- Personal -------------------------------------------------------------------------------

export interface EmpleadoRef {
  id: number
  nombre: string
  telefono: string
}

export interface Empleado {
  id: number
  nombre: string
  apellidos: string
  nombreCompleto: string
  dni?: string
  telefono: string
  fechaAlta: string
  activo: boolean
  notas?: string
  /** Usuario de su cuenta; ausente si no tiene acceso a la aplicacion. */
  username?: string
  accesoActivo: boolean
}

export interface EmpleadoInput {
  nombre: string
  apellidos: string
  dni: string | null
  telefono: string
  fechaAlta: string
  activo: boolean
  notas: string | null
}

export interface AccesoInput {
  username: string
  password: string
}

// --- Clientes -------------------------------------------------------------------------------

export const TIPOS_CLIENTE = ['COMUNIDAD', 'GARAJE', 'OFICINA', 'LOCAL', 'PARTICULAR', 'OTRO'] as const
export type TipoCliente = (typeof TIPOS_CLIENTE)[number]

export type DestinatarioFactura = 'ADMINISTRADOR' | 'CONTACTO' | 'SIN_DATOS'

export interface ClienteRef {
  id: number
  nombre: string
  cif: string
  tipo: TipoCliente
  direccion: string
  poblacion: string
  activo: boolean
}

export interface ClienteInput {
  nombre: string
  cif: string
  tipo: TipoCliente
  direccion: string
  codigoPostal: string | null
  poblacion: string
  administradorNombre: string | null
  administradorTelefono: string | null
  administradorEmail: string | null
  contactoNombre: string | null
  contactoCargo: string | null
  contactoTelefono: string | null
  contactoEmail: string | null
  instruccionesAcceso: string | null
  tieneAlarma: boolean
  activo: boolean
  notas: string | null
}

/** En la respuesta los campos vacios no vienen (el backend omite los null). */
export type Cliente = { id: number; destinatarioFactura: DestinatarioFactura } & {
  [K in keyof ClienteInput]: null extends ClienteInput[K]
    ? Exclude<ClienteInput[K], null> | undefined
    : ClienteInput[K]
}

export interface Llave {
  id: number
  clienteId: number
  clienteNombre: string
  etiqueta: string
  descripcion?: string
  /** Quien la tiene; ausente si esta en la oficina. */
  empleado?: EmpleadoRef
  entregadaEl?: string
}

export interface LlaveInput {
  etiqueta: string
  descripcion: string | null
}

// --- Trabajos recurrentes, presupuestos y contratos -----------------------------------------

export const DIAS_SEMANA = [
  'MONDAY',
  'TUESDAY',
  'WEDNESDAY',
  'THURSDAY',
  'FRIDAY',
  'SATURDAY',
  'SUNDAY',
] as const
export type DiaSemana = (typeof DIAS_SEMANA)[number]

export interface LineaTrabajo {
  id: number
  descripcion: string
  dias: DiaSemana[]
  horaInicio?: string
  duracionMinutos: number
  empleado?: EmpleadoRef
}

export interface LineaTrabajoInput {
  /** Id de una linea existente al editar un contrato; null para una nueva. */
  id: number | null
  descripcion: string
  dias: DiaSemana[]
  horaInicio: string | null
  duracionMinutos: number
  /** Operario habitual; solo cuenta en contratos. */
  empleadoId: number | null
}

export type EstadoPresupuesto = 'BORRADOR' | 'ENVIADO' | 'ACEPTADO' | 'RECHAZADO'

export interface Presupuesto {
  id: number
  numero: string
  cliente: ClienteRef
  fecha: string
  estado: EstadoPresupuesto
  editable: boolean
  importeMensual: number
  notas?: string
  contratoId?: number
  /** Solo en el detalle. */
  lineas?: LineaTrabajo[]
}

export interface PresupuestoInput {
  clienteId: number
  fecha: string
  importeMensual: string
  notas: string | null
  lineas: LineaTrabajoInput[]
}

export interface AceptarPresupuestoInput {
  fechaFirma: string | null
  fechaInicio: string
}

export type EstadoContrato = 'ACTIVO' | 'FINALIZADO'

export interface Contrato {
  id: number
  numero: string
  cliente: ClienteRef
  presupuestoId?: number
  presupuestoNumero?: string
  fechaFirma?: string
  fechaInicio: string
  fechaFin?: string
  estado: EstadoContrato
  importeMensual: number
  notas?: string
  /** Solo en el detalle. */
  lineas?: LineaTrabajo[]
}

export interface ContratoInput {
  clienteId: number
  fechaFirma: string | null
  fechaInicio: string
  fechaFin: string | null
  importeMensual: string
  notas: string | null
  lineas: LineaTrabajoInput[]
}

// --- Partes de trabajo ----------------------------------------------------------------------

export const ESTADOS_PARTE = ['PENDIENTE', 'EN_CURSO', 'REALIZADO', 'INCIDENCIA', 'CANCELADO'] as const
export type EstadoParte = (typeof ESTADOS_PARTE)[number]

export interface Parte {
  id: number
  fecha: string
  cliente: ClienteRef
  empleado?: EmpleadoRef
  /** True si sale de un contrato; false si es un trabajo puntual. */
  recurrente: boolean
  descripcion: string
  horaPrevista?: string
  duracionMinutos?: number
  estado: EstadoParte
  horaInicioReal?: string
  horaFinReal?: string
  trabajosRealizados?: string
  incidencia?: string
  /** Ids de las fotos adjuntas. */
  fotos: number[]
}

export interface ParteInput {
  fecha: string
  clienteId: number
  empleadoId: number | null
  descripcion: string
  horaPrevista: string | null
  duracionMinutos: number | null
  estado: EstadoParte | null
  horaInicioReal: string | null
  horaFinReal: string | null
  trabajosRealizados: string | null
  incidencia: string | null
}

export interface ParteFilters {
  desde: string
  hasta: string
  clienteId?: number
  empleadoId?: number
  estado?: EstadoParte
}

// --- Jornada del operario -------------------------------------------------------------------

/** Un parte visto por el operario: con el acceso al sitio y sin datos de oficina. */
export interface MiParte {
  id: number
  fecha: string
  descripcion: string
  horaPrevista?: string
  duracionMinutos?: number
  estado: EstadoParte
  horaInicioReal?: string
  horaFinReal?: string
  trabajosRealizados?: string
  incidencia?: string
  fotos: number[]
  sitio: {
    clienteId: number
    nombre: string
    direccion: string
    codigoPostal?: string
    poblacion: string
    instruccionesAcceso?: string
    tieneAlarma: boolean
  }
}

export interface FinalizarInput {
  trabajosRealizados: string | null
  /** Solo si olvido pulsar "Empezar". */
  horaInicio: string | null
}
