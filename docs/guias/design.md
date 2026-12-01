# GUIA DE DESIGN E PADRÃO VISUAL — FLORFIN

> Documento de referência para a identidade visual, a estrutura das interfaces e os padrões de componentes da FlorFin.
> Versão 1.1 · 30/11/2026 · Baseado nas versões aprovadas do logo: **símbolo do vaso com a flor-moeda (v7)** e **logo tipográfico (só o nome)**.
>
> **Legenda:** campos marcados como **[A definir]** dependem de informações do projeto que ainda não foram passadas. Campos marcados como **(sugestão)** são propostas coerentes com a identidade e podem ser ajustados.

## 1. IDENTIFICAÇÃO DO PROJETO

- Nome do projeto: FlorFin
- Descrição: aplicação de gestão financeira pessoal. O usuário registra receitas, despesas, contas, cartões e parcelamentos, e a FlorFin mostra a situação atual e uma projeção dos próximos dias e meses (ver [Ciclo 1](../ciclos/ciclo-1-mvp.md)).
- Objetivo principal: ajudar o usuário a entender quanto possui, quanto já está comprometido e quanto ainda pode gastar.
- Público-alvo: **[A definir]**
- Localização ou região de atuação: Brasil (valores em reais e, no Ciclo 3, Open Finance Brasil).
- Tipo de aplicação: ( ) Site (X) Sistema Web ( ) SaaS (X) Aplicativo ( ) Outro: sistema web responsivo, instalável como PWA, com prioridade para celulares.
- Tecnologias utilizadas (proposta do Ciclo 1, ainda a aprovar): React + TypeScript no frontend, Spring Boot + Java no backend, PostgreSQL, API REST.
- Frameworks e bibliotecas (proposta do Ciclo 1, ainda a aprovar): Tailwind CSS, Spring Security, Chart.js.
- Responsável pelo projeto: **[A definir]**

## 2. IDENTIDADE VISUAL

- Nome da marca: **FlorFin**. A grafia é sempre com "F" maiúsculo nas duas partes, sem espaço: "FlorFin". Nunca usar "Florfin", "Flor Fin" ou "FLORFIN".
- Slogan: **[A definir]**
- Descrição da identidade: o dinheiro que floresce. O símbolo é uma flor plantada num vaso, com uma **moeda no lugar do miolo**. Ele representa dinheiro cuidado com paciência, que cresce. O nome é dividido em duas cores: **"Flor"** (o cuidado, o crescimento) e **"Fin"** (as finanças, em laranja com degradê).
- Personalidade visual: ( ) Moderna ( ) Minimalista ( ) Corporativa ( ) Tecnológica (X) Acolhedora (X) Outro: **calorosa, otimista e próxima**, com acabamento moderno e limpo.
- Logo oficial: arquivos vetoriais (SVG), com as letras já convertidas em contornos:
  - Símbolo: [`docs/marca/a-symbol.svg`](../marca/a-symbol.svg)
  - Logo horizontal (símbolo + nome): [`docs/marca/a-lockup.svg`](../marca/a-lockup.svg)
  - Logo empilhado, fundo claro: [`docs/marca/a-stacked-light.svg`](../marca/a-stacked-light.svg)
  - Logo empilhado, fundo escuro: [`docs/marca/a-stacked-dark.svg`](../marca/a-stacked-dark.svg)
  - Logo tipográfico: `docs/marca/florfin-tipografia-*.svg` (variações na tabela abaixo)
- Variações da logo (todos os arquivos ficam em [`docs/marca/`](../marca/)):

  | Variação | Uso | Arquivo |
  |---|---|---|
  | Horizontal (símbolo à esquerda + nome) | Cabeçalho do site/app, e-mail, documentos | `a-lockup.svg` |
  | Empilhado (símbolo acima + nome) | Telas de abertura, capas, redes sociais, materiais quadrados | `a-stacked-light.svg` / `a-stacked-dark.svg` |
  | Símbolo isolado | Ícone de app, avatar, selos. Usar a partir de 48 px | `a-symbol.svg` |
  | Tipográfico — clara (principal) | "Flor" #2B1810 + "Fin" em degradê, sobre fundo claro | `florfin-tipografia-clara.svg` |
  | Tipográfico — escura | "Flor" #F7ECDF + "Fin" em degradê, sobre fundo escuro | `florfin-tipografia-escura.svg` |
  | Tipográfico — laranja e cobre | "Flor" #F26B1D + "Fin" #A8492A, sem degradê (impressão simples, brindes) | `florfin-tipografia-laranja.svg` |
  | Tipográfico — branca | Tudo em branco, sobre laranja ou foto escura | `florfin-tipografia-branca.svg` |
  | Tipográfico — preta | Tudo em preto (documentos, gravação, impressão em 1 cor) | `florfin-tipografia-preta.svg` |

