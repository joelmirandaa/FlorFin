import { Archive, ArchiveRestore, ArrowDownLeft, Banknote, Landmark, Pencil, PiggyBank, Plus, Trash2, Wallet } from 'lucide-react'
import { useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router'

import { ConfirmDialog, Modal } from '../components/Modal'
import { useToast } from '../components/Toast'
import {
  Badge,
  Button,
  EmptyState,
  ErrorState,
  Field,
  IconButton,
  Input,
  Money,
  MoneyInput,
  PageHeader,
  Select,
  Skeleton,
} from '../components/ui'
import { api, ApiError } from '../lib/api'
import { moneyInput, parseMoneyInput, shortDate, today } from '../lib/format'
import { accountTypeLabel, incomeSchedule } from '../lib/labels'
import { useAccounts, useFinanceMutation } from '../lib/queries'
import type { Account, AccountType, Frequency } from '../lib/types'

const typeIcon: Record<AccountType, typeof Landmark> = {
  CORRENTE: Landmark,
  POUPANCA: PiggyBank,
  DINHEIRO: Banknote,
  OUTRA: Wallet,
}

export default function AccountsPage() {
  const accounts = useAccounts()
  const toast = useToast()
  const [params, setParams] = useSearchParams()
  const [editing, setEditing] = useState<Account | null>(null)
  const [deleting, setDeleting] = useState<Account | null>(null)
  const formOpen = params.get('nova') === '1' || editing !== null

  const archive = useFinanceMutation((account: Account) =>
    api.post(`/api/accounts/${account.id}/${account.archived ? 'unarchive' : 'archive'}`),
  )
  const remove = useFinanceMutation((account: Account) => api.delete(`/api/accounts/${account.id}`))

  const list = accounts.data ?? []
  const active = list.filter((a) => !a.archived)
  const archived = list.filter((a) => a.archived)
  const total = active.reduce((sum, a) => sum + a.balance, 0)

  function closeForm() {
    setEditing(null)
    if (params.has('nova')) {
      setParams({}, { replace: true })
    }
  }

  function renderAccount(account: Account) {
    const Icon = typeIcon[account.type]
    return (
      <li key={account.id} className="flex flex-col gap-4 rounded-cartao border border-line bg-surface p-5 shadow-card">
        <div className="flex items-start gap-3">
          <span className="inline-flex size-11 shrink-0 items-center justify-center rounded-full bg-selected text-accent">
            <Icon className="size-5" aria-hidden="true" />
          </span>
          <div className="min-w-0 flex-1">
            <h3 className="truncate text-lg font-semibold">{account.name}</h3>
            <p className="text-sm text-ink-2">
              {account.institution ? `${account.institution} · ` : ''}
              {accountTypeLabel[account.type]}
            </p>
          </div>
          {account.archived && <Badge tone="neutral">Arquivada</Badge>}
        </div>
        <div>
          <p className="text-sm text-ink-2">Saldo calculado</p>
          <p className="text-2xl font-semibold">
            <Money value={account.balance} />
          </p>
          <p className="mt-1 text-xs text-ink-2">
            Saldo informado: <Money value={account.initialBalance} /> em {shortDate(account.balanceDate)}
          </p>
        </div>
        {(account.recurringIncome || account.expectedIncome > 0) && (
          <div className="flex items-start gap-2 rounded-botao bg-section px-3 py-2 text-sm">
            <ArrowDownLeft className="mt-0.5 size-4 shrink-0 text-success" aria-hidden="true" />
            <div className="min-w-0">
              {account.recurringIncome && (
                <p>
                  {account.recurringIncome.description}: <Money value={account.recurringIncome.amount} className="font-semibold" />{' '}
                  {incomeSchedule(account.recurringIncome.frequency, account.recurringIncome.firstDate)}
                </p>
              )}
              {account.expectedIncome > 0 && (
                <p className="text-ink-2">
                  Previsto este mês: <Money value={account.expectedIncome} kind="RECEITA" />
                  {account.nextIncomeDate && ` · próximo em ${shortDate(account.nextIncomeDate)}`}
                </p>
              )}
              <p className="text-xs text-ink-2">Entra no saldo quando você confirmar o recebimento.</p>
            </div>
          </div>
        )}
        <div className="flex flex-wrap items-center gap-1 border-t border-line pt-3">
          <Link
            to={`/lancamentos?onde=account:${account.id}`}
            className="mr-auto px-2 text-sm font-semibold text-accent hover:underline"
          >
            Ver movimentações
          </Link>
          <IconButton label={`Editar ${account.name}`} onClick={() => setEditing(account)}>
            <Pencil className="size-5" />
          </IconButton>
          <IconButton
            label={account.archived ? `Reativar ${account.name}` : `Arquivar ${account.name}`}
            onClick={() =>
              archive.mutate(account, {
                onSuccess: () => toast(account.archived ? 'Conta reativada.' : 'Conta arquivada. Ela sai do saldo total.'),
              })
            }
          >
            {account.archived ? <ArchiveRestore className="size-5" /> : <Archive className="size-5" />}
          </IconButton>
          <IconButton label={`Excluir ${account.name}`} onClick={() => setDeleting(account)}>
            <Trash2 className="size-5" />
          </IconButton>
        </div>
      </li>
    )
  }

  return (
    <div>
      <PageHeader
        title="Contas"
        description={
          active.length > 0 ? (
            <>
              Saldo total: <Money value={total} className="font-semibold text-ink" />
            </>
          ) : (
            'Bancos, poupança e dinheiro em espécie.'
          )
        }
        actions={
          <Button icon={<Plus className="size-5" />} onClick={() => setParams({ nova: '1' })}>
            Nova conta
          </Button>
        }
      />

      {accounts.isPending && (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {Array.from({ length: 3 }, (_, i) => (
            <Skeleton key={i} className="h-56 rounded-cartao" />
          ))}
        </div>
      )}
      {accounts.isError && <ErrorState error={accounts.error} onRetry={() => accounts.refetch()} />}
      {accounts.isSuccess && list.length === 0 && (
        <EmptyState
          title="Nenhuma conta cadastrada"
          description="Cadastre o banco, a poupança ou o dinheiro que você tem hoje, com o saldo atual. Na FlorFin, os bancos são só referência: não há conexão com eles."
          action={
            <Button icon={<Plus className="size-5" />} onClick={() => setParams({ nova: '1' })}>
              Cadastrar conta
            </Button>
          }
        />
      )}
      {active.length > 0 && <ul className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">{active.map(renderAccount)}</ul>}
      {archived.length > 0 && (
        <section className="mt-10">
          <h2 className="mb-4 text-lg font-semibold text-ink-2">Arquivadas</h2>
          <ul className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">{archived.map(renderAccount)}</ul>
        </section>
      )}

      {formOpen && <AccountForm key={editing?.id ?? 'nova'} account={editing} onClose={closeForm} />}
      {deleting && deleting.hasMovements && (
        <ConfirmDialog
          open
          title="Esta conta não pode ser excluída"
          confirmLabel={deleting.archived ? 'Entendi' : 'Arquivar conta'}
          loading={archive.isPending}
          onClose={() => setDeleting(null)}
          onConfirm={() => {
            if (deleting.archived) {
              setDeleting(null)
              return
            }
            archive.mutate(deleting, {
              onSuccess: () => {
                toast('Conta arquivada. Ela sai do saldo total, e o histórico fica guardado.')
                setDeleting(null)
              },
              onError: (e) => toast(e.message, 'danger'),
            })
          }}
        >
          <strong className="text-ink">{deleting.name}</strong> já tem pagamentos ou recebimentos registrados. Excluir
          apagaria o histórico e deixaria os saldos incoerentes. Se você não usa mais esta conta, arquive: ela sai do
          saldo total e das opções de pagamento, e o histórico continua.
        </ConfirmDialog>
      )}
      {deleting && !deleting.hasMovements && (
        <ConfirmDialog
          open
          danger
          title="Excluir conta"
          confirmLabel="Excluir"
          loading={remove.isPending}
          onClose={() => setDeleting(null)}
          onConfirm={() =>
            remove.mutate(deleting, {
              onSuccess: () => {
                toast('Conta excluída.')
                setDeleting(null)
              },
              onError: (e) => toast(e.message, 'danger'),
            })
          }
        >
          Excluir <strong className="text-ink">{deleting.name}</strong>?
          {deleting.recurringIncome && ' Os recebimentos previstos dela também saem.'} Despesas pendentes ligadas a ela
          continuam, mas ficam sem conta.
        </ConfirmDialog>
      )}
    </div>
  )
}

const incomeFrequencies: { value: Frequency; label: string }[] = [
  { value: 'MENSAL', label: 'Mensal' },
  { value: 'QUINZENAL', label: 'Quinzenal (a cada 2 semanas)' },
  { value: 'SEMANAL', label: 'Semanal' },
]

function AccountForm({ account, onClose }: { account: Account | null; onClose: () => void }) {
  const toast = useToast()
  const income = account?.recurringIncome
  const [name, setName] = useState(account?.name ?? '')
  const [institution, setInstitution] = useState(account?.institution ?? '')
  const [type, setType] = useState<AccountType>(account?.type ?? 'CORRENTE')
  const [balance, setBalance] = useState(moneyInput(account?.initialBalance))
  const [balanceDate, setBalanceDate] = useState(account?.balanceDate ?? today())
  // Recebimento: na criação pode ser avulso ou regular; na edição, só o regular é configurado aqui.
  const [hasIncome, setHasIncome] = useState(Boolean(income))
  const [incomeDescription, setIncomeDescription] = useState(income?.description ?? '')
  const [incomeAmount, setIncomeAmount] = useState(moneyInput(income?.amount))
  const [incomeDate, setIncomeDate] = useState(income?.firstDate ?? today())
  const [recurring, setRecurring] = useState(account ? true : Boolean(income))
  const [frequency, setFrequency] = useState<Frequency>(income?.frequency ?? 'MENSAL')
  const [errors, setErrors] = useState<Record<string, string>>({})
  const mutation = useFinanceMutation((body: unknown) =>
    account ? api.put(`/api/accounts/${account.id}`, body) : api.post('/api/accounts', body),
  )
  const stoppingIncome = Boolean(income) && !hasIncome

  function submit(event: FormEvent) {
    event.preventDefault()
    const value = parseMoneyInput(balance)
    const incomeValue = parseMoneyInput(incomeAmount)
    const next: Record<string, string> = {}
    if (!name.trim()) next.name = 'Informe o nome.'
    if (value === null) next.initialBalance = 'Informe o saldo (pode ser 0).'
    if (hasIncome) {
      if (incomeValue === null || incomeValue <= 0) next.incomeAmount = 'Informe o valor do recebimento.'
      if (!incomeDate) next.incomeDate = 'Informe a data do recebimento.'
      else if (!income && incomeDate < balanceDate) {
        next.incomeDate = 'Use uma data a partir da data do saldo: o que entrou antes já está nele.'
      }
    }
    setErrors(next)
    if (Object.keys(next).length) return
    mutation.mutate(
      {
        name,
        institution,
        type,
        initialBalance: value,
        balanceDate,
        income: hasIncome
          ? {
              description: incomeDescription.trim() || null,
              amount: incomeValue,
              date: incomeDate,
              recurring: account ? true : recurring,
              frequency: account || recurring ? frequency : null,
            }
          : null,
      },
      {
        onSuccess: () => {
          toast(
            stoppingIncome
              ? 'Conta atualizada. Os recebimentos previstos foram removidos; os já recebidos continuam.'
              : hasIncome && !account
                ? 'Conta cadastrada. O recebimento aparece como previsto e entra no saldo quando você confirmar.'
                : account
                  ? 'Conta atualizada.'
                  : 'Conta cadastrada.',
          )
          onClose()
        },
        onError: (e) => e instanceof ApiError && setErrors({ ...e.fields, form: e.message }),
      },
    )
  }

  const incomeDay = incomeDate ? Number(incomeDate.slice(8, 10)) : null

  return (
    <Modal
      open
      title={account ? 'Editar conta' : 'Nova conta'}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>
            Cancelar
          </Button>
          <Button type="submit" form="form-conta" loading={mutation.isPending} loadingText="Salvando…">
            Salvar
          </Button>
        </>
      }
    >
      <form id="form-conta" onSubmit={submit} noValidate className="flex flex-col gap-5">
        {errors.form && (
          <p role="alert" className="rounded-botao bg-danger-bg px-4 py-3 text-sm font-medium text-danger">
            {errors.form}
          </p>
        )}
        <Field label="Nome da conta" error={errors.name}>
          {(id, d) => (
            <Input
              id={id}
              aria-describedby={d}
              aria-invalid={Boolean(errors.name)}
              placeholder="Ex.: Salário Tecban"
              value={name}
              maxLength={80}
              onChange={(e) => setName(e.target.value)}
            />
          )}
        </Field>
        <div className="grid gap-5 md:grid-cols-2">
          <Field label="Banco" optional>
            {(id) => (
              <Input
                id={id}
                placeholder="Ex.: Banco do Brasil"
                value={institution}
                maxLength={80}
                onChange={(e) => setInstitution(e.target.value)}
              />
            )}
          </Field>
          <Field label="Tipo de conta">
            {(id) => (
              <Select id={id} value={type} onChange={(e) => setType(e.target.value as AccountType)}>
                {(Object.keys(accountTypeLabel) as AccountType[]).map((value) => (
                  <option key={value} value={value}>
                    {accountTypeLabel[value]}
                  </option>
                ))}
              </Select>
            )}
          </Field>
        </div>
        <div className="grid gap-5 md:grid-cols-2">
          <Field label="Saldo atual" error={errors.initialBalance} help="Quanto tem hoje na conta. Confira no app do banco.">
            {(id, d) => (
              <MoneyInput
                id={id}
                aria-describedby={d}
                aria-invalid={Boolean(errors.initialBalance)}
                placeholder="0,00"
                value={balance}
                onChange={(e) => setBalance(e.target.value)}
              />
            )}
          </Field>
          <Field label="Data desse saldo" help="Pagamentos e recebimentos a partir dessa data mexem no saldo.">
            {(id, d) => (
              <Input id={id} type="date" aria-describedby={d} value={balanceDate} onChange={(e) => setBalanceDate(e.target.value)} />
            )}
          </Field>
        </div>

        <fieldset className="flex flex-col gap-4 rounded-cartao border border-line p-4">
          <legend className="px-1 text-sm font-semibold">Recebimento nesta conta</legend>
          <label className="flex min-h-11 cursor-pointer items-center gap-3">
            <input
              type="checkbox"
              className="size-5 accent-[var(--c-brand)]"
              checked={hasIncome}
              onChange={(e) => setHasIncome(e.target.checked)}
            />
            <span>{account ? 'Valor recebido regularmente' : 'Esta conta recebe um valor (ex.: salário)'}</span>
          </label>
          {stoppingIncome && (
            <p className="text-sm text-ink-2">
              Ao salvar, os recebimentos ainda previstos saem. Os que você já confirmou continuam no histórico.
            </p>
          )}
          {hasIncome && (
            <>
              <Field label="Descrição" optional>
                {(id) => (
                  <Input
                    id={id}
                    placeholder="Ex.: Salário"
                    value={incomeDescription}
                    maxLength={120}
                    onChange={(e) => setIncomeDescription(e.target.value)}
                  />
                )}
              </Field>
              <div className="grid gap-5 md:grid-cols-2">
                <Field label="Valor do recebimento" error={errors.incomeAmount}>
                  {(id, d) => (
                    <MoneyInput
                      id={id}
                      aria-describedby={d}
                      aria-invalid={Boolean(errors.incomeAmount)}
                      placeholder="0,00"
                      value={incomeAmount}
                      onChange={(e) => setIncomeAmount(e.target.value)}
                    />
                  )}
                </Field>
                <Field
                  label={recurring || account ? 'Próximo recebimento' : 'Data do recebimento'}
                  error={errors.incomeDate}
                  help={
                    (recurring || account) && frequency === 'MENSAL' && incomeDay ? `Repete todo dia ${incomeDay}.` : undefined
                  }
                >
                  {(id, d) => (
                    <Input
                      id={id}
                      type="date"
                      aria-describedby={d}
                      aria-invalid={Boolean(errors.incomeDate)}
                      value={incomeDate}
                      onChange={(e) => setIncomeDate(e.target.value)}
                    />
                  )}
                </Field>
              </div>
              {!account && (
                <label className="flex min-h-11 cursor-pointer items-center gap-3">
                  <input
                    type="checkbox"
                    className="size-5 accent-[var(--c-brand)]"
                    checked={recurring}
                    onChange={(e) => setRecurring(e.target.checked)}
                  />
                  <span>Valor recebido regularmente</span>
                </label>
              )}
              {(recurring || account) && (
                <Field label="Frequência">
                  {(id) => (
                    <Select id={id} value={frequency} onChange={(e) => setFrequency(e.target.value as Frequency)}>
                      {incomeFrequencies.map((option) => (
                        <option key={option.value} value={option.value}>
                          {option.label}
                        </option>
                      ))}
                    </Select>
                  )}
                </Field>
              )}
              <p className="text-sm text-ink-2">
                O valor aparece como receita prevista e só entra no saldo quando você confirmar que recebeu.
                {account && ' Mudanças valem para os próximos recebimentos; os já confirmados não mudam.'}
              </p>
            </>
          )}
          {account && !hasIncome && !income && (
            <p className="text-sm text-ink-2">Para um recebimento avulso, use Nova receita.</p>
          )}
        </fieldset>
      </form>
    </Modal>
  )
}
