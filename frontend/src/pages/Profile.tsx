import { Pencil, Plus, Trash2 } from 'lucide-react'
import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router'
import { useMutation, useQueryClient } from '@tanstack/react-query'

import { ConfirmDialog, Modal } from '../components/Modal'
import { useToast } from '../components/Toast'
import { Button, Field, IconButton, Input, PageHeader, Panel, Select, Tabs } from '../components/ui'
import { useOpenTutorial } from '../features/Onboarding'
import { api, ApiError } from '../lib/api'
import { usePrefs, type Theme } from '../lib/prefs'
import { keys, useCategories, useMe } from '../lib/queries'
import type { Category, Kind, Me } from '../lib/types'

export default function ProfilePage() {
  return (
    <div className="flex max-w-3xl flex-col gap-6">
      <PageHeader title="Perfil e configurações" />
      <PersonalData />
      <Preferences />
      <Categories />
      <ChangePassword />
      <DangerZone />
    </div>
  )
}

function PersonalData() {
  const me = useMe()
  const client = useQueryClient()
  const toast = useToast()
  const [name, setName] = useState(me.data?.name ?? '')
  const mutation = useMutation({
    mutationFn: () => api.patch<Me>('/api/auth/me', { name }),
    onSuccess: (data) => {
      client.setQueryData(keys.me, data)
      toast('Nome atualizado.')
    },
  })
  return (
    <Panel>
      <h2 className="mb-4 text-lg font-semibold">Dados pessoais</h2>
      <form
        className="flex flex-col gap-5"
        onSubmit={(e) => {
          e.preventDefault()
          if (name.trim()) mutation.mutate()
        }}
      >
        <Field label="Nome" error={mutation.error?.message}>
          {(id, d) => <Input id={id} aria-describedby={d} value={name} maxLength={120} onChange={(e) => setName(e.target.value)} />}
        </Field>
        <Field label="E-mail">
          {(id) => <Input id={id} value={me.data?.email ?? ''} disabled />}
        </Field>
        <div>
          <Button type="submit" loading={mutation.isPending} loadingText="Salvando…">
            Salvar
          </Button>
        </div>
      </form>
    </Panel>
  )
}

function Preferences() {
  const { theme, setTheme, hideValuesDefault, setHideValuesDefault } = usePrefs()
  const openTutorial = useOpenTutorial()
  return (
    <Panel>
      <h2 className="mb-4 text-lg font-semibold">Preferências</h2>
      <div className="flex flex-col gap-5">
        <Field label="Tema">
          {(id) => (
            <Select id={id} value={theme} onChange={(e) => setTheme(e.target.value as Theme)} className="max-w-xs">
              <option value="auto">Automático (igual ao aparelho)</option>
              <option value="claro">Claro</option>
              <option value="escuro">Escuro</option>
            </Select>
          )}
        </Field>
        <label className="flex min-h-11 cursor-pointer items-center gap-3">
          <input
            type="checkbox"
            className="size-5 accent-[var(--c-brand)]"
            checked={hideValuesDefault}
            onChange={(e) => setHideValuesDefault(e.target.checked)}
          />
          Ocultar valores ao abrir o app
        </label>
        <div>
          <Button variant="secondary" onClick={openTutorial}>
            Ver o tutorial de novo
          </Button>
        </div>
      </div>
    </Panel>
  )
}

function Categories() {
  const categories = useCategories()
  const client = useQueryClient()
  const toast = useToast()
  const [kind, setKind] = useState<Kind>('DESPESA')
  const [editing, setEditing] = useState<Category | 'nova' | null>(null)
  const [deleting, setDeleting] = useState<Category | null>(null)
  const remove = useMutation({
    mutationFn: (category: Category) => api.delete(`/api/categories/${category.id}`),
    onSuccess: () => {
      client.invalidateQueries()
      toast('Categoria excluída.')
      setDeleting(null)
    },
  })
  const list = (categories.data ?? []).filter((c) => c.kind === kind)

  return (
    <Panel>
      <div className="mb-2 flex items-center justify-between gap-4">
        <h2 className="text-lg font-semibold">Categorias</h2>
        <Button variant="secondary" size="compact" icon={<Plus className="size-4" />} onClick={() => setEditing('nova')}>
          Nova categoria
        </Button>
      </div>
      <Tabs
        label="Tipo de categoria"
        value={kind}
        onChange={setKind}
        options={[
          { value: 'DESPESA', label: 'Despesas' },
          { value: 'RECEITA', label: 'Receitas' },
        ]}
      />
      <ul className="mt-2 divide-y divide-line">
        {list.map((category) => (
          <li key={category.id} className="flex items-center gap-2 py-1.5">
            <span className="flex-1">{category.name}</span>
            <IconButton label={`Renomear ${category.name}`} onClick={() => setEditing(category)}>
              <Pencil className="size-4" />
            </IconButton>
            <IconButton label={`Excluir ${category.name}`} onClick={() => setDeleting(category)}>
              <Trash2 className="size-4" />
            </IconButton>
          </li>
        ))}
      </ul>
      {editing && (
        <CategoryForm
          category={editing === 'nova' ? null : editing}
          kind={kind}
          onClose={() => setEditing(null)}
        />
      )}
      {deleting && (
        <ConfirmDialog
          open
          danger
          title="Excluir categoria"
          confirmLabel="Excluir"
          loading={remove.isPending}
          onClose={() => setDeleting(null)}
          onConfirm={() => remove.mutate(deleting)}
        >
          Excluir <strong className="text-ink">{deleting.name}</strong>? Os lançamentos dessa categoria ficam sem
          categoria.
        </ConfirmDialog>
      )}
    </Panel>
  )
}

