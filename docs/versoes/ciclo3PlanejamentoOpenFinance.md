# FlorFin --- Ciclo 3: Integração com Open Finance

**Tipo de documento:** Planejamento de ciclo futuro\
**Projeto:** FlorFin\
**Versão:** 1.0\
**Status:** Planejado --- não autorizado para implementação neste
momento\
**Dependências:** Conclusão e validação dos Ciclos 1 e 2, conforme
decisão do projeto

> **Importante:** este documento registra uma possibilidade de evolução
> da FlorFin. Não faz parte do escopo dos Ciclos 1 ou 2. A integração
> somente deverá ser estudada em profundidade e implementada após
> aprovação explícita do responsável pelo projeto.

## 1. Objetivo do ciclo

Planejar a integração da FlorFin com serviços compatíveis com o Open
Finance Brasil, permitindo que o usuário autorize o compartilhamento de
informações financeiras de instituições participantes.

A finalidade será reduzir a necessidade de registros manuais e ampliar a
capacidade de acompanhamento das movimentações financeiras.

A FlorFin deverá continuar funcionando mesmo quando o usuário não
possuir uma conexão bancária ativa.

## 2. Conceito da integração

O Open Finance permite o compartilhamento de dados entre instituições
participantes, mediante consentimento do cliente e observância das
regras aplicáveis.

A FlorFin não deverá solicitar senhas bancárias diretamente nem acessar
contas por meios não autorizados.

A integração deverá ocorrer por meio de um provedor ou participante
habilitado, conforme o modelo regulatório e técnico aplicável no momento
da implementação.

## 3. Funcionalidades previstas

### 3.1. Conexão com instituições financeiras

O usuário poderá iniciar um processo de conexão com uma instituição
compatível.

O fluxo deverá: - Apresentar as instituições disponíveis pelo provedor
escolhido. - Direcionar o usuário ao processo seguro de autenticação e
consentimento. - Informar quais dados serão compartilhados. - Registrar
o estado da conexão. - Permitir consultar e gerenciar conexões
existentes.

A disponibilidade de instituições e produtos dependerá do provedor e das
permissões concedidas.

### 3.2. Consentimento e controle do usuário

O compartilhamento deverá depender de autorização explícita.

A interface deverá informar: - Instituição envolvida. - Categorias de
dados solicitadas. - Finalidade do compartilhamento. - Prazo ou
condições aplicáveis ao consentimento. - Forma de revogação.

O usuário deverá conseguir consultar as conexões ativas e iniciar o
processo de revogação quando desejar.

### 3.3. Informações financeiras

Conforme a disponibilidade do provedor, das instituições e do
consentimento, poderão ser recebidas informações como: - Contas e
saldos. - Transações e movimentações. - Entradas e saídas. - Informações
de cartões. - Dados de faturas e limites, quando disponibilizados.

A FlorFin deverá indicar a origem e a data da última atualização das
informações sincronizadas.

Não deverá apresentar como atualizado um dado cuja sincronização tenha
falhado ou esteja desatualizada.

### 3.4. Sincronização de movimentações

O sistema poderá consultar novas movimentações e atualizar os dados
disponíveis na FlorFin.

A sincronização deverá considerar: - Identificação da instituição e da
conta. - Identificador de cada transação, quando fornecido. - Data da
movimentação. - Valor. - Descrição original. - Estado da transação,
quando disponível. - Data da última sincronização.

Deverá existir controle de idempotência para evitar que a mesma
movimentação seja importada mais de uma vez.

### 3.5. Categorização e conciliação

As movimentações recebidas poderão ser classificadas automaticamente por
categoria.

O usuário deverá poder corrigir classificações incorretas.

A FlorFin também deverá comparar movimentações importadas com
lançamentos manuais, evitando duplicidades.

Quando não for possível determinar com segurança que dois registros
representam a mesma operação, o sistema deverá sinalizar a situação para
revisão, em vez de excluir ou combinar dados automaticamente.

### 3.6. Dashboard integrado

Com a integração ativa, o dashboard poderá apresentar: - Saldos
sincronizados. - Movimentações importadas. - Data da última
atualização. - Despesas identificadas. - Receitas identificadas. -
Situação das conexões. - Lançamentos que precisam de revisão.

