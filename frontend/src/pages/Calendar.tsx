import { AlertTriangle, ArrowDownLeft, ArrowUpRight, CheckCircle2, CreditCard, ShoppingBag } from 'lucide-react'
import { useState } from 'react'
import { Link, useSearchParams } from 'react-router'

import { MonthPicker } from '../components/MonthPicker'
import { InvoiceBadge, StatusBadge } from '../components/StatusBadge'
import { ErrorState, Money, PageHeader, Panel, Skeleton, cx } from '../components/ui'
import { SettleDialog } from '../features/TransactionList'
import { currentMonth, parseDate, today, weekdayDate } from '../lib/format'
import { isPending } from '../lib/labels'
import { useCalendar, useTransactions } from '../lib/queries'
import type { CalendarDay, CalendarItem, DisplayStatus, InvoiceStatus, Transaction } from '../lib/types'

const WEEKDAYS = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb']

/** Marcadores com forma e cor diferentes, para não depender só da cor. */
function Marker({ type }: { type: CalendarItem['type'] }) {
  if (type === 'RECEITA') {
    return <ArrowDownLeft className="size-3.5 text-success" aria-hidden="true" />
  }
  if (type === 'FATURA') {
    return <CreditCard className="size-3.5 text-accent" aria-hidden="true" />
  }
  if (type === 'COMPRA_CARTAO') {
    return <ShoppingBag className="size-3.5 text-ink-2" aria-hidden="true" />
  }
  return <ArrowUpRight className="size-3.5 text-queimado dark:text-laranja" aria-hidden="true" />
}

const typeLabel: Record<CalendarItem['type'], string> = {
  RECEITA: 'Receita',
  DESPESA: 'Despesa',
  FATURA: 'Fatura',
  COMPRA_CARTAO: 'Compra no cartão',
}

const DONE = ['PAGA', 'RECEBIDA']
const OVERDUE = 'ATRASADA'

/** Situação do dia: algo atrasado, tudo resolvido ou nada a dizer (compras no cartão não contam). */
function dayState(day: CalendarDay): 'atrasado' | 'resolvido' | null {
  const items = day.items.filter((item) => item.type !== 'COMPRA_CARTAO')
  if (items.some((item) => item.status === OVERDUE)) {
    return 'atrasado'
  }
  if (items.length > 0 && items.every((item) => DONE.includes(item.status))) {
    return 'resolvido'
  }
  return null
}

