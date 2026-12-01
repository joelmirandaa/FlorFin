import { AlertTriangle, ArrowDownLeft, ArrowUpRight, CreditCard, Info, Plus } from 'lucide-react'
import { lazy, Suspense, useState, type ReactNode } from 'react'
import { Link, useSearchParams } from 'react-router'

import { CategoryBars } from '../components/CategoryBars'
import { MonthPicker } from '../components/MonthPicker'
import { InvoiceBadge } from '../components/StatusBadge'
import { Button, EmptyState, ErrorState, Money, Panel, Skeleton } from '../components/ui'
import { useTransactionForm } from '../features/TransactionForm'
import { SettleDialog, TransactionRow } from '../features/TransactionList'
import { currentMonth, monthLabel, shortDate } from '../lib/format'
import { useDashboard, useMe } from '../lib/queries'
import type { Transaction } from '../lib/types'

const BalanceChart = lazy(() => import('../components/Charts').then((m) => ({ default: m.BalanceChart })))

function SummaryTile({ label, value, help }: { label: string; value: number; help?: string }) {
  return (
    <div className="rounded-cartao border border-line bg-surface p-4 shadow-card">
      <p className="text-sm font-medium text-ink-2">{label}</p>
      <p className="mt-1 text-xl font-semibold">
        <Money value={value} />
      </p>
      {help && <p className="mt-1 text-xs text-ink-2">{help}</p>}
    </div>
  )
}

function DashboardSkeleton() {
  return (
    <div className="flex flex-col gap-6" aria-busy="true" aria-label="Carregando o resumo">
      <Skeleton className="h-44 rounded-cartao" />
      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        {Array.from({ length: 4 }, (_, i) => (
          <Skeleton key={i} className="h-24 rounded-cartao" />
        ))}
      </div>
      <Skeleton className="h-72 rounded-cartao" />
    </div>
  )
}

function UpcomingList({
  title,
  icon,
  items,
  empty,
  onSettle,
}: {
  title: string
  icon: ReactNode
  items: Transaction[]
  empty: string
  onSettle: (tx: Transaction) => void
}) {
  return (
    <Panel className="!p-0">
      <h2 className="flex items-center gap-2 px-4 pt-4 text-lg font-semibold md:px-6 md:pt-6">
        {icon}
        {title}
      </h2>
      {items.length === 0 ? (
        <p className="px-4 py-6 text-ink-2 md:px-6">{empty}</p>
      ) : (
        <ul className="mt-2 divide-y divide-line">
          {items.slice(0, 5).map((tx) => (
            <TransactionRow key={tx.id} tx={tx} onSettle={onSettle} compact />
          ))}
        </ul>
      )}
    </Panel>
  )
}

