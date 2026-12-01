import { Check, MoreVertical, Pencil, RotateCcw, Trash2 } from 'lucide-react'
import { useEffect, useRef, useState, type FormEvent, type ReactNode } from 'react'

import { ConfirmDialog, Modal } from '../components/Modal'
import { StatusBadge } from '../components/StatusBadge'
import { useToast } from '../components/Toast'
import { Button, Field, Input, Money, MoneyInput, Select, cx } from '../components/ui'
import { api, ApiError } from '../lib/api'
import { moneyInput, parseMoneyInput, shortDate, today, weekdayDate } from '../lib/format'
import { useAccounts, useCards, useCategories, useFinanceMutation } from '../lib/queries'
import type { Transaction } from '../lib/types'
import { useTransactionForm } from './TransactionForm'

/** Lista de lançamentos agrupada por dia, com ações. */
export function TransactionList({ items, groupByDay = true }: { items: Transaction[]; groupByDay?: boolean }) {
  const [settling, setSettling] = useState<Transaction | null>(null)
  const [deleting, setDeleting] = useState<Transaction | null>(null)

  const groups = new Map<string, Transaction[]>()
  for (const tx of items) {
    const key = groupByDay ? tx.date : 'all'
    groups.set(key, [...(groups.get(key) ?? []), tx])
  }

  return (
    <>
      <div className="flex flex-col gap-4">
        {[...groups.entries()].map(([day, list]) => (
          <section key={day} aria-label={groupByDay ? weekdayDate(day) : undefined}>
            {groupByDay && <h3 className="mb-2 text-sm font-semibold text-ink-2">{weekdayDate(day)}</h3>}
            <ul className="divide-y divide-line overflow-hidden rounded-cartao border border-line bg-surface">
              {list.map((tx) => (
                <TransactionRow key={tx.id} tx={tx} onSettle={setSettling} onDelete={setDeleting} />
              ))}
            </ul>
          </section>
        ))}
      </div>
      {settling && <SettleDialog tx={settling} onClose={() => setSettling(null)} />}
      {deleting && <DeleteDialog tx={deleting} onClose={() => setDeleting(null)} />}
    </>
  )
}

export function TransactionRow({
  tx,
  onSettle,
  onDelete,
  compact,
}: {
  tx: Transaction
  onSettle: (tx: Transaction) => void
  onDelete?: (tx: Transaction) => void
  compact?: boolean
}) {
  const categories = useCategories()
  const accounts = useAccounts()
  const cards = useCards()
  const openForm = useTransactionForm()
  const toast = useToast()
  const reopen = useFinanceMutation(() => api.post(`/api/transactions/${tx.id}/reopen`))

  const category = categories.data?.find((c) => c.id === tx.categoryId)?.name
  const where = tx.cardId
    ? cards.data?.find((c) => c.id === tx.cardId)?.name
    : accounts.data?.find((a) => a.id === tx.accountId)?.name
  const pending = tx.status === 'PENDENTE' || tx.status === 'PREVISTA' || tx.status === 'ATRASADA'
  const done = tx.status === 'PAGA' || tx.status === 'RECEBIDA'

  return (
    <li className="flex min-w-0 items-center gap-3 px-4 py-3">
      <div className="min-w-0 flex-1">
        <p className="truncate font-medium">{tx.description}</p>
        <p className="flex flex-wrap items-center gap-x-2 gap-y-1 text-sm text-ink-2">
          {compact && <span>{shortDate(tx.date)}</span>}
          {category && <span>{category}</span>}
          {where && <span>· {where}</span>}
          <StatusBadge status={tx.status} />
        </p>
      </div>
      <Money value={tx.amount} kind={tx.kind} className="font-semibold" />
      {pending && (
        <span className="hidden sm:block">
          <Button variant="secondary" size="compact" icon={<Check className="size-4" />} onClick={() => onSettle(tx)}>
            {tx.kind === 'RECEITA' ? 'Recebi' : 'Paguei'}
          </Button>
        </span>
      )}
      <RowMenu
        items={[
          pending && {
            label: tx.kind === 'RECEITA' ? 'Marcar como recebida' : 'Marcar como paga',
            icon: <Check className="size-4" />,
            onClick: () => onSettle(tx),
            mobileOnly: true,
          },
          done && {
            label: 'Reabrir',
            icon: <RotateCcw className="size-4" />,
            onClick: () =>
              reopen.mutate(undefined, {
                onSuccess: () => toast('Lançamento reaberto.'),
                onError: (e) => toast(e.message, 'danger'),
              }),
          },
          { label: 'Editar', icon: <Pencil className="size-4" />, onClick: () => openForm({ editing: tx }) },
          onDelete &&
            !tx.installmentPlanId && {
              label: 'Excluir',
              icon: <Trash2 className="size-4" />,
              onClick: () => onDelete(tx),
              danger: true,
            },
        ]}
      />
    </li>
  )
}

