import { lazy, Suspense, useState } from 'react'

import { CategoryBars } from '../components/CategoryBars'
import { ErrorState, Money, PageHeader, Panel, Select, Skeleton } from '../components/ui'
import { addMonths, currentMonth, monthLabel } from '../lib/format'
import { useReports } from '../lib/queries'

const IncomeExpenseChart = lazy(() => import('../components/Charts').then((m) => ({ default: m.IncomeExpenseChart })))
const MonthlyBalanceChart = lazy(() =>
  import('../components/Charts').then((m) => ({ default: m.MonthlyBalanceChart })),
)

const PERIODS = [
  { value: '3', label: 'Últimos 3 meses' },
  { value: '6', label: 'Últimos 6 meses' },
  { value: '12', label: 'Últimos 12 meses' },
  { value: 'proximos', label: 'Este mês e os próximos 5' },
]

export default function ReportsPage() {
  const [period, setPeriod] = useState('6')
  const now = currentMonth()
  const from = period === 'proximos' ? now : addMonths(now, -(Number(period) - 1))
  const to = period === 'proximos' ? addMonths(now, 5) : now
  const report = useReports(from, to)
  const data = report.data

  return (
    <div>
      <PageHeader
        title="Relatórios"
        description="Para onde foi o dinheiro e como o saldo evoluiu."
        actions={
          <Select aria-label="Período" value={period} onChange={(e) => setPeriod(e.target.value)} className="w-64">
            {PERIODS.map((p) => (
              <option key={p.value} value={p.value}>
                {p.label}
              </option>
            ))}
          </Select>
        }
      />
      {report.isPending && (
        <div className="grid gap-4">
          <Skeleton className="h-80 rounded-cartao" />
          <Skeleton className="h-64 rounded-cartao" />
        </div>
      )}
      {report.isError && <ErrorState error={report.error} onRetry={() => report.refetch()} />}
      {data && (
        <div className="flex flex-col gap-6">
          <Panel>
            <h2 className="mb-4 text-lg font-semibold">Entradas e saídas por mês</h2>
            <Suspense fallback={<Skeleton className="h-64" />}>
              <IncomeExpenseChart months={data.months} />
            </Suspense>
            <details className="mt-4">
              <summary className="cursor-pointer text-sm font-semibold text-accent">Ver dados</summary>
              <div className="mt-3 overflow-x-auto">
                <table className="w-full min-w-[520px] text-sm">
                  <thead>
                    <tr className="bg-section text-left">
                      <th scope="col" className="px-3 py-2 font-semibold">Mês</th>
                      <th scope="col" className="px-3 py-2 text-right font-semibold">Entradas</th>
                      <th scope="col" className="px-3 py-2 text-right font-semibold">Saídas</th>
                      <th scope="col" className="px-3 py-2 text-right font-semibold">Saldo no fim do mês</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-line">
                    {data.months.map((m) => (
                      <tr key={m.month}>
                        <th scope="row" className="px-3 py-2 text-left font-medium">
                          {monthLabel(m.month)}
                          {m.projected && <span className="text-ink-2"> (projeção)</span>}
                        </th>
                        <td className="px-3 py-2 text-right">
                          <Money value={m.income} kind="RECEITA" />
                        </td>
                        <td className="px-3 py-2 text-right">
                          <Money value={m.expenses} kind="DESPESA" />
                        </td>
                        <td className="px-3 py-2 text-right">
                          <Money value={m.balanceEnd} />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </details>
          </Panel>

          <div className="grid gap-6 lg:grid-cols-2">
            <Panel>
              <h2 className="mb-4 text-lg font-semibold">Gastos por categoria</h2>
              {data.expensesByCategory.length === 0 ? (
                <p className="text-ink-2">Nenhuma despesa no período.</p>
              ) : (
                <CategoryBars items={data.expensesByCategory} limit={8} />
              )}
            </Panel>
            <Panel>
              <h2 className="mb-1 text-lg font-semibold">Evolução do saldo</h2>
              <p className="mb-4 text-sm text-ink-2">Saldo ao fim de cada mês. Tracejado: projeção.</p>
              <Suspense fallback={<Skeleton className="h-56" />}>
                <MonthlyBalanceChart months={data.months} />
              </Suspense>
            </Panel>
          </div>

          {data.incomeByCategory.length > 0 && (
            <Panel>
              <h2 className="mb-4 text-lg font-semibold">Receitas por categoria</h2>
              <CategoryBars items={data.incomeByCategory} limit={8} />
            </Panel>
          )}
        </div>
      )}
    </div>
  )
}
