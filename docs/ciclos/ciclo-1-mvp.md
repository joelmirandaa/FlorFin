# FlorFin — Ciclo 1: Aplicação Financeira (MVP)

**Tipo de documento:** Planejamento de ciclo\
**Projeto:** FlorFin\
**Versão:** 1.0\
**Status:** Em implementação (iniciado em 01/12/2026). Regras adotadas: [ciclo-1-regras-financeiras.md](ciclo-1-regras-financeiras.md)\
**Escopo:** Primeira versão da aplicação

> **Importante:** este arquivo descreve o planejamento do Ciclo 1. Ele serve como referência para organizar e orientar uma futura implementação. A existência deste documento, por si só, não significa que o desenvolvimento esteja autorizado ou concluído. Qualquer início de implementação deverá ser confirmado pelo responsável pelo projeto.

## 1. Objetivo do ciclo

Planejar a primeira versão funcional da FlorFin, uma aplicação de gestão financeira pessoal que permita ao usuário registrar manualmente suas receitas, despesas, contas, cartões e parcelamentos.

A aplicação deverá apresentar a situação financeira atual e uma projeção dos próximos dias e meses, ajudando o usuário a entender quanto possui, quanto já está comprometido e quanto pode gastar.

## 2. Escopo funcional planejado

### 2.1. Usuários e autenticação

- Cadastro de usuário.
- Login e logout.
- Recuperação de senha.
- Proteção de rotas e sessões.
- Separação dos dados financeiros por usuário.
- Garantia de que cada usuário acesse somente suas próprias informações.

### 2.2. Receitas

O usuário poderá cadastrar diferentes fontes de renda.

**Receitas recorrentes:**

- Salário.
- Auxílios e benefícios.
- Renda de outros trabalhos.
- Outras entradas periódicas.

**Receitas variáveis:**

- Ganhos pontuais.
- Serviços realizados durante o dia.
- Trabalhos extras.
- Outras entradas eventuais.

Cada receita poderá conter descrição, valor, data prevista ou efetiva, frequência, categoria, conta de destino e situação (prevista ou recebida).

O sistema deverá distinguir valores previstos de valores efetivamente recebidos.

### 2.3. Despesas e contas

O usuário poderá cadastrar despesas fixas, variáveis e eventuais, como energia, água, internet, alimentação, aluguel, assinaturas, empréstimos e outras obrigações.

Cada despesa poderá conter:

- Descrição e categoria.
- Valor previsto.
- Data de vencimento.
- Frequência.
- Forma de pagamento.
- Conta ou cartão relacionado.
- Situação: pendente, paga ou atrasada.

Ao marcar uma despesa como paga, o sistema deverá registrar a saída efetiva e atualizar a projeção sem descontar o mesmo compromisso duas vezes.

### 2.4. Contas e instituições financeiras

O usuário poderá cadastrar manualmente bancos, contas e dinheiro em espécie.

Cada conta deverá permitir informar:

- Nome e instituição.
- Saldo inicial.
- Data de referência do saldo.
- Histórico de movimentações.

Na primeira versão, os bancos serão apenas referências para organização. Não haverá conexão, consulta ou sincronização automática com instituições financeiras.

### 2.5. Cartões de crédito

O usuário poderá cadastrar cartões informando:

- Nome e instituição.
- Limite total.
- Dia de fechamento.
- Dia de vencimento.
- Faturas e respectivos períodos.

Será possível registrar compras, despesas variáveis e compras parceladas.

O sistema deverá distinguir o limite do cartão, o valor da fatura e o impacto dos compromissos no orçamento mensal. A regra de cálculo das faturas deverá considerar fechamento, vencimento e período de cada compra.

### 2.6. Parcelamentos

O usuário poderá cadastrar compras ou compromissos parcelados, informando:

- Descrição.
- Valor total.
- Quantidade de parcelas.
- Valor por parcela.
- Data da primeira parcela.
- Frequência.
- Meio de pagamento.
- Parcelas pagas e restantes.

O sistema deverá gerar o cronograma das parcelas e apresentar a previsão de encerramento.

Compras parceladas no cartão deverão ser associadas às faturas correspondentes, evitando contabilização duplicada.

### 2.7. Dashboard financeiro

O dashboard deverá apresentar, de forma clara:

- Saldo atual informado.
- Receitas recebidas.
- Receitas previstas.
- Despesas pagas.
- Despesas pendentes.
- Total comprometido.
- Saldo projetado.
- Valor disponível para gastar.
- Próximos recebimentos.
- Próximos vencimentos.
- Situação das faturas.

Também poderão ser apresentados gráficos de receitas, despesas, categorias e evolução do saldo.

### 2.8. Calendário financeiro

O calendário deverá reunir os acontecimentos financeiros por data:

- Recebimentos previstos.
- Salários e benefícios.
- Vencimentos de contas.
- Pagamentos realizados.
- Faturas.
- Parcelas.

O usuário poderá selecionar uma data para consultar os lançamentos correspondentes.

