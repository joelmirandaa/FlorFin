<p align="center">
  <img src="docs/marca/a-lockup.svg" alt="FlorFin" width="320">
</p>

<p align="center"><strong>O dinheiro que floresce.</strong></p>

---

## Sobre

A **FlorFin** é uma aplicação de gestão financeira pessoal. O usuário registra suas receitas, despesas, contas, cartões e
parcelamentos, e a aplicação mostra a situação financeira atual e uma projeção dos próximos dias e meses: quanto ele
tem, quanto já está comprometido e quanto ainda pode gastar.

> **Status:** em planejamento. Este repositório reúne, por enquanto, a documentação de planejamento, os guias do
> projeto e a identidade visual. O desenvolvimento ainda não começou.

## Roadmap

O projeto está dividido em ciclos. Cada ciclo só começa depois que o anterior for concluído e aprovado.

| Ciclo | Tema | O que entrega | Documento |
|---|---|---|---|
| 1 | Aplicação financeira (MVP) | Cadastro e login; receitas, despesas, contas, cartões e parcelamentos; dashboard, calendário financeiro, relatórios; uso no celular | [Ciclo 1](docs/ciclos/ciclo-1-mvp.md) |
| 2 | Assistente Flor | Assistente de IA no WhatsApp que transforma mensagens de texto ou áudio em lançamentos, sempre com confirmação do usuário | [Ciclo 2](docs/ciclos/ciclo-2-assistente-flor.md) |
| 3 | Open Finance | Conexão com bancos pelo Open Finance Brasil, com consentimento do usuário, sincronização e conciliação de movimentações | [Ciclo 3](docs/ciclos/ciclo-3-open-finance.md) |

## Estrutura do repositório

```
docs/
├── ciclos/   # Planejamento de cada ciclo de desenvolvimento
├── guias/    # Guias do projeto (design, commits, formatação, segurança e desempenho)
└── marca/    # Logos e símbolos da marca (SVG e PNG)
```

## Guias do projeto

- [Guia de design](docs/guias/design.md): identidade visual, cores, tipografia, componentes e tom de voz.
- [Guia de commits](docs/guias/commits.md): padrão de commits semânticos (`feat:`, `fix:`, `docs:`...).
- [Formatação de código](docs/guias/formatacao.md): indentação e organização por linguagem.
- [Auditoria de segurança](docs/guias/auditoria-seguranca.md): checklist de segurança baseado na OWASP.
- [Otimização de performance](docs/guias/otimizacao-performance.md): checklist de desempenho da aplicação.

## Identidade visual

O símbolo é uma flor plantada num vaso, com uma moeda no lugar do miolo: dinheiro cuidado com paciência, que cresce. O
nome é escrito sempre **FlorFin**, com "Flor" e "Fin" em cores diferentes. Os arquivos da marca estão em
[`docs/marca`](docs/marca), e as regras de uso estão no [guia de design](docs/guias/design.md).

<p align="center">
  <img src="docs/marca/a-symbol.svg" alt="Símbolo FlorFin" width="96">
</p>