function CategoryForm({ category, kind, onClose }: { category: Category | null; kind: Kind; onClose: () => void }) {
  const client = useQueryClient()
  const toast = useToast()
  const [name, setName] = useState(category?.name ?? '')
  const [error, setError] = useState<string | null>(null)
  const mutation = useMutation({
    mutationFn: () =>
      category
        ? api.put(`/api/categories/${category.id}`, { name })
        : api.post('/api/categories', { name, kind }),
    onSuccess: () => {
      client.invalidateQueries({ queryKey: keys.categories })
      toast(category ? 'Categoria renomeada.' : 'Categoria criada.')
      onClose()
    },
    onError: (e) => setError(e.message),
  })
  return (
    <Modal
      open
      title={category ? 'Renomear categoria' : kind === 'RECEITA' ? 'Nova categoria de receita' : 'Nova categoria de despesa'}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose}>
            Cancelar
          </Button>
          <Button type="submit" form="form-categoria" loading={mutation.isPending}>
            Salvar
          </Button>
        </>
      }
    >
      <form
        id="form-categoria"
        onSubmit={(e) => {
          e.preventDefault()
          if (!name.trim()) {
            setError('Informe o nome.')
            return
          }
          mutation.mutate()
        }}
      >
        <Field label="Nome" error={error ?? undefined}>
          {(id, d) => (
            <Input id={id} aria-describedby={d} aria-invalid={Boolean(error)} value={name} maxLength={60} onChange={(e) => setName(e.target.value)} />
          )}
        </Field>
      </form>
    </Modal>
  )
}

function ChangePassword() {
  const toast = useToast()
  const [current, setCurrent] = useState('')
  const [next, setNext] = useState('')
  const [error, setError] = useState<string | null>(null)
  const mutation = useMutation({
    mutationFn: () => api.post('/api/auth/me/password', { currentPassword: current, newPassword: next }),
    onSuccess: () => {
      toast('Senha alterada.')
      setCurrent('')
      setNext('')
    },
    onError: (e) => setError(e.message),
  })

  function submit(event: FormEvent) {
    event.preventDefault()
    setError(null)
    if (next.length < 8) {
      setError('A nova senha precisa ter pelo menos 8 caracteres.')
      return
    }
    mutation.mutate()
  }

  return (
    <Panel>
      <h2 className="mb-4 text-lg font-semibold">Alterar senha</h2>
      <form onSubmit={submit} noValidate className="flex flex-col gap-5">
        {error && (
          <p role="alert" className="rounded-botao bg-danger-bg px-4 py-3 text-sm font-medium text-danger">
            {error}
          </p>
        )}
        <div className="grid gap-5 md:grid-cols-2">
          <Field label="Senha atual">
            {(id) => <Input id={id} type="password" autoComplete="current-password" value={current} onChange={(e) => setCurrent(e.target.value)} />}
          </Field>
          <Field label="Nova senha" help="Pelo menos 8 caracteres.">
            {(id, d) => <Input id={id} type="password" autoComplete="new-password" aria-describedby={d} value={next} onChange={(e) => setNext(e.target.value)} />}
          </Field>
        </div>
        <div>
          <Button type="submit" variant="secondary" loading={mutation.isPending}>
            Alterar senha
          </Button>
        </div>
      </form>
    </Panel>
  )
}

function DangerZone() {
  const navigate = useNavigate()
  const client = useQueryClient()
  const [open, setOpen] = useState(false)
  const [confirm, setConfirm] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const mutation = useMutation({
    mutationFn: () => api.delete('/api/auth/me', { password }),
    onSuccess: () => {
      client.clear()
      navigate('/entrar', { replace: true })
    },
    onError: (e) => setError(e instanceof ApiError ? e.message : 'Não foi possível excluir.'),
  })

  return (
    <Panel className="border-danger/40">
      <h2 className="text-lg font-semibold">Excluir conta</h2>
      <p className="mt-1 mb-4 text-ink-2">
        Apaga sua conta e todos os seus dados financeiros: carteiras, cartões, lançamentos, parcelamentos e faturas.
      </p>
      <Button variant="danger" onClick={() => setOpen(true)}>
        Excluir minha conta
      </Button>
      <ConfirmDialog
        open={open}
        danger
        title="Excluir conta"
        confirmLabel="Excluir para sempre"
        loading={mutation.isPending}
        onClose={() => setOpen(false)}
        onConfirm={() => {
          if (confirm !== 'EXCLUIR') {
            setError('Digite EXCLUIR para confirmar.')
            return
          }
          mutation.mutate()
        }}
      >
        <div className="flex flex-col gap-4 text-ink">
          <p className="text-ink-2">
            Todos os seus dados serão apagados agora, sem possibilidade de recuperação (LGPD: direito à eliminação).
          </p>
          {error && (
            <p role="alert" className="rounded-botao bg-danger-bg px-4 py-3 text-sm font-medium text-danger">
              {error}
            </p>
          )}
          <Field label='Digite "EXCLUIR" para confirmar'>
            {(id) => <Input id={id} value={confirm} onChange={(e) => setConfirm(e.target.value)} autoComplete="off" />}
          </Field>
          <Field label="Sua senha">
            {(id) => <Input id={id} type="password" value={password} onChange={(e) => setPassword(e.target.value)} />}
          </Field>
        </div>
      </ConfirmDialog>
    </Panel>
  )
}