### 2.9. Histórico e relatórios

O sistema deverá manter o histórico mensal e permitir consultar:

- Receitas e despesas.
- Contas pagas e pendentes.
- Gastos por categoria.
- Parcelamentos ativos e finalizados.
- Evolução do saldo.
- Resumos de períodos anteriores.

### 2.10. Experiência mobile e instalação

A primeira versão deverá ser planejada como uma aplicação responsiva, com prioridade para celulares.

A proposta inicial é utilizar PWA (Progressive Web App), permitindo que o usuário acesse a aplicação por um endereço HTTPS e a instale na tela inicial do dispositivo, quando o navegador oferecer suporte.

Deverão ser considerados:

- Interface adaptada a telas pequenas.
- Navegação adequada ao toque.
- Ícone e manifesto da aplicação.
- Tela de inicialização.
- Estratégia de atualização da aplicação.
- Comportamento offline limitado, sem comprometer a consistência dos dados.

## 3. Regras financeiras que precisam ser especificadas

Antes da implementação, deverão ser detalhadas e testadas as regras para:

1. Diferença entre saldo atual, saldo projetado e valor disponível para gastar.
2. Tratamento de receitas previstas e recebidas.
3. Tratamento de despesas pendentes, pagas e atrasadas.
4. Atualização do saldo quando uma conta é marcada como paga.
5. Ciclo de fechamento e vencimento dos cartões.
6. Distribuição de compras parceladas nas faturas.
7. Prevenção de lançamentos duplicados.
8. Projeções por data, e não apenas por total mensal.
9. Alterações, cancelamentos e estornos de lançamentos.
10. Virada do mês e preservação do histórico.

O sistema deverá distinguir o saldo informado pelo usuário nos bancos do saldo calculado pela FlorFin. Como não haverá integração bancária, o aplicativo não poderá afirmar que conhece o saldo real da conta.

## 4. Fora do escopo do Ciclo 1

Não fazem parte deste ciclo:

- Assistente de inteligência artificial Flor.
- Integração com WhatsApp.
- Integração com Telegram.
- Registro de movimentações por áudio.
- Interpretação automática de mensagens.
- Integração com Open Finance.
- Conexão direta com bancos.
- Importação automática de extratos ou movimentações.

Essas possibilidades estão descritas em documentos de planejamento de ciclos futuros e não devem ser antecipadas neste ciclo.

## 5. Diretrizes técnicas preliminares

As tecnologias ainda deverão ser avaliadas e aprovadas antes da implementação. A proposta inicial é:

| Camada | Tecnologia sugerida |
|---|---|
| Frontend | React + TypeScript |
| Estilização | Tailwind CSS |
| Backend | Spring Boot + Java |
| Banco de dados | PostgreSQL |
| Comunicação | API REST |
| Autenticação | Spring Security |
| Aplicação mobile | PWA |
| Gráficos | Chart.js |

A arquitetura deverá manter a interface separada das regras financeiras. Os cálculos deverão ser validados no backend, com testes automatizados para os cenários principais.

## 6. Segurança e privacidade

O planejamento deverá contemplar:

- Senhas armazenadas com hash seguro.
- Comunicação HTTPS.
- Controle de sessão e autenticação.
- Isolamento dos dados por usuário.
- Validação de entradas.
- Proteção de credenciais e variáveis de ambiente.
- Backup e recuperação de dados.
- Registro de operações importantes.

## 7. Critérios de conclusão planejados

O ciclo poderá ser considerado concluído após validação de que:

- O usuário consegue criar uma conta e acessar o sistema.
- É possível cadastrar receitas e despesas.
- É possível cadastrar contas, cartões e parcelamentos.
- O pagamento de uma despesa atualiza corretamente os registros.
- O dashboard apresenta valores consistentes.
- As projeções consideram as datas de entradas e saídas.
- Não há duplicidade na contabilização de despesas e parcelas.
- O histórico mensal é preservado.
- A aplicação funciona adequadamente em dispositivos móveis.
- A instalação PWA foi validada nos navegadores e dispositivos definidos para suporte.

## 8. Dependências e decisões pendentes

Antes de iniciar a implementação, deverão ser definidos:

- ~~Identidade visual final e arquivos vetoriais do logotipo.~~ Concluído: ver o [guia de design](../guias/design.md) e os arquivos em [`docs/marca/`](../marca/).
- Wireframes e fluxo de navegação.
- Modelo de dados.
- Regras detalhadas de cartões e projeção financeira.
- Tecnologias e serviços de hospedagem.
- Política de backup.
- Navegadores e dispositivos prioritários.
- Critérios de aceite e plano de testes.

## 9. Relação com os próximos ciclos

O Ciclo 1 deverá estabelecer a base financeira e técnica que poderá ser utilizada pelos ciclos seguintes.

A arquitetura poderá prever pontos de extensão para integrações futuras, mas não deverá incluir implementações fictícias ou serviços ainda não aprovados.

**Este documento descreve exclusivamente o planejamento do Ciclo 1.**