- Regras de utilização:
  - **Área de proteção:** deixar ao redor do logo um espaço livre igual à **altura da letra "F"** do nome. Nenhum texto, borda ou imagem deve entrar nesse espaço.
  - **Tamanho mínimo:** logo horizontal com 120 px de largura na tela (30 mm impresso). Logo tipográfico com 80 px (20 mm). Símbolo isolado com 48 px.
  - **Abaixo de 48 px** (favicon, ícones pequenos): o vaso com a flor perde legibilidade. Usar uma versão simplificada só com a flor e a moeda. **[A produzir: versão simplificada do símbolo]**
  - **Fundos aprovados:** creme #FBF5EE, branco #FFFFFF, quase-preto #120C09 e laranja #F26B1D (este último só com o logo branco).
  - Sobre fotos, usar apenas a versão branca, numa área calma e escura da imagem.
- Elementos visuais que devem ser preservados:
  - A moeda dourada no miolo da flor, com o cifrão "$" em creme.
  - As 16 pétalas laranjas em duas camadas (8 de trás em cobre escuro, 8 da frente em laranja claro), com degradê do centro para a ponta.
  - O caule **atrás** das pétalas, as duas folhas verdes e o vaso laranja-cobre.
  - O nome em duas cores: "Flor" em cor sólida e "Fin" em laranja (em degradê nas versões coloridas).
  - O "l" com cauda e a fonte Montserrat no nome.
- Elementos que devem ser evitados:
  - Recriar o nome digitando em outra fonte. Usar sempre os arquivos SVG.
  - Distorcer, girar, inclinar ou mudar a proporção entre o símbolo e o nome.
  - Trocar as cores de "Flor" e "Fin" entre si ou usar as duas na mesma cor nas versões coloridas.
  - Aplicar sombra, contorno, brilho, relevo 3D ou efeito metálico.
  - Inverter o degradê ou trocar o verde das folhas por outra cor.
  - Colocar o logo colorido sobre fundos laranja, cobre ou verde, ou sobre fotos com muitos detalhes.
  - Clichês de finanças fora do logo: setas subindo, gráficos genéricos, escudos, globos.

## 3. PALETA DE CORES

**Cores da marca**

| Nome | HEX | Papel |
|---|---|---|
| Laranja Flor | `#F26B1D` | Cor principal da marca: "Fin", vaso, destaques e ícones |
| Cobre | `#A8492A` | Secundária: fim dos degradês, títulos de destaque, links |
| Laranja Queimado | `#C2501B` | Botões e elementos com texto branco (contraste acessível) |
| Pêssego | `#FFA24A` | Início dos degradês e destaques em fundo escuro |
| Dourado Moeda | `#FFB340` | Moeda e pequenos destaques de valor/conquista |
| Cobre Profundo | `#7A2E17` | Sombras de cor e pétalas de trás |
| Verde Folha | `#4E9443` | Apoio: folhas e crescimento (uso pontual) |
| Verde Raiz | `#1E5532` | Verde escuro para texto e ícones sobre fundo claro |
| Tinta | `#2B1810` | "Flor" no logo e texto principal |
| Creme | `#F7ECDF` | "Flor" no fundo escuro e texto no modo escuro |
| Noite | `#120C09` | Fundo do modo escuro |

**Aplicação na interface**

