import { Link } from 'react-router'

import { EmptyState } from '../components/ui'

export default function NotFoundPage() {
  return (
    <EmptyState
      title="Página não encontrada"
      description="Este endereço não existe. Que tal voltar para o início?"
      action={
        <Link to="/" className="font-semibold text-accent hover:underline">
          Ir para o início
        </Link>
      }
    />
  )
}
