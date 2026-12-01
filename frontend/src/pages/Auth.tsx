import { Eye, EyeOff } from 'lucide-react'
import { useState, type ComponentProps, type FormEvent, type ReactNode } from 'react'
import { Link, Navigate, useLocation, useNavigate, useSearchParams } from 'react-router'
import { useQueryClient } from '@tanstack/react-query'

import { LogoEmpilhado, LogoSimbolo } from '../components/Logo'
import { Alert, Button, Field, Input } from '../components/ui'
import { api, ApiError } from '../lib/api'
import { keys, useMe } from '../lib/queries'
import type { Me } from '../lib/types'

function AuthLayout({ title, subtitle, children }: { title: string; subtitle?: string; children: ReactNode }) {
  return (
    <div className="grid min-h-dvh md:grid-cols-2">
      <div className="brilho-cobre hidden flex-col items-center justify-center gap-8 p-12 text-creme md:flex">
        <img src="/brand/a-stacked-dark-transparente.svg" alt="FlorFin" className="w-80" />
        <p className="max-w-xs text-center text-lg">O dinheiro que floresce.</p>
      </div>
      <main className="flex items-center justify-center px-6 py-10">
        <div className="w-full max-w-[420px]">
          <div className="mb-8 flex justify-center md:hidden">
            <LogoEmpilhado className="w-40" />
          </div>
          <div className="mb-6 hidden md:block">
            <LogoSimbolo className="size-14" />
          </div>
          <h1 className="text-[28px] md:text-[32px]">{title}</h1>
          {subtitle && <p className="mt-2 text-ink-2">{subtitle}</p>}
          <div className="mt-8">{children}</div>
        </div>
      </main>
    </div>
  )
}

function PasswordInput(props: ComponentProps<typeof Input>) {
  const [visible, setVisible] = useState(false)
  return (
    <div className="relative">
      <Input {...props} type={visible ? 'text' : 'password'} className="pr-12" />
      <button
        type="button"
        onClick={() => setVisible((v) => !v)}
        aria-label={visible ? 'Esconder senha' : 'Mostrar senha'}
        className="absolute top-1/2 right-1 inline-flex size-10 -translate-y-1/2 items-center justify-center rounded-botao text-ink-2 hover:text-ink"
      >
        {visible ? <EyeOff className="size-5" /> : <Eye className="size-5" />}
      </button>
    </div>
  )
}

function useAfterLogin() {
  const client = useQueryClient()
  const navigate = useNavigate()
  const location = useLocation()
  return (me: Me) => {
    client.clear()
    client.setQueryData(keys.me, me)
    const from = (location.state as { from?: string } | null)?.from
    navigate(from && from !== '/entrar' ? from : '/', { replace: true })
  }
}

export function LoginPage() {
  const me = useMe()
  const afterLogin = useAfterLogin()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  if (me.data) {
    return <Navigate to="/" replace />
  }

  async function submit(event: FormEvent) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!email.trim()) next.email = 'Informe seu e-mail.'
    if (!password) next.password = 'Informe sua senha.'
    setErrors(next)
    if (Object.keys(next).length) return
    setLoading(true)
    setError(null)
    try {
      afterLogin(await api.post<Me>('/api/auth/login', { email, password }))
    } catch (e) {
      setError(e instanceof ApiError ? e.message : 'Não foi possível entrar.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout title="Que bom te ver por aqui" subtitle="Entre para acompanhar seu dinheiro florescer.">
      <form onSubmit={submit} noValidate className="flex flex-col gap-5">
        {error && <Alert tone="danger">{error}</Alert>}
        <Field label="E-mail" error={errors.email}>
          {(id, describedBy) => (
            <Input
              id={id}
              type="email"
              autoComplete="email"
              aria-describedby={describedBy}
              aria-invalid={Boolean(errors.email)}
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          )}
        </Field>
        <Field label="Senha" error={errors.password}>
          {(id, describedBy) => (
            <PasswordInput
              id={id}
              autoComplete="current-password"
              aria-describedby={describedBy}
              aria-invalid={Boolean(errors.password)}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          )}
        </Field>
        <div className="-mt-2 text-right">
          <Link to="/esqueci-senha" className="text-sm font-medium text-accent hover:underline">
            Esqueci minha senha
          </Link>
        </div>
        <Button type="submit" full loading={loading} loadingText="Entrando…">
          Entrar
        </Button>
        <p className="text-center text-ink-2">
          Ainda não tem conta?{' '}
          <Link to="/criar-conta" className="font-semibold text-accent hover:underline">
            Criar conta
          </Link>
        </p>
      </form>
    </AuthLayout>
  )
}