| Aplicação | Nome da cor | Código HEX |
|---|---|---|
| Cor principal | Laranja Flor | `#F26B1D` |
| Cor secundária | Cobre | `#A8492A` |
| Cor de destaque | Dourado Moeda | `#FFB340` |
| Cor de fundo | Creme Claro | `#FBF5EE` |
| Fundo de seções | Areia (sugestão) | `#F4E9DC` |
| Texto principal | Tinta | `#2B1810` |
| Texto secundário | Castanho Médio (sugestão) | `#6B5548` |
| Bordas | Areia Escura (sugestão) | `#E8DCCF` |
| Sucesso | Verde Raiz | `#2E7D46` (texto) · fundo `#E6F2E7` (sugestão) |
| Alerta | Âmbar (sugestão) | `#9A6212` (texto) · fundo `#FFF3DC` |
| Erro | Vermelho (sugestão) | `#C62828` (texto) · fundo `#FDECEA` |
| Informação | Azul Petróleo (sugestão) | `#2F6690` (texto) · fundo `#E7F0F7` |

**Degradês oficiais**

| Degradê | Paradas | Uso |
|---|---|---|
| Laranja → Cobre | `#FFA24A` 0% → `#F26B1D` 55% → `#A8492A` 100%, diagonal (↘) | "Fin", vaso, destaques |
| Pétala da frente | `#C24A1A` (centro) → `#FFB257` (ponta), radial | Só no símbolo |
| Pétala de trás | `#7A2E17` (centro) → `#D9581C` (ponta), radial | Só no símbolo |
| Moeda | `#FFE08A` → `#FFB340` → `#EE6F1C`, diagonal | Só no símbolo |
| Folha | `#A3D162` → `#4E9443` → `#1E5532`, diagonal | Só no símbolo |

Regras adicionais:
- Contraste mínimo: WCAG 2.1 AA, ou seja, 4,5:1 para texto normal e 3:1 para texto grande (24 px, ou 18,7 px em negrito) e ícones. Contrastes já verificados:
  - Tinta sobre creme: **15,6:1** ✔
  - Texto secundário #6B5548 sobre creme: **6,4:1** ✔
  - Branco sobre Laranja Queimado #C2501B: **4,7:1** ✔
  - Branco sobre Cobre: **5,8:1** ✔
  - Creme sobre Noite: **16,7:1** ✔
  - **Branco sobre Laranja Flor #F26B1D: 3,05:1 ✘.** Não usar para texto normal. Nos botões, usar o Laranja Queimado.
  - **Laranja Flor sobre creme: 2,8:1 ✘.** Não usar para texto. Fica restrito ao logo, a ícones grandes e a elementos decorativos.
- Utilização de gradientes: só o degradê **Laranja → Cobre**, sempre na diagonal (↘). Usar em destaques pontuais: o "Fin" do logo, banners de destaque e o botão principal (de `#C2501B` a `#A8492A`, para manter o contraste com o texto branco). Não aplicar em fundos de página inteira, textos longos ou tabelas. Os degradês verde, moeda e pétalas são exclusivos do símbolo.
- Modo escuro: (X) Sim ( ) Não
  - Fundo `#120C09`, superfícies `#1E1612` e `#2A1F19`, texto `#F7ECDF` e texto secundário `#B9A898` (8,4:1).
  - A cor principal passa a ser o Laranja Flor `#F26B1D` (6,4:1 sobre o fundo), e os destaques usam o Pêssego `#FFA24A`.
  - Logo: versão empilhada escura e versão tipográfica escura. Opcionalmente, um brilho radial cobre (`#C2501B`, 55% → 0%) num canto do fundo, como nas peças de apresentação.
- Outras regras:
  - Proporção sugerida de uso: 60% neutros (creme/tinta), 25% laranja e cobre, 10% dourado, 5% verde.
  - O verde nunca é a cor principal de uma tela. Ele aparece apenas como apoio, por exemplo em estados de sucesso e indicadores de crescimento.

## 4. TIPOGRAFIA

- Fonte principal: **Montserrat** (Google Fonts, licença OFL, livre para uso comercial e em logo).
- Fonte secundária: **Montserrat Alternates**. Usada **somente no logo**, de onde vem o "l" com cauda. Não usar em textos da interface.
- Fonte para títulos: Montserrat.
- Peso dos títulos: 700 (Bold) nos títulos principais e 600 (SemiBold) nos subtítulos. É o mesmo peso do logo.
- Peso dos textos: 400 (Regular) no corpo, 500 (Medium) em rótulos e menus, 600 em botões.
- Tamanho dos títulos (sugestão, desktop / celular):
  - H1: 48 / 32 px
  - H2: 36 / 26 px
  - H3: 28 / 22 px
  - H4: 22 / 18 px
