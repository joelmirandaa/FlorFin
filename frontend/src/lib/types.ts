export type Kind = 'RECEITA' | 'DESPESA'
export type Frequency = 'UNICA' | 'SEMANAL' | 'MENSAL' | 'ANUAL'
export type DisplayStatus = 'PREVISTA' | 'RECEBIDA' | 'PENDENTE' | 'PAGA' | 'ATRASADA' | 'NO_CARTAO'
export type InvoiceStatus = 'ABERTA' | 'FECHADA' | 'PAGA' | 'ATRASADA'
export type AccountType = 'CORRENTE' | 'POUPANCA' | 'DINHEIRO' | 'OUTRA'

export interface Me {
  id: string
  name: string
  email: string
}

export interface Category {
  id: string
  name: string
  kind: Kind
}

export interface Account {
  id: string
  name: string
  institution?: string
  type: AccountType
  initialBalance: number
  balanceDate: string
  balance: number
  archived: boolean
}

export interface Invoice {
  month: string
  closingDate: string
  dueDate: string
  total: number
  status: InvoiceStatus
  paidDate?: string
  paidFromAccountId?: string
}

export interface Card {
  id: string
  name: string
  institution?: string
  creditLimit: number
  closingDay: number
  dueDay: number
  paymentAccountId?: string
  archived: boolean
  availableLimit: number
  currentInvoice: Invoice
}

export interface Transaction {
  id: string
  kind: Kind
  description: string
  amount: number
  date: string
  status: DisplayStatus
  settledDate?: string
  frequency: Frequency
  seriesId?: string
  accountId?: string
  cardId?: string
  invoiceMonth?: string
  categoryId?: string
  installmentPlanId?: string
  installmentNumber?: number
}

export interface InvoiceDetail {
  invoice: Invoice
  purchases: Transaction[]
  previousMonth: string
  nextMonth: string
}

export interface Installment {
  id: string
  kind: Kind
  description: string
  totalAmount: number
  installments: number
  installmentAmount: number
  firstDate: string
  lastDate: string
  frequency: Frequency
  accountId?: string
  cardId?: string
  categoryId?: string
  paidCount: number
  remainingAmount: number
  nextDate?: string
  finished: boolean
}

export interface InstallmentDetail {
  plan: Installment
  schedule: Transaction[]
}

export interface MonthSummary {
  incomeReceived: number
  incomeExpected: number
  expensesPaid: number
  expensesPending: number
  committed: number
  overdue: number
}

export interface InvoiceSummary {
  cardId: string
  cardName: string
  month: string
  dueDate: string
  total: number
  status: InvoiceStatus
}

export interface CategoryTotal {
  categoryId?: string
  name: string
  total: number
}

export interface BalancePoint {
  date: string
  balance: number
  projected: boolean
}

export interface Dashboard {
  month: string
  today: string
  hasAccounts: boolean
  currentBalance: number
  projectedEndOfMonth: number
  availableToSpend?: number
  summary: MonthSummary
  upcomingIncome: Transaction[]
  upcomingExpenses: Transaction[]
  overdue: Transaction[]
  invoices: InvoiceSummary[]
  expensesByCategory: CategoryTotal[]
  balanceSeries: BalancePoint[]
}

export interface CalendarItem {
  type: 'RECEITA' | 'DESPESA' | 'FATURA' | 'COMPRA_CARTAO'
  description: string
  amount: number
  status: string
  transactionId?: string
  cardId?: string
  invoiceMonth?: string
}

export interface CalendarDay {
  date: string
  balance?: number
  projected: boolean
  items: CalendarItem[]
}

export interface CalendarData {
  month: string
  days: CalendarDay[]
}

export interface MonthReport {
  month: string
  income: number
  incomeReceived: number
  expenses: number
  expensesPaid: number
  balanceEnd: number
  projected: boolean
}

export interface Report {
  from: string
  to: string
  months: MonthReport[]
  expensesByCategory: CategoryTotal[]
  incomeByCategory: CategoryTotal[]
}