interface MenuItem {
  label: string
  icon: ReactNode
  onClick: () => void
  danger?: boolean
  mobileOnly?: boolean
}

function RowMenu({ items }: { items: (MenuItem | false | undefined | null)[] }) {
  const [open, setOpen] = useState(false)
  const ref = useRef<HTMLDivElement>(null)
  const visible = items.filter(Boolean) as MenuItem[]

  useEffect(() => {
    if (!open) {
      return
    }
    const close = (event: MouseEvent | KeyboardEvent) => {
      if (event instanceof KeyboardEvent ? event.key === 'Escape' : !ref.current?.contains(event.target as Node)) {
        setOpen(false)
      }
    }
    document.addEventListener('mousedown', close)
    document.addEventListener('keydown', close)
    return () => {
      document.removeEventListener('mousedown', close)
      document.removeEventListener('keydown', close)
    }
  }, [open])

  return (
    <div ref={ref} className="relative">
      <button
        type="button"
        aria-label="Mais ações"
        aria-haspopup="menu"
        aria-expanded={open}
        onClick={() => setOpen((v) => !v)}
        className="inline-flex size-11 items-center justify-center rounded-botao text-ink-2 hover:bg-hover"
      >
        <MoreVertical className="size-5" />
      </button>
      {open && (
        <ul
          role="menu"
          className="absolute right-0 z-20 mt-1 w-56 overflow-hidden rounded-botao border border-line bg-surface py-1 shadow-card"
        >
          {visible.map((item) => (
            <li key={item.label} role="none" className={cx(item.mobileOnly && 'sm:hidden')}>
              <button
                type="button"
                role="menuitem"
                onClick={() => {
                  setOpen(false)
                  item.onClick()
                }}
                className={cx(
                  'flex w-full items-center gap-3 px-4 py-3 text-left text-sm hover:bg-selected',
                  item.danger && 'text-danger',
                )}
              >
                {item.icon}
                {item.label}
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

export function SettleDialog({ tx, onClose }: { tx: Transaction; onClose: () => void }) {
  const accounts = useAccounts()
  const toast = useToast()
  const activeAccounts = (accounts.data ?? []).filter((a) => !a.archived)
  const [chosenAccount, setAccountId] = useState(tx.accountId ?? '')
  const accountId = chosenAccount || activeAccounts[0]?.id || ''
  const [date, setDate] = useState(tx.date > today() ? today() : tx.date)
  const [amount, setAmount] = useState(moneyInput(tx.amount))
  const [error, setError] = useState<string | null>(null)
  const mutation = useFinanceMutation((body: unknown) => api.post(`/api/transactions/${tx.id}/settle`, body))

  function submit(event: FormEvent) {
    event.preventDefault()
    const value = parseMoneyInput(amount)
    if (!accountId) {
      setError('Escolha a conta.')
      return
    }
    if (value === null || value <= 0) {
      setError('Informe um valor maior que zero.')
      return
    }
    mutation.mutate(
      { accountId, date, amount: value },
      {
        onSuccess: () => {
          toast(tx.kind === 'RECEITA' ? 'Receita marcada como recebida.' : 'Despesa paga. Seu saldo foi atualizado.')
          onClose()
        },
        onError: (e) => setError(e instanceof ApiError ? e.message : 'Não foi possível salvar.'),
      },
    )
  }

  return (
    <Modal
      open
      title={tx.kind === 'RECEITA' ? 'Marcar como recebida' : 'Marcar como paga'}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>
            Cancelar
          </Button>
          <Button type="submit" form="form-baixa" loading={mutation.isPending} loadingText="Salvando…">
            Confirmar
          </Button>
        </>
      }
    >
      <form id="form-baixa" onSubmit={submit} noValidate className="flex flex-col gap-5">
        <p className="font-medium">{tx.description}</p>
        {error && (
          <p role="alert" className="rounded-botao bg-danger-bg px-4 py-3 text-sm font-medium text-danger">
            {error}
          </p>
        )}
        {activeAccounts.length === 0 ? (
          <p className="text-ink-2">Cadastre uma conta em Contas para registrar onde o valor entrou ou saiu.</p>
        ) : (
          <>
            <Field label={tx.kind === 'RECEITA' ? 'Recebido em qual conta' : 'Pago com qual conta'}>
              {(id) => (
                <Select id={id} value={accountId} onChange={(e) => setAccountId(e.target.value)}>
                  {activeAccounts.map((account) => (
                    <option key={account.id} value={account.id}>
                      {account.name}
                    </option>
                  ))}
                </Select>
              )}
            </Field>
            <div className="grid gap-5 md:grid-cols-2">
              <Field label="Data">
                {(id) => <Input id={id} type="date" value={date} onChange={(e) => setDate(e.target.value)} />}
              </Field>
              <Field label="Valor efetivo" help="Pode ser diferente do previsto.">
                {(id, describedBy) => (
                  <MoneyInput
                    id={id}
                    aria-describedby={describedBy}
                    value={amount}
                    onChange={(e) => setAmount(e.target.value)}
                  />
                )}
              </Field>
            </div>
          </>
        )}
      </form>
    </Modal>
  )
}

function DeleteDialog({ tx, onClose }: { tx: Transaction; onClose: () => void }) {
  const toast = useToast()
  const [scope, setScope] = useState<'ONE' | 'FOLLOWING'>('ONE')
  const mutation = useFinanceMutation(() => api.delete(`/api/transactions/${tx.id}?scope=${scope}`))
  return (
    <ConfirmDialog
      open
      danger
      title="Excluir lançamento"
      confirmLabel="Excluir"
      loading={mutation.isPending}
      onClose={onClose}
      onConfirm={() =>
        mutation.mutate(undefined, {
          onSuccess: () => {
            toast('Lançamento excluído.')
            onClose()
          },
          onError: (e) => toast(e.message, 'danger'),
        })
      }
    >
      <p>
        Excluir <strong className="text-ink">{tx.description}</strong>? Isso não pode ser desfeito.
      </p>
      {tx.seriesId && (
        <fieldset className="mt-4 flex flex-col gap-2 text-ink">
          <legend className="mb-1 text-sm font-medium">Este lançamento se repete. Excluir:</legend>
          <label className="flex min-h-11 cursor-pointer items-center gap-3">
            <input
              type="radio"
              name="escopo-exclusao"
              className="size-5 accent-[var(--c-brand)]"
              checked={scope === 'ONE'}
              onChange={() => setScope('ONE')}
            />
            Só este
          </label>
          <label className="flex min-h-11 cursor-pointer items-center gap-3">
            <input
              type="radio"
              name="escopo-exclusao"
              className="size-5 accent-[var(--c-brand)]"
              checked={scope === 'FOLLOWING'}
              onChange={() => setScope('FOLLOWING')}
            />
            Este e os próximos
          </label>
        </fieldset>
      )}
    </ConfirmDialog>
  )
}