- Tamanho dos textos: 16 px (corpo) e 18 px (textos de destaque).
- Tamanho dos textos auxiliares: 14 px. Mínimo absoluto de 12 px, só para legendas e créditos.
- Altura das linhas: 1,2 nos títulos e 1,6 no corpo de texto.
- Fontes locais ou externas: (sugestão) carregar a Montserrat localmente (self-host, `font-display: swap`) só com os pesos 400, 500, 600 e 700, com fallback `system-ui, -apple-system, "Segoe UI", sans-serif`.
- Regras adicionais:
  - Valores monetários com algarismos tabulares (`font-variant-numeric: tabular-nums`), para alinhar colunas.
  - Formato brasileiro: R$ 1.234,56.
  - Títulos em caixa normal (só a primeira letra maiúscula), nunca todo em maiúsculas. Caixa-alta só em rótulos curtos (até 3 palavras), com espaçamento de letras de +4%.
  - Espaçamento entre letras levemente negativo (−1%) nos títulos, como no logo.

## 5. ESTILO DOS COMPONENTES

**Botões**
- Estilo: formas arredondadas e planas, ecoando as pétalas e a moeda.
  - **Primário:** fundo Laranja Queimado `#C2501B` (ou o degradê `#C2501B` → `#A8492A`) com texto branco.
  - **Secundário:** contorno de 1,5 px em Cobre, texto Cobre e fundo transparente.
  - **Terciário:** só texto Cobre, sublinhado no hover.
- Bordas: raio de 12 px (sugestão). A versão em pílula (999 px) fica para chips e filtros.
- Altura: 48 px padrão, 40 px compacto e 56 px de destaque. Área de toque mínima de 44 × 44 px.
- Cores: primário `#C2501B` / texto `#FFFFFF` · secundário `#A8492A` · destrutivo `#C62828`.
- Efeitos ao passar o mouse:
  - Primário escurece para `#A8492A`, com uma leve elevação (sombra 0 4px 12px rgba(168,73,42,.25)), em 150 ms.
  - Secundário ganha fundo `#F4E9DC`.
- Estado de carregamento: spinner de 16 px em cor herdada no lugar do ícone, com o texto mantido ("Salvando…"), botão desativado e largura fixa para não "pular".
- Estado desabilitado: fundo `#E8DCCF`, texto `#9C8A7D` e cursor `not-allowed`, sem efeitos de hover.

**Cartões**
- Estilo: fundo branco `#FFFFFF` sobre o fundo creme, com borda de 1 px `#E8DCCF`. Cartões de destaque (saldo, metas) podem usar o degradê Laranja → Cobre com texto branco.
- Arredondamento: 16 px.
- Sombras: suaves e quentes, em 0 1px 2px rgba(43,24,16,.06) e 0 4px 16px rgba(43,24,16,.06). Nunca usar sombras cinzas e frias.
- Espaçamento interno: 24 px no desktop e 16 px no celular.
- Comportamento responsivo: grade de 3–4 colunas no desktop, 2 no tablet e 1 no celular, com cartões em largura total.

**Campos e formulários**
- Estilo dos campos: fundo branco, rótulo visível acima do campo (nunca usar só o placeholder) e texto de ajuda abaixo em 14 px `#6B5548`.
- Altura: 48 px.
- Bordas: 1,5 px `#E8DCCF` e raio de 10 px.
- Foco: borda `#C2501B` mais um anel de foco de 3 px `rgba(242,107,29,.25)`.
- Mensagens de erro: borda e texto `#C62828`, com ícone de alerta e uma mensagem que explica como corrigir.
- Mensagens de sucesso: ícone de confirmação e texto `#2E7D46`.

**Ícones**
- Biblioteca: (sugestão) Lucide ou Phosphor, em estilo de contorno.
- Estilo: traço de 1,75–2 px com pontas e cantos arredondados, combinando com as formas do logo.
- Tamanho padrão: 20 px na interface, 24 px na navegação e 16 px em linha com o texto.
- Regras de utilização:
  - Cor herdada do texto. O Laranja Flor fica só para ícones de destaque.
  - Não misturar ícones de contorno com ícones preenchidos na mesma área.
  - Não usar o símbolo da FlorFin como ícone de interface.

