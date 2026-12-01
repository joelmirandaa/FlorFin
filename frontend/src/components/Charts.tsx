import {
  BarElement,
  CategoryScale,
  Chart as ChartJS,
  Filler,
  Legend,
  LinearScale,
  LineElement,
  PointElement,
  Tooltip,
  type ChartOptions,
} from 'chart.js'
import { Bar, Line } from 'react-chartjs-2'

import { money, shortDate, shortMonthLabel } from '../lib/format'
import { usePrefs } from '../lib/prefs'
import type { BalancePoint, MonthReport } from '../lib/types'

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, BarElement, Filler, Tooltip, Legend)

/**
 * Cores dos gráficos, validadas para daltonismo (dataviz validate_palette):
 * claro: entradas #2E7D46, saídas #F26B1D (ΔE 7,1 — exige legenda e tabela, que os gráficos têm);
 * escuro: entradas #5DB06B, saídas #F26B1D (ΔE 8,0).
 */
function useChartColors() {
  const { theme } = usePrefs()
  const dark = document.documentElement.classList.contains('dark')
  return {
    key: theme + String(dark),
    income: dark ? '#5DB06B' : '#2E7D46',
    expense: '#F26B1D',
    line: dark ? '#FFA24A' : '#C2501B',
    fill: dark ? 'rgba(255, 162, 74, 0.12)' : 'rgba(194, 80, 27, 0.08)',
    grid: dark ? '#3A2C24' : '#E8DCCF',
    text: dark ? '#B9A898' : '#6B5548',
    surface: dark ? '#1E1612' : '#FFFFFF',
    tooltipBg: dark ? '#F7ECDF' : '#2B1810',
    tooltipText: dark ? '#2B1810' : '#F7ECDF',
  }
}

function baseOptions(colors: ReturnType<typeof useChartColors>, hideValues: boolean) {
  const format = (value: number) => (hideValues ? 'R$ ••••' : money(value))
  return {
    responsive: true,
    maintainAspectRatio: false,
    animation: { duration: 400 },
    interaction: { mode: 'index' as const, intersect: false },
    font: { family: 'Montserrat' },
    plugins: {
      legend: { display: false },
      tooltip: {
        backgroundColor: colors.tooltipBg,
        titleColor: colors.tooltipText,
        bodyColor: colors.tooltipText,
        padding: 10,
        cornerRadius: 8,
        titleFont: { family: 'Montserrat', weight: 600 as const },
        bodyFont: { family: 'Montserrat' },
        callbacks: {
          label: (context: { dataset: { label?: string }; parsed: { y: number | null } }) =>
            `${context.dataset.label}: ${format(context.parsed.y ?? 0)}`,
        },
      },
    },
    scales: {
      x: {
        grid: { display: false },
        border: { color: colors.grid },
        ticks: { color: colors.text, font: { family: 'Montserrat', size: 12 }, maxRotation: 0, autoSkipPadding: 16 },
      },
      y: {
        grid: { color: colors.grid },
        border: { display: false },
        ticks: {
          color: colors.text,
          font: { family: 'Montserrat', size: 12 },
          maxTicksLimit: 5,
          callback: (value: string | number) =>
            hideValues ? '' : Number(value).toLocaleString('pt-BR', { notation: 'compact', style: 'currency', currency: 'BRL' }),
        },
      },
    },
  }
}

/** Saldo dia a dia: linha cheia até hoje, tracejada na projeção. */
export function BalanceChart({ points }: { points: BalancePoint[] }) {
  const colors = useChartColors()
  const { hideValues } = usePrefs()
  const firstProjected = points.findIndex((p) => p.projected)
  const options = baseOptions(colors, hideValues) as ChartOptions<'line'>

  return (
    <div className="h-56 md:h-64">
      <Line
        key={colors.key}
        options={options}
        aria-label="Gráfico da evolução do saldo no mês"
        role="img"
        data={{
          labels: points.map((p) => shortDate(p.date)),
          datasets: [
            {
              label: 'Saldo',
              data: points.map((p) => p.balance),
              borderColor: colors.line,
              backgroundColor: colors.fill,
              fill: true,
              borderWidth: 2,
              tension: 0.25,
              pointRadius: 0,
              pointHoverRadius: 5,
              pointHoverBorderWidth: 2,
              pointHoverBorderColor: colors.surface,
              pointHoverBackgroundColor: colors.line,
              segment: {
                borderDash: (ctx) => (firstProjected >= 0 && ctx.p0DataIndex >= firstProjected ? [6, 4] : undefined),
              },
            },
          ],
        }}
      />
    </div>
  )
}

/** Entradas e saídas por mês. */
export function IncomeExpenseChart({ months }: { months: MonthReport[] }) {
  const colors = useChartColors()
  const { hideValues } = usePrefs()
  const options = baseOptions(colors, hideValues) as ChartOptions<'bar'>

  return (
    <div>
      <div className="mb-3 flex flex-wrap gap-4 text-sm text-ink-2" aria-hidden="true">
        <span className="flex items-center gap-2">
          <span className="size-3 rounded-sm" style={{ background: colors.income }} /> Entradas
        </span>
        <span className="flex items-center gap-2">
          <span className="size-3 rounded-sm" style={{ background: colors.expense }} /> Saídas
        </span>
      </div>
      <div className="h-64">
        <Bar
          key={colors.key}
          options={options}
          aria-label="Gráfico de entradas e saídas por mês"
          role="img"
          data={{
            labels: months.map((m) => shortMonthLabel(m.month)),
            datasets: [
              {
                label: 'Entradas',
                data: months.map((m) => m.income),
                backgroundColor: colors.income,
                borderRadius: 4,
                borderSkipped: 'bottom',
                borderColor: colors.surface,
                borderWidth: { left: 1, right: 1 },
                maxBarThickness: 28,
              },
              {
                label: 'Saídas',
                data: months.map((m) => m.expenses),
                backgroundColor: colors.expense,
                borderRadius: 4,
                borderSkipped: 'bottom',
                borderColor: colors.surface,
                borderWidth: { left: 1, right: 1 },
                maxBarThickness: 28,
              },
            ],
          }}
        />
      </div>
    </div>
  )
}

/** Evolução do saldo ao fim de cada mês. */
export function MonthlyBalanceChart({ months }: { months: MonthReport[] }) {
  const colors = useChartColors()
  const { hideValues } = usePrefs()
  const firstProjected = months.findIndex((m) => m.projected)
  const options = baseOptions(colors, hideValues) as ChartOptions<'line'>
  return (
    <div className="h-56">
      <Line
        key={colors.key}
        options={options}
        aria-label="Gráfico do saldo ao fim de cada mês"
        role="img"
        data={{
          labels: months.map((m) => shortMonthLabel(m.month)),
          datasets: [
            {
              label: 'Saldo no fim do mês',
              data: months.map((m) => m.balanceEnd),
              borderColor: colors.line,
              backgroundColor: colors.line,
              borderWidth: 2,
              tension: 0.25,
              pointRadius: 4,
              pointBorderColor: colors.surface,
              pointBorderWidth: 2,
              segment: {
                borderDash: (ctx) => (firstProjected >= 0 && ctx.p1DataIndex >= firstProjected ? [6, 4] : undefined),
              },
            },
          ],
        }}
      />
    </div>
  )
}
