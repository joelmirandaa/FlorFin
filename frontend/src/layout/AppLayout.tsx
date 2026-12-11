import {
  BarChart3,
  CalendarDays,
  CreditCard,
  Eye,
  EyeOff,
  CircleHelp,
  Home,
  Layers,
  LogOut,
  Menu,
  Plus,
  ReceiptText,
  UserRound,
  Wallet,
  X,
} from 'lucide-react'
import { Suspense, useState } from 'react'
import { NavLink, Navigate, Outlet, useLocation, useNavigate } from 'react-router'
import { useQueryClient } from '@tanstack/react-query'

import { LogoHorizontal, LogoTipografico } from '../components/Logo'
import { Button, IconButton, Skeleton, cx } from '../components/ui'
import { OnboardingProvider, useOpenTutorial } from '../features/Onboarding'
import { useTransactionForm } from '../features/TransactionForm'
import { api } from '../lib/api'
import { usePrefs } from '../lib/prefs'
import { useMe } from '../lib/queries'

const NAV = [
  { to: '/', label: 'Início', icon: Home, end: true },
  { to: '/lancamentos', label: 'Lançamentos', icon: ReceiptText },
  { to: '/contas', label: 'Carteiras', icon: Wallet },
  { to: '/cartoes', label: 'Cartões', icon: CreditCard },
  { to: '/parcelamentos', label: 'Parcelamentos', icon: Layers },
  { to: '/calendario', label: 'Calendário', icon: CalendarDays },
  { to: '/relatorios', label: 'Relatórios', icon: BarChart3 },
]

/** Itens do menu "Mais" no celular: o que não cabe na barra inferior. */
const MORE_NAV = [
  { to: '/contas', label: 'Carteiras', icon: Wallet },
  { to: '/cartoes', label: 'Cartões', icon: CreditCard },
  { to: '/relatorios', label: 'Relatórios', icon: BarChart3 },
  { to: '/perfil', label: 'Perfil e configurações', icon: UserRound },
]

export function PageSkeleton() {
  return (
    <div className="flex flex-col gap-4" aria-busy="true" aria-label="Carregando">
      <Skeleton className="h-10 w-64" />
      <Skeleton className="h-40 w-full rounded-cartao" />
      <div className="grid gap-4 md:grid-cols-3">
        <Skeleton className="h-28 rounded-cartao" />
        <Skeleton className="h-28 rounded-cartao" />
        <Skeleton className="h-28 rounded-cartao" />
      </div>
    </div>
  )
}

function HideValuesButton() {
  const { hideValues, toggleHideValues } = usePrefs()
  return (
    <IconButton label={hideValues ? 'Mostrar valores' : 'Ocultar valores'} onClick={toggleHideValues}>
      {hideValues ? <EyeOff className="size-5" /> : <Eye className="size-5" />}
    </IconButton>
  )
}

function HelpButton() {
  const openTutorial = useOpenTutorial()
  return (
    <IconButton label="Ajuda: ver o tutorial" onClick={openTutorial}>
      <CircleHelp className="size-5" />
    </IconButton>
  )
}

function useLogout() {
  const client = useQueryClient()
  const navigate = useNavigate()
  return async () => {
    await api.post('/api/auth/logout').catch(() => undefined)
    client.clear()
    navigate('/entrar', { replace: true })
  }
}