**Outros componentes**
- Modais: raio de 20 px, sobreposição `rgba(18,12,9,.55)`, largura máxima de 560 px e foco preso no modal. Fecham com Esc e pelo botão ✕.
- Tabelas:
  - Cabeçalho com fundo `#F4E9DC`, texto 14 px em 600 e linhas com divisória `#E8DCCF`.
  - Valores alinhados à direita, em números tabulares. Entradas em `#2E7D46` e saídas em `#C62828`, sempre com o sinal + ou −, para não depender só da cor.
- Alertas: fundo claro da cor do estado, barra lateral de 4 px na cor do estado, ícone e texto.
- Dropdowns: mesmo estilo dos campos, com menu de raio 12 px, sombra de cartão e item ativo com fundo `#FBEADF`.
- Paginação: botões de 40 px, com a página atual em fundo Laranja Queimado e texto branco.
- Abas: texto 500 `#6B5548`. A aba ativa fica em Tinta 600, com um sublinhado de 3 px em degradê Laranja → Cobre.
- Tooltips: fundo Tinta `#2B1810`, texto creme 13 px, raio de 8 px, atraso de 300 ms.
- Skeleton Loading: blocos em `#F0E4D6` com brilho animado em `#F8EFE5`, mantendo os raios dos componentes reais.

## 6. ESTRUTURA DE NAVEGAÇÃO

**Desktop**
- Logo: versão horizontal à esquerda, com 32–36 px de altura e link para a página inicial.
- Menu principal: (sugestão, com base nos módulos do Ciclo 1) Início (dashboard), Lançamentos (receitas e despesas), Contas, Cartões, Parcelamentos, Calendário e Relatórios.
- Links: texto 500 em Tinta, com hover em Cobre. O item ativo fica em Cobre com um sublinhado de 2 px.
- Botões de destaque: um único botão primário à direita, por exemplo "Começar". **[A definir: chamada principal]**
- Posição do menu: menu lateral à esquerda, por ser um sistema web (ver item 8). O cabeçalho horizontal fica reservado para uma eventual página pública de apresentação.
- Comportamento ao rolar a página: cabeçalho fixo, que fica mais baixo (de 72 para 60 px) e ganha fundo creme com borda inferior `#E8DCCF` após 16 px de rolagem.

**Tablet**
- Tipo de navegação: cabeçalho com logo horizontal e menu recolhido em ícone (☰) a partir de 1024 px.
- Organização dos menus: painel lateral à direita, com os itens em lista e o botão primário em destaque no fim.

**Celular**
- Tipo de menu: barra de navegação inferior com 4–5 atalhos, já que a aplicação é um sistema instalável como PWA.
- Menu compacto: logo tipográfico ou símbolo à esquerda e ícone de menu à direita, com 56 px de altura.
- Atalhos principais: (sugestão) Início, Lançamentos, botão central "+" para novo lançamento, Calendário e Mais (demais módulos).
- Comportamento de abertura e fechamento: abre deslizando em 250 ms e fecha pelo ✕, pela tecla Esc ou por um toque fora do menu. A página atrás não rola enquanto o menu está aberto.

## 7. ESTRUTURA DAS PÁGINAS

**[A definir]** As páginas ainda não foram especificadas. Para cada uma, preencher:

**Página: [Nome da página]**

- Objetivo:
- Público:
- Título principal:
- Descrição:
- Seções:
- Componentes:
- Botões e ações:
- Imagens e ilustrações:
- Informações que devem aparecer:
- Comportamentos e interações:
- Estados de carregamento:
- Estados vazios: (sugestão) ilustração simples de um broto ou de uma flor ainda fechada, em laranja e cobre, com uma frase de incentivo e um botão de ação.
- Estados de erro:
- Regras específicas:

Repetir esta estrutura para todas as páginas do projeto.

## 8. LAYOUT E ORGANIZAÇÃO

