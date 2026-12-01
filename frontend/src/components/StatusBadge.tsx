import { AlertTriangle, CheckCircle2, Clock, CreditCard } from 'lucide-react'

import { invoiceStatusLabel, statusLabel } from '../lib/labels'
import type { DisplayStatus, InvoiceStatus } from '../lib/types'
import { Badge } from './ui'

/** Situação com texto e ícone, nunca só cor. */
export function StatusBadge({ status }: { status: DisplayStatus }) {
  switch (status) {
    case 'PAGA':
    case 'RECEBIDA':
      return (
        <Badge tone="success">
          <CheckCircle2 className="size-3.5" aria-hidden="true" />
          {statusLabel[status]}
        </Badge>
      )
    case 'ATRASADA':
      return (
        <Badge tone="danger">
          <AlertTriangle className="size-3.5" aria-hidden="true" />
          {statusLabel[status]}
        </Badge>
      )
    case 'NO_CARTAO':
      return (
        <Badge tone="brand">
          <CreditCard className="size-3.5" aria-hidden="true" />
          {statusLabel[status]}
        </Badge>
      )
    default:
      return (
        <Badge tone="neutral">
          <Clock className="size-3.5" aria-hidden="true" />
          {statusLabel[status]}
        </Badge>
      )
  }
}

export function InvoiceBadge({ status }: { status: InvoiceStatus }) {
  const tone = status === 'PAGA' ? 'success' : status === 'ATRASADA' ? 'danger' : status === 'FECHADA' ? 'warning' : 'neutral'
  return <Badge tone={tone}>{invoiceStatusLabel[status]}</Badge>
}