export function AppLayout() {
  const me = useMe()
  const location = useLocation()
  const openForm = useTransactionForm()
  const logout = useLogout()
  const [moreOpen, setMoreOpen] = useState(false)

  if (me.isPending) {
    return (
      <div className="grid min-h-dvh place-items-center">
        <Skeleton className="h-12 w-48" />
      </div>
    )
  }
  if (me.isError) {
    return <Navigate to="/entrar" replace state={{ from: location.pathname }} />
  }

  return (
    <OnboardingProvider>
      <div className="min-h-dvh md:pl-[264px]">
        <a
          href="#conteudo"
          className="sr-only z-50 rounded-botao bg-brand px-4 py-2 text-on-brand focus:not-sr-only focus:fixed focus:top-2 focus:left-2"
        >
          Pular para o conteúdo
        </a>

        {/* Menu lateral (desktop) */}
        <aside className="fixed inset-y-0 left-0 hidden w-[264px] flex-col border-r border-line bg-surface md:flex">
          <div className="flex h-[72px] items-center px-6">
            <NavLink to="/" aria-label="FlorFin, página inicial">
              <LogoHorizontal className="h-9" />
            </NavLink>
          </div>
          <div className="px-4 pb-4">
            <Button full icon={<Plus className="size-5" />} onClick={() => openForm()}>
              Adicionar
            </Button>
          </div>
          <nav aria-label="Principal" className="flex-1 overflow-y-auto px-3">
            <ul className="flex flex-col gap-0.5">
              {NAV.map((item) => (
                <li key={item.to}>
                  <NavLink
                    to={item.to}
                    end={item.end}
                    className={({ isActive }) =>
                      cx(
                        'flex h-11 items-center gap-3 rounded-botao px-3 font-medium transition',
                        isActive ? 'bg-selected font-semibold text-accent' : 'text-ink hover:bg-hover hover:text-accent',
                      )
                    }
                  >
                    <item.icon className="size-6" aria-hidden="true" />
                    {item.label}
                  </NavLink>
                </li>
              ))}
            </ul>
          </nav>
          <div className="border-t border-line p-3">
            <NavLink
              to="/perfil"
              className={({ isActive }) =>
                cx(
                  'flex h-11 items-center gap-3 rounded-botao px-3 font-medium',
                  isActive ? 'bg-selected text-accent' : 'hover:bg-hover',
                )
              }
            >
              <UserRound className="size-6" aria-hidden="true" />
              <span className="truncate">{me.data.name}</span>
            </NavLink>
            <button
              type="button"
              onClick={logout}
              className="flex h-11 w-full items-center gap-3 rounded-botao px-3 font-medium text-ink-2 hover:bg-hover hover:text-ink"
            >
              <LogOut className="size-6" aria-hidden="true" />
              Sair
            </button>
          </div>
        </aside>

        {/* Cabeçalho */}
        <header className="sticky top-0 z-30 flex h-14 items-center justify-between border-b border-line bg-bg/95 px-4 backdrop-blur md:h-16 md:px-8">
          <NavLink to="/" aria-label="FlorFin, página inicial" className="md:hidden">
            <LogoTipografico className="h-6" />
          </NavLink>
          <span className="hidden md:block" />
          <div className="flex items-center gap-1">
            <HelpButton />
            <HideValuesButton />
            <NavLink
              to="/perfil"
              aria-label="Perfil e configurações"
              title="Perfil e configurações"
              className="hidden size-11 items-center justify-center rounded-botao text-ink-2 hover:bg-hover hover:text-ink md:inline-flex"
            >
              <UserRound className="size-5" />
            </NavLink>
          </div>
        </header>

        <main id="conteudo" className="mx-auto w-full max-w-[1440px] px-4 pt-6 pb-28 md:px-8 md:pb-12">
          <Suspense fallback={<PageSkeleton />}>
            <Outlet />
          </Suspense>
        </main>

        {/* Barra inferior (celular) */}
        <nav
          aria-label="Atalhos"
          className="fixed inset-x-0 bottom-0 z-30 border-t border-line bg-surface pb-[env(safe-area-inset-bottom)] md:hidden"
        >
          <ul className="grid h-16 grid-cols-5 items-center">
            <BottomLink to="/" label="Início" icon={Home} end />
            <BottomLink to="/parcelamentos" label="Parcelamentos" icon={Layers} />
            <li className="flex justify-center">
              <NavLink
                to="/lancamentos"
                aria-label="Lançamentos"
                title="Lançamentos"
                className={({ isActive }) =>
                  cx(
                    'gradiente-botao -mt-6 inline-flex size-14 items-center justify-center rounded-full text-white shadow-raised',
                    isActive && 'ring-4 ring-brand/30',
                  )
                }
              >
                <Plus className="size-7" aria-hidden="true" />
              </NavLink>
            </li>
            <BottomLink to="/calendario" label="Calendário" icon={CalendarDays} />
            <li>
              <button
                type="button"
                aria-expanded={moreOpen}
                onClick={() => setMoreOpen(true)}
                className="flex w-full flex-col items-center gap-0.5 py-1 text-xs font-medium text-ink-2"
              >
                <Menu className="size-6" aria-hidden="true" />
                Mais
              </button>
            </li>
          </ul>
        </nav>

        {moreOpen && (
          <div className="fixed inset-0 z-40 md:hidden" role="dialog" aria-modal="true" aria-label="Mais opções">
            <button
              type="button"
              aria-label="Fechar"
              className="absolute inset-0 bg-noite/55"
              onClick={() => setMoreOpen(false)}
            />
            <div className="absolute inset-x-0 bottom-0 rounded-t-modal bg-surface p-4 pb-[calc(1rem+env(safe-area-inset-bottom))]">
              <div className="mb-2 flex items-center justify-between">
                <span className="font-semibold">Mais</span>
                <IconButton label="Fechar" onClick={() => setMoreOpen(false)}>
                  <X className="size-5" />
                </IconButton>
              </div>
              <ul className="flex flex-col">
                {MORE_NAV.map((item) => (
                  <li key={item.to}>
                    <NavLink
                      to={item.to}
                      onClick={() => setMoreOpen(false)}
                      className="flex h-12 items-center gap-3 rounded-botao px-3 font-medium hover:bg-hover"
                    >
                      <item.icon className="size-6 text-ink-2" aria-hidden="true" />
                      {item.label}
                    </NavLink>
                  </li>
                ))}
                <li>
                  <button
                    type="button"
                    onClick={logout}
                    className="flex h-12 w-full items-center gap-3 rounded-botao px-3 font-medium text-ink-2 hover:bg-hover"
                  >
                    <LogOut className="size-6" aria-hidden="true" />
                    Sair
                  </button>
                </li>
              </ul>
            </div>
          </div>
        )}
      </div>
    </OnboardingProvider>
  )
}

function BottomLink({
  to,
  label,
  icon: Icon,
  end,
}: {
  to: string
  label: string
  icon: typeof Home
  end?: boolean
}) {
  return (
    <li>
      <NavLink
        to={to}
        end={end}
        className={({ isActive }) =>
          cx(
            'flex flex-col items-center gap-0.5 py-1 text-xs font-medium',
            isActive ? 'font-semibold text-accent' : 'text-ink-2',
          )
        }
      >
        <Icon className="size-6" aria-hidden="true" />
        {label}
      </NavLink>
    </li>
  )
}