- Largura máxima do conteúdo: 1200 px (site) e 1440 px (painel de sistema).
- Sistema de grid: 12 colunas no desktop, 8 no tablet e 4 no celular, com espaço entre colunas de 24 / 20 / 16 px.
- Espaçamento padrão: escala de 4 px (4, 8, 12, 16, 24, 32, 48, 64, 96).
- Margens: 24 px nas laterais do celular, 32 px no tablet e automáticas (centralizado) no desktop.
- Alinhamento: texto alinhado à esquerda. Centralizar só títulos curtos de seções de destaque e telas vazias.
- Largura do menu lateral: 264 px aberto e 72 px recolhido (só ícones), no caso de sistema.
- Altura do cabeçalho: 72 px no desktop e 56–64 px no celular.
- Altura do rodapé: variável, conforme o conteúdo, com espaçamento interno vertical de 48–64 px.
- Organização das seções: espaçamento vertical de 96 px entre seções no desktop e 64 px no celular. Alternar fundo creme `#FBF5EE` e areia `#F4E9DC` para separar as seções.
- Padrão de containers: container centralizado com a largura máxima acima. Cartões dentro do container sempre seguem o grid.
- Regras de posicionamento:
  - O logo sempre respeita a área de proteção.
  - Ações principais ficam à direita no desktop e em largura total no fim da tela no celular.

## 9. RESPONSIVIDADE

**Celular**
- Largura de referência: 360–430 px (projetar em 375 px).
- Organização dos componentes: tudo empilhado em uma coluna, com cartões em largura total.
- Quantidade de colunas: 4.
- Comportamento dos botões: largura total nas ações principais, com 48 px de altura.
- Navegação: barra inferior (app/sistema) ou menu em tela cheia (site).

**Tablet**
- Largura de referência: 768–1023 px.
- Organização dos componentes: duas colunas de cartões. Formulários em uma coluna centralizada de até 600 px.
- Quantidade de colunas: 8.

**Desktop**
- Largura de referência: a partir de 1024 px (projetar em 1440 px).
- Organização dos componentes: grade de 3–4 cartões e menu lateral fixo (sistema) ou cabeçalho completo (site).
- Quantidade de colunas: 12.

Regras gerais:
- Evitar rolagem horizontal.
- Preservar proporções das imagens.
- Adaptar tabelas e formulários: no celular, as tabelas viram listas de cartões.
- Garantir áreas de toque confortáveis, de no mínimo 44 × 44 px.
- Testar em diferentes resoluções.
- O logo horizontal vira símbolo ou logo tipográfico abaixo de 360 px de largura disponível.

## 10. ACESSIBILIDADE

- HTML semântico: usar `header`, `nav`, `main`, `section` e `footer`, botões reais (`button`) e títulos em ordem (um H1 por página).
- Navegação por teclado: todos os elementos devem ser alcançáveis com Tab, numa ordem lógica, com um link "Pular para o conteúdo" no topo.
- Indicador de foco: contorno de 3 px `#C2501B` com 2 px de afastamento, sempre visível. Nunca remover o `outline` sem colocar um substituto.
- Textos alternativos: o logo usa `alt="FlorFin"`. Ícones decorativos usam `aria-hidden="true"`. Ilustrações recebem uma descrição curta.
- Contraste: WCAG 2.1 AA (ver item 3). O Laranja Flor `#F26B1D` não é usado em texto pequeno sobre fundos claros.
- Rótulos dos formulários: `label` sempre visível e ligado ao campo. Campos obrigatórios indicados por texto, não só pela cor.
- Mensagens acessíveis: erros e confirmações anunciados com `aria-live`. Valores positivos e negativos indicados também por sinal e ícone, não só pelo verde ou vermelho.
- Compatibilidade com leitores de tela: testar com NVDA ou VoiceOver. Valores monetários lidos por extenso quando for necessário (`aria-label="mil duzentos e trinta e quatro reais"`).
- Outras exigências: respeitar `prefers-reduced-motion` e permitir zoom de até 200% sem perder conteúdo.

## 11. ANIMAÇÕES E INTERAÇÕES

- Estilo das animações: suaves e "orgânicas", como algo que cresce. Nada de animações bruscas ou que quicam.
- Transições: `cubic-bezier(.2,.8,.2,1)` para entradas e `ease-in` para saídas.
- Duração: 150 ms em microinterações, 250 ms em painéis e modais e no máximo 400 ms em transições de página.
- Efeitos de hover: mudança de cor, elevação leve dos cartões (−2 px e sombra maior) e brilho sutil no degradê.
- Feedback visual: confirmações com ícone e breve destaque em verde. Valores que mudam são animados em contagem (até 600 ms).
- Loading: (sugestão) a flor do símbolo com as pétalas abrindo em sequência, ou um spinner simples em Laranja Flor.
- Skeleton: ver item 5. É obrigatório nas listas e nos painéis que carregam dados.
- Microinterações: (sugestão) ao atingir uma meta, uma pequena flor "desabrocha" ao lado do valor.
- Restrições de animação: com `prefers-reduced-motion` ligado, desligar os movimentos e manter só a troca de opacidade. Nada pisca mais de 3 vezes por segundo, e não há reprodução automática com som.

