/// <reference types="vite/client" />

interface ImportMetaEnv {
  /**
   * Base de las llamadas a la API. En desarrollo se deja sin definir para usar '/api'
   * y aprovechar el proxy de Vite; en produccion apunta al dominio del backend.
   */
  readonly VITE_API_BASE_URL?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
