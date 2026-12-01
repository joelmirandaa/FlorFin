import type { AccountType, DisplayStatus, Frequency, InvoiceStatus } from './types'

export const accountTypeLabel: Record<AccountType, string> = {
  CORRENTE: 'Conta corrente',
  POUPANCA: 'Poupança',
  DINHEIRO: 'Dinheiro em espécie',
  OUTRA: 'Outra',
}

export const frequencyLabel: Record<Frequency, string> = {
  UNICA: 'Não repete',
  SEMANAL: 'Toda semana',
  MENSAL: 'Todo mês',
  ANUAL: 'Todo ano',
}

export const statusLabel: Record<DisplayStatus, string> = {
  PREVISTA: 'Prevista',
  RECEBIDA: 'Recebida',
  PENDENTE: 'Pendente',
  PAGA: 'Paga',
  ATRASADA: 'Atrasada',
  NO_CARTAO: 'No cartão',
}

export const invoiceStatusLabel: Record<InvoiceStatus, string> = {
  ABERTA: 'Aberta',
  FECHADA: 'Fechada',
  PAGA: 'Paga',
  ATRASADA: 'Atrasada',
}
