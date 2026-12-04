import { PageHeader } from '@/components/PageHeader'
import { useAuth } from '@/auth/useAuth'
import { ui } from '@/lib/ui'

/**
 * Pantalla del operario. En la fase 1 solo confirma que la cuenta funciona; en la fase 2
 * mostrara sus partes del dia, con fichar entrada y salida y reportar incidencias.
 */
export function MiJornadaPage() {
  const { user } = useAuth()
  return (
    <section className="flex flex-col gap-6">
      <PageHeader title={`Hola, ${user?.displayName ?? ''}`} />
      <div className={ui.card}>
        <p>Tu cuenta ya esta lista.</p>
        <p className={`mt-2 ${ui.muted}`}>
          Muy pronto veras aqui tus trabajos del dia y podras marcarlos como hechos desde el movil. Mientras tanto,
          la oficina te los seguira enviando por WhatsApp.
        </p>
      </div>
    </section>
  )
}