O sistema deverá distinguir dados sincronizados de registros manuais e
projeções calculadas pela FlorFin.

## 4. Ambiente de testes (sandbox)

A primeira etapa técnica deverá ocorrer em ambiente de testes
disponibilizado pelo provedor escolhido.

Os testes deverão avaliar: - Fluxo de autorização. - Recebimento de
dados. - Atualização de saldos. - Importação de transações. - Paginação
e limites de consulta. - Expiração e renovação de consentimentos. -
Revogação de acesso. - Falhas e indisponibilidade. - Prevenção de
duplicidades.

A disponibilidade de um sandbox dependerá do provedor. Os testes não
deverão utilizar credenciais bancárias reais em ambientes não
autorizados.

## 5. Arquitetura preliminar

A arquitetura deverá ser definida após a escolha do provedor e a análise
dos requisitos técnicos e regulatórios.

Poderá incluir: - Serviço de integração com o provedor Open Finance. -
Fluxo de consentimento e autorização. - Armazenamento seguro das
referências de conexão. - Serviço de sincronização. - Normalização de
dados financeiros. - Controle de duplicidade. - Serviço de
conciliação. - Registro de eventos e auditoria. - API da FlorFin para
disponibilização dos dados à aplicação.

A FlorFin não deverá armazenar senhas bancárias do usuário.

## 6. Segurança, privacidade e conformidade

Antes da implementação, deverão ser avaliados: - Requisitos aplicáveis
do Open Finance Brasil. - Requisitos contratuais do provedor. -
Consentimento e revogação. - Princípio da minimização de dados. -
Criptografia em trânsito e em repouso. - Controle de acesso. - Retenção
e exclusão de dados. - Registro de auditoria. - Tratamento de
incidentes. - Obrigações aplicáveis da LGPD.

A integração deverá ser desenvolvida com fornecedores e participantes
compatíveis com as exigências vigentes. A FlorFin não deverá se
apresentar como participante autorizado do ecossistema se não possuir
essa condição.

## 7. Limites do escopo planejado

A integração prevista neste ciclo tem como finalidade consultar e
organizar informações financeiras compartilhadas pelo usuário.

Não está prevista, por padrão: - Realização de pagamentos. -
Transferências bancárias. - Contratação de crédito. - Movimentação de
valores. - Alteração de dados diretamente nas instituições.

Qualquer funcionalidade transacional exigiria análise própria,
requisitos adicionais e aprovação específica. Não deverá ser presumida
como parte deste ciclo.

## 8. Critérios de conclusão planejados

O ciclo poderá ser considerado concluído após validação de que:

-   O usuário consegue iniciar e concluir o consentimento pelo fluxo
    autorizado.
-   A FlorFin identifica corretamente a conexão e a instituição.
-   Os dados recebidos são associados à conta correta.
-   As informações exibem origem e data de atualização.
-   As movimentações são importadas sem duplicidade.
-   A conciliação com lançamentos manuais funciona nos cenários
    definidos.
-   Falhas de sincronização são identificadas e comunicadas.
-   O usuário consegue consultar e revogar o compartilhamento.
-   Os dados são protegidos conforme os requisitos aplicáveis.

## 9. Dependências e decisões pendentes

O início deste ciclo dependerá de: - Ciclos anteriores concluídos e
avaliados. - Análise de viabilidade regulatória e técnica. - Escolha de
provedor compatível. - Avaliação de custos e condições comerciais. -
Acesso ao ambiente de testes. - Definição dos dados necessários. -
Revisão de segurança e privacidade. - Aprovação explícita do responsável
pelo projeto.

## 10. Relação com os ciclos anteriores

O Ciclo 3 deverá ampliar a origem dos dados financeiros da FlorFin, sem
substituir a estrutura de receitas, despesas, cartões e projeções
estabelecida no Ciclo 1.

A assistente Flor, planejada no Ciclo 2, poderá futuramente utilizar
informações sincronizadas, respeitando as permissões do usuário.

A integração bancária não deverá ser requisito para o funcionamento
básico da aplicação.

**Este documento descreve exclusivamente o planejamento futuro do Ciclo
3. Não implementar durante os Ciclos 1 ou 2.**
