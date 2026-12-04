import { useId, type InputHTMLAttributes } from 'react'

import { ui } from '@/lib/ui'

interface TextFieldProps extends Omit<InputHTMLAttributes<HTMLInputElement>, 'id'> {
  label: string
  /** Mensaje del backend para este campo, tomado de `ApiError.fieldErrors`. */
  error?: string
  hint?: string
}

export function TextField({ label, error, hint, className, ...inputProps }: TextFieldProps) {
  const id = useId()
  const errorId = `${id}-error`
  const hintId = `${id}-hint`

  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className={ui.label}>
        {label}
      </label>
      <input
        {...inputProps}
        id={id}
        aria-invalid={error !== undefined}
        aria-describedby={error !== undefined ? errorId : hint ? hintId : undefined}
        className={`${ui.input} ${error === undefined ? '' : 'border-red-500 focus:ring-red-400'} ${className ?? ''}`}
      />
      {hint && error === undefined && (
        <p id={hintId} className="text-xs text-slate-500 dark:text-slate-400">
          {hint}
        </p>
      )}
      {error !== undefined && (
        <p id={errorId} className="text-sm text-red-600 dark:text-red-400">
          {error}
        </p>
      )}
    </div>
  )
}
