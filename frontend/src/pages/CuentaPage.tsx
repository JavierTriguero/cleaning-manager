import { useMutation } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'

import { changePassword } from '@/api/auth'
import { useAuth } from '@/auth/useAuth'
import { ErrorBanner } from '@/components/Feedback'
import { PageHeader } from '@/components/PageHeader'
import { TextField } from '@/components/TextField'
import { fieldErrorsOf } from '@/lib/errors'
import { ui } from '@/lib/ui'

export function CuentaPage() {
  const { user } = useAuth()
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [repeat, setRepeat] = useState('')

  const mutation = useMutation({
    mutationFn: changePassword,
    onSuccess: () => {
      setCurrentPassword('')
      setNewPassword('')
      setRepeat('')
    },
  })

  const mismatch = repeat.length > 0 && repeat !== newPassword

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (mismatch) return
    mutation.mutate({ currentPassword, newPassword })
  }

  const fieldErrors = fieldErrorsOf(mutation.error)

  return (
    <section className="flex max-w-md flex-col gap-6">
      <PageHeader title="Mi cuenta" description={`Usuario: ${user?.username ?? ''}`} />

      <form onSubmit={handleSubmit} className={`${ui.card} flex flex-col gap-4`}>
        <h2 className="font-semibold">Cambiar contrasena</h2>
        <TextField
          label="Contrasena actual"
          type="password"
          autoComplete="current-password"
          required
          value={currentPassword}
          error={fieldErrors.currentPassword}
          onChange={(event) => setCurrentPassword(event.target.value)}
        />
        <TextField
          label="Nueva contrasena"
          type="password"
          autoComplete="new-password"
          required
          minLength={8}
          hint="Minimo 8 caracteres"
          value={newPassword}
          error={fieldErrors.newPassword}
          onChange={(event) => setNewPassword(event.target.value)}
        />
        <TextField
          label="Repite la nueva contrasena"
          type="password"
          autoComplete="new-password"
          required
          value={repeat}
          error={mismatch ? 'No coincide' : undefined}
          onChange={(event) => setRepeat(event.target.value)}
        />
        {Object.keys(fieldErrors).length === 0 && <ErrorBanner error={mutation.error} />}
        {mutation.isSuccess && (
          <p role="status" className="text-sm text-emerald-700 dark:text-emerald-400">
            Contrasena cambiada.
          </p>
        )}
        <button type="submit" className={ui.btnPrimary} disabled={mutation.isPending || mismatch}>
          Guardar
        </button>
      </form>
    </section>
  )
}