export default function DashboardPage() {
  const me = useMe()
  const [params, setParams] = useSearchParams()
  const month = params.get('mes') ?? currentMonth()
  const dashboard = useDashboard(month)
  const openForm = useTransactionForm()
  const [settling, setSettling] = useState<Transaction | null>(null)

  const firstName = me.data?.name.split(' ')[0] ?? ''
  const isCurrent = month === currentMonth()
  const data = dashboard.data

  return (
    <div className="flex flex-col gap-6">
      <header className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-[26px] md:text-[32px]">Olá, {firstName}</h1>
          <p className="mt-1 text-ink-2">{isCurrent ? 'Seu mês até agora' : monthLabel(month)}</p>
        </div>
        <MonthPicker
          value={month}
          onChange={(value) => setParams(value === currentMonth() ? {} : { mes: value }, { replace: true })}
        />
      </header>

      {dashboard.isPending && <DashboardSkeleton />}
      {dashboard.isError && <ErrorState error={dashboard.error} onRetry={() => dashboard.refetch()} />}

      {data && !data.hasAccounts && (
        <Panel>
          <EmptyState
            title="Seu jardim ainda está vazio"
            description="Comece cadastrando a conta do banco ou o dinheiro que você tem hoje. Depois, suas receitas e despesas."
            action={
              <Link
                to="/contas?nova=1"
                className="inline-flex h-12 items-center gap-2 rounded-botao bg-brand px-5 font-semibold text-on-brand hover:bg-brand-hover"
              >
                <Plus className="size-5" aria-hidden="true" />
                Cadastrar conta
              </Link>
            }
          />
        </Panel>
      )}

      {data && data.hasAccounts && (
        <>
          {data.overdue.length > 0 && (
            <div className="flex items-start gap-3 rounded-botao border-l-4 border-danger bg-danger-bg px-4 py-3 text-danger" role="status">
              <AlertTriangle className="size-5 shrink-0" aria-hidden="true" />
              <p className="text-sm font-medium">
                {data.overdue.length === 1
                  ? `${data.overdue[0].description} venceu em ${shortDate(data.overdue[0].date)}. Quer marcar como paga?`
                  : `${data.overdue.length} contas estão atrasadas.`}{' '}
                <Link to="/lancamentos?situacao=ATRASADA" className="underline underline-offset-2">
                  Ver atrasadas
                </Link>
              </p>
            </div>
          )}

          <section
            aria-label="Saldo"
            className="gradiente-destaque relative overflow-hidden rounded-cartao p-6 text-white shadow-raised md:p-8"
          >
            <p className="text-sm font-semibold tracking-[0.04em] uppercase opacity-90">
              {data.availableToSpend !== undefined && data.availableToSpend !== null
                ? 'Disponível para gastar'
                : 'Saldo no fim do mês'}
            </p>
            <p className="mt-2 text-[40px] leading-none font-bold md:text-[48px]">
              <Money value={data.availableToSpend ?? data.projectedEndOfMonth} />
            </p>
            <div className="mt-6 grid gap-4 text-sm sm:grid-cols-2">
              <div>
                <p className="opacity-90">Saldo atual</p>
                <p className="text-lg font-semibold">
                  <Money value={data.currentBalance} />
                </p>
              </div>
              <div>
                <p className="opacity-90">Saldo projetado no fim do mês</p>
                <p className="text-lg font-semibold">
                  <Money value={data.projectedEndOfMonth} />
                </p>
              </div>
            </div>
            <p className="mt-4 flex items-start gap-2 text-xs opacity-90">
              <Info className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
              O saldo é o informado por você nas contas, mais o que foi lançado aqui. Não é o saldo lido do banco.
            </p>
          </section>

          <div className="grid grid-cols-2 gap-3 md:gap-4 lg:grid-cols-4">
            <SummaryTile label="Receitas recebidas" value={data.summary.incomeReceived} />
            <SummaryTile label="Receitas previstas" value={data.summary.incomeExpected} />
            <SummaryTile label="Despesas pagas" value={data.summary.expensesPaid} />
            <SummaryTile
              label="Total comprometido"
              value={data.summary.committed}
              help="O que ainda falta pagar até o fim do mês, inclusive atrasos."
            />
          </div>

          <div className="grid gap-4 lg:grid-cols-2">
            <UpcomingList
              title="Próximos vencimentos"
              icon={<ArrowUpRight className="size-5 text-danger" aria-hidden="true" />}
              items={[...data.overdue, ...data.upcomingExpenses]}
              empty="Nenhuma conta vence nos próximos 7 dias."
              onSettle={setSettling}
            />
            <UpcomingList
              title="Próximos recebimentos"
              icon={<ArrowDownLeft className="size-5 text-success" aria-hidden="true" />}
              items={data.upcomingIncome}
              empty="Nenhum recebimento previsto para os próximos 7 dias."
              onSettle={setSettling}
            />
          </div>

          {data.invoices.length > 0 && (
            <Panel>
              <h2 className="mb-4 flex items-center gap-2 text-lg font-semibold">
                <CreditCard className="size-5 text-accent" aria-hidden="true" />
                Faturas
              </h2>
              <ul className="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
                {data.invoices.map((invoice) => (
                  <li key={invoice.cardId}>
                    <Link
                      to={`/cartoes/${invoice.cardId}?fatura=${invoice.month}`}
                      className="flex items-center justify-between gap-3 rounded-botao border border-line p-4 transition hover:-translate-y-0.5 hover:shadow-card"
                    >
                      <div>
                        <p className="font-semibold">{invoice.cardName}</p>
                        <p className="text-sm text-ink-2">Vence em {shortDate(invoice.dueDate)}</p>
                      </div>
                      <div className="flex flex-col items-end gap-1">
                        <Money value={invoice.total} className="font-semibold" />
                        <InvoiceBadge status={invoice.status} />
                      </div>
                    </Link>
                  </li>
                ))}
              </ul>
            </Panel>
          )}

          <div className="grid gap-4 lg:grid-cols-5">
            <Panel className="lg:col-span-3">
              <h2 className="text-lg font-semibold">Evolução do saldo</h2>
              <p className="mb-4 text-sm text-ink-2">Linha cheia: o que já aconteceu. Tracejada: projeção.</p>
              <Suspense fallback={<Skeleton className="h-56 md:h-64" />}>
                <BalanceChart points={data.balanceSeries} />
              </Suspense>
            </Panel>
            <Panel className="lg:col-span-2">
              <h2 className="mb-4 text-lg font-semibold">Para onde foi o dinheiro</h2>
              {data.expensesByCategory.length === 0 ? (
                <p className="text-ink-2">Nenhuma despesa neste mês.</p>
              ) : (
                <CategoryBars items={data.expensesByCategory} />
              )}
            </Panel>
          </div>

          <div className="md:hidden">
            <Button full icon={<Plus className="size-5" />} onClick={() => openForm()}>
              Novo lançamento
            </Button>
          </div>
        </>
      )}

      {settling && <SettleDialog tx={settling} onClose={() => setSettling(null)} />}
    </div>
  )
}
