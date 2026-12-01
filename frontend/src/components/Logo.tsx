/**
 * Logos oficiais (docs/marca). As versões "-transparente" são os mesmos arquivos sem o retângulo de fundo,
 * para ficarem sobre as superfícies da interface. Nunca recriar o nome com texto: sempre os arquivos SVG.
 * No modo escuro, o horizontal vira símbolo + tipográfico escuro, porque o lockup oficial é só para fundo claro.
 */
export function LogoHorizontal({ className = 'h-9' }: { className?: string }) {
  return (
    <span className={`inline-flex items-center ${className}`}>
      <img src="/brand/a-lockup.svg" alt="FlorFin" className="h-full w-auto dark:hidden" />
      <span className="hidden h-full items-center gap-1 dark:inline-flex">
        <img src="/brand/a-symbol.svg" alt="" className="h-full w-auto" />
        <img src="/brand/florfin-tipografia-escura-transparente.svg" alt="FlorFin" className="h-[62%] w-auto" />
      </span>
    </span>
  )
}

export function LogoTipografico({ className = 'h-7' }: { className?: string }) {
  return (
    <>
      <img src="/brand/florfin-tipografia-clara.svg" alt="FlorFin" className={`${className} w-auto dark:hidden`} />
      <img src="/brand/florfin-tipografia-escura-transparente.svg" alt="FlorFin" className={`${className} hidden w-auto dark:block`} />
    </>
  )
}

export function LogoSimbolo({ className = 'size-12' }: { className?: string }) {
  return <img src="/brand/a-symbol.svg" alt="FlorFin" className={className} />
}

export function LogoEmpilhado({ className = 'w-56' }: { className?: string }) {
  return (
    <>
      <img src="/brand/a-stacked-light.svg" alt="FlorFin" className={`${className} rounded-cartao dark:hidden`} />
      <img src="/brand/a-stacked-dark.svg" alt="FlorFin" className={`${className} hidden rounded-cartao dark:block`} />
    </>
  )
}