export default function CalendarPage() {
  const [params, setParams] = useSearchParams()
  const month = params.get('mes') ?? currentMonth()
  const calendar = useCalendar(month)
  const defaultDay = month === currentMonth() ? today() : `${month}-01`
  const [selected, setSelected] = useState<string>(defaultDay)
  const [settling, setSettling] = useState<Transaction | null>(null)

  const selectedInMonth = selected.startsWith(month) ? selected : defaultDay
  const dayQuery = new URLSearchParams({ from: selectedInMonth, to: selectedInMonth })
  const dayTransactions = useTransactions(dayQuery)

  const days = calendar.data?.days ?? []
  const leading = days.length ? parseDate(days[0].date).getDay() : 0
  const selectedDay = days.find((d) => d.date === selectedInMonth)

  return (
    <div>
      <PageHeader
        title="Calendário"
        description="Os acontecimentos financeiros de cada dia."
        actions={
          <MonthPicker
            value={month}
            onChange={(value) => {
              setParams(value === currentMonth() ? {} : { mes: value }, { replace: true })
              setSelected(value === currentMonth() ? today() : `${value}-01`)
            }}
          />
        }
      />

      <div className="mb-4 flex flex-wrap gap-4 text-sm text-ink-2">
        {(['RECEITA', 'DESPESA', 'FATURA', 'COMPRA_CARTAO'] as const).map((type) => (
          <span key={type} className="flex items-center gap-1.5">
            <Marker type={type} />
            {typeLabel[type]}
          </span>
        ))}
        <span className="flex items-center gap-1.5">
          <CheckCircle2 className="size-3.5 text-success" aria-hidden="true" />
          Tudo pago ou recebido
        </span>
        <span className="flex items-center gap-1.5">
          <AlertTriangle className="size-3.5 text-danger" aria-hidden="true" />
          Tem atraso
        </span>
      </div>

      {calendar.isError && <ErrorState error={calendar.error} onRetry={() => calendar.refetch()} />}

      <div className="grid gap-6 lg:grid-cols-[1fr_380px]">
        <Panel className="!p-2 md:!p-4">
          {calendar.isPending ? (
            <Skeleton className="h-96" />
          ) : (
            <div role="grid" aria-label="Dias do mês">
              <div role="row" className="mb-1 grid grid-cols-7 text-center text-xs font-semibold tracking-[0.04em] text-ink-2 uppercase">
                {WEEKDAYS.map((day) => (
                  <span key={day} role="columnheader" className="py-2">
                    {day}
                  </span>
                ))}
              </div>
              <div className="grid grid-cols-7 gap-1">
                {Array.from({ length: leading }, (_, i) => (
                  <span key={`vazio-${i}`} aria-hidden="true" />
                ))}
                {days.map((day) => {
                  const date = parseDate(day.date).getDate()
                  const isToday = day.date === today()
                  const isSelected = day.date === selectedInMonth
                  const types = [...new Set(day.items.map((item) => item.type))]
                  const state = dayState(day)
                  const stateLabel =
                    state === 'atrasado' ? ', com atraso' : state === 'resolvido' ? ', tudo pago ou recebido' : ''
                  return (
                    <button
                      key={day.date}
                      type="button"
                      role="gridcell"
                      aria-selected={isSelected}
                      aria-label={`${weekdayDate(day.date)}, ${day.items.length} ${day.items.length === 1 ? 'lançamento' : 'lançamentos'}${stateLabel}`}
                      onClick={() => setSelected(day.date)}
                      className={cx(
                        'flex min-h-14 flex-col items-center gap-1 rounded-botao p-1 transition md:min-h-20 md:items-start md:p-2',
                        isSelected ? 'bg-selected ring-2 ring-brand' : 'hover:bg-hover',
                        state === 'atrasado' && !isSelected && 'bg-danger-bg',
                      )}
                    >
                      <span
                        className={cx(
                          'inline-flex size-7 items-center justify-center rounded-full text-sm numeros',
                          isToday ? 'bg-brand font-bold text-on-brand' : 'font-medium',
                        )}
                      >
                        {date}
                      </span>
                      <span className="flex flex-wrap gap-0.5">
                        {types.map((type) => (
                          <Marker key={type} type={type} />
                        ))}
                        {state === 'atrasado' && <AlertTriangle className="size-3.5 text-danger" aria-hidden="true" />}
                        {state === 'resolvido' && <CheckCircle2 className="size-3.5 text-success" aria-hidden="true" />}
                      </span>
                    </button>
                  )
                })}
              </div>
            </div>
          )}
        </Panel>

        <Panel aria-live="polite">
          <h2 className="text-lg font-semibold">{weekdayDate(selectedInMonth)}</h2>
          {selectedDay?.balance !== undefined && selectedDay?.balance !== null && (
            <p className="mt-1 text-sm text-ink-2">
              {selectedDay.projected ? 'Saldo projetado no fim do dia: ' : 'Saldo no fim do dia: '}
              <Money value={selectedDay.balance} className="font-semibold text-ink" />
            </p>
          )}
          {!selectedDay || selectedDay.items.length === 0 ? (
            <p className="mt-6 text-ink-2">Nada marcado para este dia.</p>
          ) : (
            <ul className="mt-4 divide-y divide-line">
              {selectedDay.items.map((item, index) => {
                const tx = dayTransactions.data?.find((t) => t.id === item.transactionId)
                const pending = tx && isPending(tx)
                return (
                  <li key={item.transactionId ?? `${item.cardId}-${index}`} className="flex items-center gap-3 py-3">
                    <Marker type={item.type} />
                    <div className="min-w-0 flex-1">
                      {item.type === 'FATURA' ? (
                        <Link to={`/cartoes/${item.cardId}?fatura=${item.invoiceMonth}`} className="font-medium text-accent hover:underline">
                          {item.description}
                        </Link>
                      ) : (
                        <p className="truncate font-medium">{item.description}</p>
                      )}
                      <p className="flex flex-wrap items-center gap-2 text-xs text-ink-2">
                        {typeLabel[item.type]}
                        {item.type === 'FATURA' ? (
                          <InvoiceBadge status={item.status as InvoiceStatus} />
                        ) : (
                          item.type !== 'COMPRA_CARTAO' && <StatusBadge status={item.status as DisplayStatus} />
                        )}
                      </p>
                    </div>
                    <Money
                      value={item.amount}
                      kind={item.type === 'RECEITA' ? 'RECEITA' : 'DESPESA'}
                      className="text-sm font-semibold"
                    />
                    {pending && (
                      <button
                        type="button"
                        onClick={() => setSettling(tx)}
                        className="rounded-full px-2 py-1 text-xs font-semibold text-accent hover:bg-hover"
                      >
                        {tx.kind === 'RECEITA' ? 'Recebi' : 'Paguei'}
                      </button>
                    )}
                  </li>
                )
              })}
            </ul>
          )}
        </Panel>
      </div>
      {settling && <SettleDialog tx={settling} onClose={() => setSettling(null)} />}
    </div>
  )
}
