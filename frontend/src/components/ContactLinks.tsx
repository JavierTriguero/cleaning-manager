import { telUrl, whatsappUrl } from '@/lib/format'

interface ContactLinksProps {
  phone: string | undefined | null
  /** Texto que aparece ya escrito al abrir el chat. */
  message?: string
}

/**
 * Telefono con acceso directo a WhatsApp y a llamada: es como se comunica la oficina con
 * el personal y con los clientes.
 */
export function ContactLinks({ phone, message }: ContactLinksProps) {
  if (!phone) {
    return <span className="text-slate-400">—</span>
  }
  return (
    <span className="inline-flex flex-wrap items-center gap-x-3 gap-y-1">
      <span className="tabular-nums">{phone}</span>
      <a
        href={whatsappUrl(phone, message)}
        target="_blank"
        rel="noreferrer"
        className="text-sm font-medium text-emerald-700 hover:underline dark:text-emerald-400"
      >
        WhatsApp
      </a>
      <a href={telUrl(phone)} className="text-sm font-medium text-brand hover:underline">
        Llamar
      </a>
    </span>
  )
}