export function RegisterPage() {
  const me = useMe()
  const afterLogin = useAfterLogin()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  if (me.data) {
    return <Navigate to="/" replace />
  }

  async function submit(event: FormEvent) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!name.trim()) next.name = 'Informe seu nome.'
    if (!/^\S+@\S+\.\S+$/.test(email.trim())) next.email = 'Informe um e-mail válido.'
    if (password.length < 8) next.password = 'Use pelo menos 8 caracteres.'
    setErrors(next)
    if (Object.keys(next).length) return
    setLoading(true)
    setError(null)
    try {
      afterLogin(await api.post<Me>('/api/auth/register', { name, email, password }))
    } catch (e) {
      if (e instanceof ApiError) {
        setErrors(e.fields)
        setError(e.message)
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout title="Vamos plantar a sua primeira flor" subtitle="Crie sua conta. Leva menos de um minuto.">
      <form onSubmit={submit} noValidate className="flex flex-col gap-5">
        {error && <Alert tone="danger">{error}</Alert>}
        <Field label="Nome" error={errors.name}>
          {(id, describedBy) => (
            <Input
              id={id}
              autoComplete="name"
              aria-describedby={describedBy}
              aria-invalid={Boolean(errors.name)}
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          )}
        </Field>
        <Field label="E-mail" error={errors.email}>
          {(id, describedBy) => (
            <Input
              id={id}
              type="email"
              autoComplete="email"
              aria-describedby={describedBy}
              aria-invalid={Boolean(errors.email)}
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          )}
        </Field>
        <Field label="Senha" error={errors.password} help="Use pelo menos 8 caracteres.">
          {(id, describedBy) => (
            <PasswordInput
              id={id}
              autoComplete="new-password"
              aria-describedby={describedBy}
              aria-invalid={Boolean(errors.password)}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          )}
        </Field>
        <Button type="submit" full loading={loading} loadingText="Criando conta…">
          Criar conta
        </Button>
        <p className="text-center text-ink-2">
          Já tem conta?{' '}
          <Link to="/entrar" className="font-semibold text-accent hover:underline">
            Entrar
          </Link>
        </p>
      </form>
    </AuthLayout>
  )
}

export function ForgotPasswordPage() {
  const [email, setEmail] = useState('')
  const [sent, setSent] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  async function submit(event: FormEvent) {
    event.preventDefault()
    if (!/^\S+@\S+\.\S+$/.test(email.trim())) {
      setError('Informe um e-mail válido.')
      return
    }
    setLoading(true)
    setError(null)
    try {
      await api.post('/api/auth/password/forgot', { email })
      setSent(true)
    } catch (e) {
      setError(e instanceof ApiError ? e.message : 'Não foi possível enviar.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout title="Recuperar senha" subtitle="Enviaremos um link para você criar uma nova senha.">
      {sent ? (
        <div className="flex flex-col gap-5">
          <Alert tone="success">
            Se houver uma conta com este e-mail, você vai receber um link para criar uma nova senha. Ele vale por
            30 minutos.
          </Alert>
          <Link to="/entrar" className="font-semibold text-accent hover:underline">
            Voltar para entrar
          </Link>
        </div>
      ) : (
        <form onSubmit={submit} noValidate className="flex flex-col gap-5">
          <Field label="E-mail" error={error ?? undefined}>
            {(id, describedBy) => (
              <Input
                id={id}
                type="email"
                autoComplete="email"
                aria-describedby={describedBy}
                aria-invalid={Boolean(error)}
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            )}
          </Field>
          <Button type="submit" full loading={loading} loadingText="Enviando…">
            Enviar link
          </Button>
          <Link to="/entrar" className="text-center font-semibold text-accent hover:underline">
            Voltar para entrar
          </Link>
        </form>
      )}
    </AuthLayout>
  )
}

export function ResetPasswordPage() {
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const token = params.get('token') ?? ''
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  async function submit(event: FormEvent) {
    event.preventDefault()
    if (password.length < 8) {
      setError('Use pelo menos 8 caracteres.')
      return
    }
    setLoading(true)
    setError(null)
    try {
      await api.post('/api/auth/password/reset', { token, password })
      navigate('/entrar', { replace: true, state: { reset: true } })
    } catch (e) {
      setError(e instanceof ApiError ? e.message : 'Não foi possível salvar.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthLayout title="Criar nova senha">
      {!token ? (
        <Alert tone="danger">Link inválido. Peça um novo em "Esqueci minha senha".</Alert>
      ) : (
        <form onSubmit={submit} noValidate className="flex flex-col gap-5">
          <Field label="Nova senha" error={error ?? undefined} help="Use pelo menos 8 caracteres.">
            {(id, describedBy) => (
              <PasswordInput
                id={id}
                autoComplete="new-password"
                aria-describedby={describedBy}
                aria-invalid={Boolean(error)}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            )}
          </Field>
          <Button type="submit" full loading={loading} loadingText="Salvando…">
            Salvar nova senha
          </Button>
        </form>
      )}
    </AuthLayout>
  )
}