## 12. IMAGENS E RECURSOS VISUAIS

- Estilo das imagens: fotos reais e calorosas, com luz natural e tons quentes (laranja, terracota, madeira). Pessoas em situações cotidianas, plantas e mãos cuidando de algo.
- Estilo das ilustrações: vetoriais e planas, com o mesmo vocabulário do símbolo: pétalas, folhas, moedas, vasos, formas arredondadas e degradês suaves da paleta. Sem contornos pretos grossos.
- Formato preferencial: SVG para logo, ícones e ilustrações. WebP/AVIF para fotos, com JPG de reserva. PNG só quando precisar de transparência e não puder ser vetor.
- Proporções: 16:9 (destaques), 4:3 (cartões), 1:1 (perfil e redes) e 4:5 (posts verticais).
- Tratamento de imagens: leve aquecimento das cores. Para textos sobre fotos, aplicar uma sobreposição em degradê `#120C09` (70% → 0%).
- Utilização de vídeos: **[A definir]**. Se houver, sem som automático, com legendas e uma imagem de capa.
- Origem dos recursos: **[A definir]** (banco de imagens licenciado ou produção própria).
- Regras de otimização: imagens com até 200 KB, `loading="lazy"` abaixo da dobra, `srcset` responsivo e SVGs otimizados.
- Elementos que não devem ser utilizados:
  - Notas e moedas de dinheiro em pilhas.
  - Imagens de cofrinho, seta subindo e gráfico genérico de bolsa.
  - Fotos frias e azuladas e imagens de banco de imagens muito encenadas.

## 13. PRIVACIDADE E EXIBIÇÃO DE DADOS

- Informações públicas: **[A definir]**
- Informações privadas: todos os dados financeiros do usuário (receitas, despesas, contas, cartões, parcelamentos e saldos). Cada usuário acessa somente as próprias informações (ver [Ciclo 1](../ciclos/ciclo-1-mvp.md), item 2.1).
- Dados que exigem autorização: **[A definir]**
- Regras de exibição: (sugestão) opção de "ocultar valores" (ícone de olho) nos saldos. Mostrar só os últimos dígitos de contas e documentos. Seguir a LGPD.
- Dados fictícios para demonstração: usar nomes e valores claramente fictícios, como "Maria Exemplo" e R$ 1.234,56. Nunca usar dados reais em telas de demonstração.
- Restrições específicas: **[A definir]**

## 14. TOM DE VOZ E TEXTOS

- Personalidade da comunicação: **[A definir com a equipe]**. (Sugestão coerente com a marca: acolhedora, encorajadora e clara, como alguém que ajuda o seu dinheiro a florescer, sem julgar.)
- Linguagem: português do Brasil, simples e direto, sem "economês".
- Formalidade: **[A definir]**
- Termos preferenciais: **[A definir]**
- Termos que devem ser evitados: **[A definir]**
- Exemplos de títulos: **[A definir]**
- Exemplos de mensagens: **[A definir]**
- Padrão de notificações: **[A definir]**

## 15. RODAPÉ

- Logo: versão tipográfica (clara sobre fundo creme ou escura sobre fundo Noite `#120C09`), com 28–32 px de altura.
- Informações institucionais: **[A definir]**
- Links: **[A definir]**
- Contatos: **[A definir]**
- Redes sociais: **[A definir]**. Usar ícones de contorno no mesmo estilo da interface.
- Políticas: **[A definir]** (Política de Privacidade e Termos de Uso são recomendados para serviços financeiros).
- Créditos: **[A definir]**
- Elementos adicionais: (sugestão) rodapé em fundo Noite `#120C09` com o brilho radial cobre no canto, mantendo a mesma atmosfera da versão escura do logo.

## 16. REFERÊNCIAS VISUAIS

