import { createContext, useContext, useState, type FormEvent, type ReactNode } from 'react'

import { Modal } from '../components/Modal'
import { useToast } from '../components/Toast'
import { Button, Field, Input, MoneyInput, Select, Tabs } from '../components/ui'
import { api, ApiError } from '../lib/api'
import { moneyInput, parseMoneyInput, today } from '../lib/format'
import { frequencyLabel } from '../lib/labels'
import { useAccounts, useCards, useCategories, useFinanceMutation } from '../lib/queries'
import type { Frequency, Kind, Transaction } from '../lib/types'

type Scope = 'ONE' | 'FOLLOWING'

interface OpenOptions {
  kind?: Kind
  editing?: Transaction
  /** Pré-seleciona a forma de pagamento: "account:<id>" ou "card:<id>". */
  paymentMethod?: string
}

const FormContext = createContext<(options?: OpenOptions) => void>(() => {})

/** Abre o formulário de lançamento de qualquer tela: useTransactionForm()({ kind: 'DESPESA' }). */
export function useTransactionForm() {
  return useContext(FormContext)
}

export function TransactionFormProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<{ open: boolean; options: OpenOptions; key: number }>({
    open: false,
    options: {},
    key: 0,
  })
  return (
    <FormContext.Provider value={(options = {}) => setState((s) => ({ open: true, options, key: s.key + 1 }))}>
      {children}
      {state.open && (
        <TransactionForm
          key={state.key}
          options={state.options}
          onClose={() => setState((s) => ({ ...s, open: false }))}
        />
      )}
    </FormContext.Provider>
  )
}

