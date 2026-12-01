import type { CategoryTotal } from '../lib/types'
import { Money } from './ui'

/** Totais por categoria em barras horizontais (uma cor só: a magnitude é o comprimento). */
export function CategoryBars({ items, limit = 6 }: { items: CategoryTotal[]; limit?: number }) {
  const top = items.slice(0, limit)
  const rest = items.slice(limit).reduce((sum, item) => sum + item.total, 0)
  const rows = rest > 0 ? [...top, { name: 'Outras', total: rest }] : top
  const max = Math.max(...rows.map((row) => row.total), 1)
  return (
    <ul className="flex flex-col gap-3">
      {rows.map((row) => (
        <li key={row.name} title={row.name}>
          <div className="mb-1 flex items-baseline justify-between gap-3 text-sm">
            <span className="truncate font-medium">{row.name}</span>
            <Money value={row.total} className="text-ink-2" />
          </div>
          <div className="h-2 rounded-full bg-section" aria-hidden="true">
            <div
              className="h-2 rounded-full bg-laranja"
              style={{ width: `${Math.max((row.total / max) * 100, 2)}%` }}
            />
          </div>
        </li>
      ))}
    </ul>
  )
}