- Sites de referência: **[A definir]**
- Interfaces de inspiração: **[A definir]**
- Prints ou imagens: versões aprovadas do logo em [`docs/marca/florfin-v7.png`](../marca/florfin-v7.png) e [`docs/marca/florfin-tipografia.png`](../marca/florfin-tipografia.png).
- Componentes que devem servir de referência: **[A definir]**
- Elementos que devem ser reproduzidos: degradê Laranja → Cobre, formas arredondadas, fundo creme quente e a atmosfera do fundo escuro com brilho cobre no canto.
- Elementos que não devem ser reproduzidos: o visual 3D e metálico e os contornos pretos grossos das referências geradas antes do redesenho.

## 17. REGRAS DE IMPLEMENTAÇÃO

- Preservar a identidade visual definida neste documento.
- Reutilizar componentes para manter consistência entre páginas.
- Não criar estilos diferentes para componentes que possuem a mesma função.
- Não modificar a logo oficial. Usar sempre os arquivos SVG fornecidos, nunca recriar o nome com texto.
- Não inventar cores, fontes ou elementos fora do padrão sem necessidade.
- Preservar as funcionalidades existentes.
- Priorizar responsividade e acessibilidade.
- Evitar dependências desnecessárias.
- Manter o código organizado e reutilizável.
- Respeitar a arquitetura e as tecnologias definidas para o projeto.
- Centralizar cores, fontes, espaçamentos e raios em variáveis (design tokens), como no exemplo abaixo:

```css
:root {
  /* Marca */
  --ff-laranja: #F26B1D;
  --ff-laranja-queimado: #C2501B;
  --ff-cobre: #A8492A;
  --ff-cobre-profundo: #7A2E17;
  --ff-pessego: #FFA24A;
  --ff-dourado: #FFB340;
  --ff-verde: #4E9443;
  --ff-verde-raiz: #1E5532;

  /* Neutros */
  --ff-tinta: #2B1810;
  --ff-texto-2: #6B5548;
  --ff-creme: #F7ECDF;
  --ff-fundo: #FBF5EE;
  --ff-fundo-secao: #F4E9DC;
  --ff-borda: #E8DCCF;
  --ff-noite: #120C09;

  /* Estados */
  --ff-sucesso: #2E7D46;
  --ff-alerta: #9A6212;
  --ff-erro: #C62828;
  --ff-info: #2F6690;

  /* Degradê */
  --ff-gradiente: linear-gradient(135deg, #FFA24A 0%, #F26B1D 55%, #A8492A 100%);
  --ff-gradiente-botao: linear-gradient(135deg, #C2501B 0%, #A8492A 100%);

  /* Tipografia */
  --ff-fonte: "Montserrat", system-ui, -apple-system, "Segoe UI", sans-serif;

  /* Raios */
  --ff-raio-campo: 10px;
  --ff-raio-botao: 12px;
  --ff-raio-cartao: 16px;
  --ff-raio-modal: 20px;
}
```

## 18. CRITÉRIOS DE APROVAÇÃO

- [ ] Identidade visual aplicada corretamente.
- [ ] Logo preservada (arquivos SVG oficiais, área de proteção e tamanhos mínimos).
- [ ] Paleta de cores respeitada (sem Laranja Flor em texto pequeno sobre fundo claro).
- [ ] Tipografia consistente (só Montserrat na interface).
- [ ] Componentes padronizados.
- [ ] Navegação funcional.
- [ ] Layout responsivo.
- [ ] Acessibilidade verificada (contraste AA, foco visível, teclado).
- [ ] Formulários e interações funcionando.
- [ ] Imagens otimizadas.
- [ ] Consistência visual entre páginas.
- [ ] Modo escuro aplicado com as cores definidas.
- [ ] Compatibilidade com as tecnologias do projeto.

---

## 19. INSTRUÇÃO FINAL PARA O AGENTE DE IA

Este documento representa a especificação visual oficial do projeto.

Antes de implementar qualquer interface:

1. Analise integralmente este guia.
2. Examine a arquitetura e os arquivos existentes.
3. Identifique os componentes que podem ser reutilizados.
4. Implemente o layout seguindo as definições estabelecidas.
5. Mantenha consistência visual em todas as páginas.
6. Não invente elementos visuais que contrariem as especificações.
7. Teste a interface em dispositivos móveis e desktops.
8. Confira todos os critérios de aprovação.

Em caso de informação não preenchida, utilize uma solução coerente com a identidade visual existente, sem inventar características institucionais.

**Resultado esperado:** uma interface consistente, organizada, responsiva e fiel à identidade visual definida para o projeto.