function TransactionForm({ options, onClose }: { options: OpenOptions; onClose: () => void }) {
  const editing = options.editing
  const toast = useToast()
  const categories = useCategories()
  const accounts = useAccounts()
  const cards = useCards()

  const activeAccounts = (accounts.data ?? []).filter((a) => !a.archived)
  const activeCards = (cards.data ?? []).filter((c) => !c.archived)

  const [kind, setKind] = useState<Kind>(editing?.kind ?? options.kind ?? 'DESPESA')
  const [description, setDescription] = useState(editing?.description ?? '')
  const [amount, setAmount] = useState(moneyInput(editing?.amount))
  const [date, setDate] = useState(editing?.date ?? today())
  const [categoryId, setCategoryId] = useState(editing?.categoryId ?? '')
  const [paymentMethod, setPaymentMethod] = useState<string>(
    editing?.cardId
      ? `card:${editing.cardId}`
      : editing?.accountId
        ? `account:${editing.accountId}`
        : (options.paymentMethod ?? ''),
  )
  const [frequency, setFrequency] = useState<Frequency>('UNICA')
  const [settled, setSettled] = useState(false)
  const [scope, setScope] = useState<Scope>('ONE')
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [formError, setFormError] = useState<string | null>(null)

  const isCard = paymentMethod.startsWith('card:')
  const isInstallment = Boolean(editing?.installmentPlanId)
  const kindCategories = (categories.data ?? []).filter((c) => c.kind === kind)

  const mutation = useFinanceMutation<Record<string, unknown>, unknown>((body) =>
    editing
      ? api.put<Transaction>(`/api/transactions/${editing.id}?scope=${scope}`, body)
      : api.post<Transaction[]>('/api/transactions', body),
  )

  function submit(event: FormEvent) {
    event.preventDefault()
    const value = parseMoneyInput(amount)
    const nextErrors: Record<string, string> = {}
    if (!description.trim()) {
      nextErrors.description = 'Informe a descrição.'
    }
    if (value === null || value <= 0) {
      nextErrors.amount = 'Informe um valor maior que zero.'
    }
    if (!date) {
      nextErrors.date = 'Informe a data.'
    }
    if (settled && !paymentMethod.startsWith('account:')) {
      nextErrors.paymentMethod = 'Escolha a conta em que o valor entrou ou saiu.'
    }
    setErrors(nextErrors)
    if (Object.keys(nextErrors).length > 0) {
      return
    }
    setFormError(null)
    const [type, id] = paymentMethod.split(':')
    mutation.mutate(
      {
        kind,
        description: description.trim(),
        amount: value,
        date,
        categoryId: categoryId || null,
        accountId: type === 'account' ? id : null,
        cardId: type === 'card' ? id : null,
        frequency,
        settled,
        settledDate: settled ? date : null,
      },
      {
        onSuccess: () => {
          toast(
            editing
              ? 'Lançamento atualizado. Seu saldo projetado já foi recalculado.'
              : kind === 'RECEITA'
                ? 'Receita salva. Seu saldo projetado já foi atualizado.'
                : 'Despesa salva. Seu saldo projetado já foi atualizado.',
          )
          onClose()
        },
        onError: (error) => {
          if (error instanceof ApiError) {
            setErrors(error.fields)
            setFormError(error.message)
          }
        },
      },
    )
  }

  const title = editing
    ? 'Editar lançamento'
    : kind === 'RECEITA'
      ? 'Nova receita'
      : 'Nova despesa'

  return (
    <Modal
      open
      title={title}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>
            Cancelar
          </Button>
          <Button type="submit" form="form-lancamento" loading={mutation.isPending} loadingText="Salvando…">
            Salvar
          </Button>
        </>
      }
    >
      <form id="form-lancamento" onSubmit={submit} noValidate className="flex flex-col gap-5">
        {!editing && (
          <Tabs
            label="Tipo de lançamento"
            value={kind}
            onChange={(value) => {
              setKind(value)
              setCategoryId('')
              if (value === 'RECEITA' && isCard) {
                setPaymentMethod('')
              }
            }}
            options={[
              { value: 'DESPESA', label: 'Despesa' },
              { value: 'RECEITA', label: 'Receita' },
            ]}
          />
        )}

        {formError && (
          <p role="alert" className="rounded-botao bg-danger-bg px-4 py-3 text-sm font-medium text-danger">
            {formError}
          </p>
        )}

        <Field label="Descrição" error={errors.description}>
          {(id, describedBy) => (
            <Input
              id={id}
              aria-describedby={describedBy}
              aria-invalid={Boolean(errors.description)}
              value={description}
              maxLength={120}
              placeholder={kind === 'RECEITA' ? 'Ex.: Salário' : 'Ex.: Conta de energia'}
              onChange={(e) => setDescription(e.target.value)}
            />
          )}
        </Field>

        <div className="grid gap-5 md:grid-cols-2">
          <Field label="Valor" error={errors.amount}>
            {(id, describedBy) => (
              <MoneyInput
                id={id}
                aria-describedby={describedBy}
                aria-invalid={Boolean(errors.amount)}
                value={amount}
                placeholder="0,00"
                onChange={(e) => setAmount(e.target.value)}
                onBlur={() => {
                  const parsed = parseMoneyInput(amount)
                  if (parsed !== null) {
                    setAmount(moneyInput(parsed))
                  }
                }}
              />
            )}
          </Field>
          <Field
            label={isCard ? 'Data da compra' : kind === 'RECEITA' ? 'Data prevista' : 'Vencimento'}
            error={errors.date}
          >
            {(id, describedBy) => (
              <Input
                id={id}
                type="date"
                aria-describedby={describedBy}
                aria-invalid={Boolean(errors.date)}
                value={date}
                onChange={(e) => setDate(e.target.value)}
              />
            )}
          </Field>
        </div>

        <Field label="Categoria" optional error={errors.categoryId}>
          {(id, describedBy) => (
            <Select
              id={id}
              aria-describedby={describedBy}
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
            >
              <option value="">Sem categoria</option>
              {kindCategories.map((category) => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </Select>
          )}
        </Field>

        <Field
          label={kind === 'RECEITA' ? 'Conta de destino' : 'Forma de pagamento'}
          optional={!settled}
          error={errors.paymentMethod ?? errors.accountId ?? errors.cardId}
          help={
            isCard
              ? 'Compras no cartão entram na fatura e só saem da conta quando a fatura for paga.'
              : activeAccounts.length === 0
                ? 'Cadastre uma conta em Contas para registrar onde o dinheiro entra e sai.'
                : undefined
          }
        >
          {(id, describedBy) => (
            <Select
              id={id}
              aria-describedby={describedBy}
              aria-invalid={Boolean(errors.paymentMethod)}
              value={paymentMethod}
              disabled={isInstallment}
              onChange={(e) => {
                setPaymentMethod(e.target.value)
                if (e.target.value.startsWith('card:')) {
                  setSettled(false)
                }
              }}
            >
              <option value="">Definir depois</option>
              {activeAccounts.length > 0 && (
                <optgroup label="Contas">
                  {activeAccounts.map((account) => (
                    <option key={account.id} value={`account:${account.id}`}>
                      {account.name}
                    </option>
                  ))}
                </optgroup>
              )}
              {kind === 'DESPESA' && activeCards.length > 0 && (
                <optgroup label="Cartões de crédito">
                  {activeCards.map((card) => (
                    <option key={card.id} value={`card:${card.id}`}>
                      {card.name}
                    </option>
                  ))}
                </optgroup>
              )}
            </Select>
          )}
        </Field>

        {!editing && (
          <Field label="Repetição" help={frequency !== 'UNICA' ? 'Criamos as ocorrências dos próximos 12 meses.' : undefined}>
            {(id, describedBy) => (
              <Select
                id={id}
                aria-describedby={describedBy}
                value={frequency}
                onChange={(e) => setFrequency(e.target.value as Frequency)}
              >
                {(Object.keys(frequencyLabel) as Frequency[]).map((value) => (
                  <option key={value} value={value}>
                    {frequencyLabel[value]}
                  </option>
                ))}
              </Select>
            )}
          </Field>
        )}

        {!editing && !isCard && (
          <label className="flex min-h-11 cursor-pointer items-center gap-3">
            <input
              type="checkbox"
              className="size-5 accent-[var(--c-brand)]"
              checked={settled}
              onChange={(e) => setSettled(e.target.checked)}
            />
            <span>{kind === 'RECEITA' ? 'Já recebi este valor' : 'Já paguei esta despesa'}</span>
          </label>
        )}

        {editing?.seriesId && (
          <fieldset className="flex flex-col gap-2">
            <legend className="mb-1 text-sm font-medium">Aplicar alterações em</legend>
            <label className="flex min-h-11 cursor-pointer items-center gap-3">
              <input
                type="radio"
                name="escopo"
                className="size-5 accent-[var(--c-brand)]"
                checked={scope === 'ONE'}
                onChange={() => setScope('ONE')}
              />
              Só este lançamento
            </label>
            <label className="flex min-h-11 cursor-pointer items-center gap-3">
              <input
                type="radio"
                name="escopo"
                className="size-5 accent-[var(--c-brand)]"
                checked={scope === 'FOLLOWING'}
                onChange={() => setScope('FOLLOWING')}
              />
              Este e os próximos ainda pendentes
            </label>
          </fieldset>
        )}
      </form>
    </Modal>
  )
}
