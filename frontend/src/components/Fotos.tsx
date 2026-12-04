import { useEffect, useState } from 'react'

import { fotosApi } from '@/api/resources'

/**
 * Muestra una foto protegida. La descarga con el token, la ensena desde un "object URL" y lo
 * libera al desmontarse (si no, cada foto vista se quedaria en memoria).
 */
function FotoAutenticada({ id, className }: { id: number; className?: string }) {
  const [url, setUrl] = useState<string | null>(null)
  const [error, setError] = useState(false)

  useEffect(() => {
    const controller = new AbortController()
    let objectUrl: string | null = null
    fotosApi
      .descargar(id, controller.signal)
      .then((blob) => {
        objectUrl = URL.createObjectURL(blob)
        setUrl(objectUrl)
      })
      .catch(() => {
        if (!controller.signal.aborted) setError(true)
      })
    return () => {
      controller.abort()
      if (objectUrl) URL.revokeObjectURL(objectUrl)
    }
  }, [id])

  if (error) {
    return <div className={`${className ?? ''} flex items-center justify-center bg-slate-100 text-xs text-slate-500`}>Error</div>
  }
  if (url === null) {
    return <div className={`${className ?? ''} animate-pulse bg-slate-200 dark:bg-slate-800`} />
  }
  return <img src={url} alt="Foto del parte" className={className} />
}

/** Miniaturas; al pulsar una se ve en grande y al pulsarla otra vez se cierra. */
export function FotosGrid({ ids }: { ids: number[] }) {
  const [abierta, setAbierta] = useState<number | null>(null)
  if (ids.length === 0) return null

  return (
    <div className="flex flex-col gap-2">
      <div className="flex flex-wrap gap-2">
        {ids.map((id) => (
          <button
            key={id}
            type="button"
            onClick={() => setAbierta(abierta === id ? null : id)}
            aria-pressed={abierta === id}
            aria-label="Ver la foto en grande"
            className={`overflow-hidden rounded-md ${abierta === id ? 'ring-2 ring-brand' : ''}`}
          >
            <FotoAutenticada id={id} className="size-16 object-cover" />
          </button>
        ))}
      </div>
      {abierta !== null && (
        <button type="button" onClick={() => setAbierta(null)} aria-label="Cerrar la foto">
          <FotoAutenticada id={abierta} className="max-h-[60vh] w-full rounded-lg object-contain" />
        </button>
      )}
    </div>
  )
}
