const brl = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export function money(value: number): string {
  return brl.format(value)
}

/** Valor com sinal explícito (+ / −), para não depender só da cor. */
export function signedMoney(value: number, kind: 'RECEITA' | 'DESPESA'): string {
  return (kind === 'RECEITA' ? '+ ' : '− ') + brl.format(Math.abs(value))
}

/** Converte "2026-03-15" em Date local (sem fuso). */
export function parseDate(iso: string): Date {
  const [y, m, d] = iso.split('-').map(Number)
  return new Date(y, m - 1, d)
}

export function isoDate(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

export function today(): string {
  return isoDate(new Date())
}

export function currentMonth(): string {
  return today().slice(0, 7)
}

export function shortDate(iso: string): string {
  return parseDate(iso).toLocaleDateString('pt-BR', { day: '2-digit', month: '2-digit' })
}

export function longDate(iso: string): string {
  return parseDate(iso).toLocaleDateString('pt-BR', { day: 'numeric', month: 'long', year: 'numeric' })
}

export function weekdayDate(iso: string): string {
  const text = parseDate(iso).toLocaleDateString('pt-BR', { weekday: 'long', day: 'numeric', month: 'long' })
  return text.charAt(0).toUpperCase() + text.slice(1)
}

export function monthLabel(yearMonth: string): string {
  const [y, m] = yearMonth.split('-').map(Number)
  const text = new Date(y, m - 1, 1).toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' })
  return text.charAt(0).toUpperCase() + text.slice(1)
}

export function shortMonthLabel(yearMonth: string): string {
  const [y, m] = yearMonth.split('-').map(Number)
  const text = new Date(y, m - 1, 1).toLocaleDateString('pt-BR', { month: 'short' }).replace('.', '')
  return text.charAt(0).toUpperCase() + text.slice(1) + '/' + String(y).slice(2)
}

export function addMonths(yearMonth: string, delta: number): string {
  const [y, m] = yearMonth.split('-').map(Number)
  const date = new Date(y, m - 1 + delta, 1)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
}

export function monthRange(yearMonth: string): { from: string; to: string } {
  const [y, m] = yearMonth.split('-').map(Number)
  return { from: isoDate(new Date(y, m - 1, 1)), to: isoDate(new Date(y, m, 0)) }
}

/** Converte "1.234,56" ou "1234.56" em número. */
export function parseMoneyInput(value: string): number | null {
  const clean = value.replace(/[^\d,.-]/g, '')
  if (!clean) {
    return null
  }
  const normalized = clean.includes(',') ? clean.replace(/\./g, '').replace(',', '.') : clean
  const number = Number(normalized)
  return Number.isFinite(number) ? Math.round(number * 100) / 100 : null
}

export function moneyInput(value: number | undefined | null): string {
  if (value === undefined || value === null) {
    return ''
  }
  return value.toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}
