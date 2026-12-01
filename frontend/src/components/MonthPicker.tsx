import { ChevronLeft, ChevronRight } from 'lucide-react'

import { addMonths, currentMonth, monthLabel } from '../lib/format'
import { IconButton } from './ui'

export function MonthPicker({ value, onChange }: { value: string; onChange: (month: string) => void }) {
  const isCurrent = value === currentMonth()
  return (
    <div className="flex items-center gap-1 rounded-botao border border-line bg-surface">
      <IconButton label="Mês anterior" onClick={() => onChange(addMonths(value, -1))}>
        <ChevronLeft className="size-5" />
      </IconButton>
      <span className="min-w-36 text-center font-semibold" aria-live="polite">
        {monthLabel(value)}
      </span>
      <IconButton label="Próximo mês" onClick={() => onChange(addMonths(value, 1))}>
        <ChevronRight className="size-5" />
      </IconButton>
      {!isCurrent && (
        <button
          type="button"
          onClick={() => onChange(currentMonth())}
          className="mr-2 rounded-full px-3 py-1 text-sm font-medium text-accent hover:bg-hover"
        >
          Hoje
        </button>
      )}
    </div>
  )
}
