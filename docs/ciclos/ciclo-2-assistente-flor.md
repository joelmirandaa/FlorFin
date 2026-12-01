# FlorFin --- Ciclo 2: Assistente Financeira Flor

**Tipo de documento:** Planejamento de ciclo futuro\
**Projeto:** FlorFin\
**Versão:** 1.0\
**Status:** Planejado --- não autorizado para implementação neste
momento\
**Dependência:** Conclusão e validação do Ciclo 1

> **Importante:** este documento registra uma evolução pretendida para a
> FlorFin. Não faz parte do escopo de implementação do Ciclo 1. O Ciclo
> 2 somente deverá ser iniciado após a conclusão, avaliação e aprovação
> explícita da etapa anterior.

## 1. Objetivo do ciclo

Planejar a introdução de uma assistente de inteligência artificial
chamada **Flor**, capaz de receber solicitações do usuário por mensagens
de texto ou áudio e transformar essas solicitações em lançamentos
financeiros na FlorFin.

A proposta é reduzir o trabalho manual de registro, mantendo o usuário
no controle das operações realizadas.

## 2. Conceito da assistente

A Flor será a assistente financeira da plataforma.

O usuário poderá enviar uma mensagem em linguagem natural, sem precisar
abrir o aplicativo e preencher manualmente todos os campos de uma
movimentação.

Exemplos: - "Gastei 50 reais no cartão Nubank com alimentação." -
"Recebi 200 reais fazendo corridas hoje." - "Paguei 120 reais de
energia." - "Gastei 35 reais com combustível."

A assistente deverá interpretar a solicitação e relacioná-la aos dados
já cadastrados na conta do usuário.

## 3. Funcionalidades planejadas

### 3.1. Integração com WhatsApp

A primeira opção de canal será o WhatsApp, utilizando a plataforma
oficial WhatsApp Business ou um provedor compatível.

A integração deverá permitir: - Receber mensagens de texto. - Receber
mensagens de áudio. - Identificar o número associado à conta FlorFin. -
Responder ao usuário. - Solicitar confirmação de operações. - Informar
quando uma solicitação não puder ser interpretada.

A viabilidade técnica, os custos, as políticas da plataforma e os
requisitos de aprovação deverão ser avaliados antes da escolha do
provedor.

### 3.2. Interpretação de mensagens

A Flor deverá identificar, quando presentes: - Tipo de movimentação
(receita ou despesa). - Valor. - Data. - Descrição. - Categoria. - Conta
ou cartão relacionado. - Eventual recorrência ou parcelamento.

A interpretação deverá utilizar os cadastros existentes do usuário, sem
presumir que instituições, cartões ou categorias não cadastrados
existam.

### 3.3. Processamento de áudio

O usuário poderá enviar áudios com solicitações como:

"Flor, gastei quarenta reais de combustível no cartão."

O fluxo previsto será: 1. Receber o áudio. 2. Obter a transcrição por
serviço compatível. 3. Interpretar a intenção e os dados financeiros. 4.
Verificar se as informações são suficientes. 5. Apresentar um resumo
para confirmação quando necessário. 6. Registrar a movimentação após a
confirmação.

A solução deverá considerar erros de transcrição, valores falados de
forma ambígua e mensagens incompletas.

### 3.4. Confirmação antes de registrar

A assistente não deverá registrar operações financeiras quando houver
incerteza relevante.

Exemplo:

Usuário: "Gastei 50 reais no cartão."

Flor: "Você quer registrar uma despesa de R\$ 50,00. Em qual cartão?"

Quando os dados estiverem completos, a Flor poderá apresentar um resumo
e solicitar confirmação, conforme a política de segurança definida para
o produto.

O usuário deverá conseguir cancelar uma operação antes de sua gravação.

### 3.5. Comunicação com a FlorFin

Após a confirmação, a assistente deverá utilizar uma API segura da
FlorFin para registrar a movimentação.

O lançamento deverá seguir as mesmas regras financeiras utilizadas pelos
registros manuais, incluindo: - Validação de categorias. - Associação a
contas e cartões. - Regras de faturas. - Regras de parcelamentos. -
Atualização do histórico. - Atualização do dashboard.

A integração não deverá manter uma base financeira paralela que entre em
conflito com o banco de dados principal da FlorFin.

### 3.6. Histórico de interações

Poderá ser mantido um histórico das solicitações realizadas à
assistente, com informações necessárias para auditoria e suporte.

Deverão ser definidos limites de retenção e tratamento de áudios,
transcrições e mensagens, considerando privacidade e proteção de dados.

## 4. Fluxo de funcionamento previsto

1.  O usuário envia uma mensagem pelo WhatsApp.
2.  O serviço identifica a conta FlorFin vinculada ao número.
3.  A mensagem é interpretada pela assistente.
4.  A Flor consulta os dados necessários por meio da API.
5.  Se houver dúvida, solicita esclarecimento.
6.  A Flor apresenta o lançamento para confirmação.
7.  Após a confirmação, a API registra a movimentação.
8.  A Flor informa o resultado ao usuário.
9.  O dashboard e o histórico refletem a movimentação registrada.

## 5. Arquitetura preliminar

A arquitetura deverá ser definida quando este ciclo for aprovado. Como
referência, poderá conter:

-   Integração com WhatsApp Business.
-   Serviço de recebimento de mensagens e webhooks.
-   Serviço de transcrição de áudio.
-   Modelo de inteligência artificial para interpretação.
-   Camada de validação das operações.
-   API autenticada da FlorFin.
-   Registro de eventos e tratamento de falhas.

A escolha de fornecedores, modelos de IA e serviços deverá considerar
custo, disponibilidade, privacidade, segurança e limites de uso.

## 6. Segurança e proteção de dados

O planejamento deverá contemplar: - Associação segura entre número de
telefone e conta. - Verificação de identidade e autorização. - Proteção
dos webhooks. - Controle contra repetição de mensagens e lançamentos
duplicados. - Registro de operações. - Tratamento seguro de áudios e
transcrições. - Limites para solicitações automatizadas. - Possibilidade
de desvincular o WhatsApp da conta. - Proteção dos dados financeiros
conforme a LGPD.

A assistente nunca deverá permitir que uma pessoa registre ou consulte
movimentações de outra conta.

## 7. Fora do escopo deste ciclo

Este documento não autoriza: - Integração com Open Finance. - Acesso
direto a contas bancárias. - Execução de pagamentos ou transferências. -
Movimentação de dinheiro. - Alteração de dados financeiros sem
autorização. - Disponibilização pública da assistente antes da validação
de segurança.

O foco será registrar e consultar informações dentro das permissões
concedidas pelo usuário.

## 8. Critérios de conclusão planejados

O ciclo poderá ser considerado concluído após validação de que:

-   O usuário consegue vincular seu WhatsApp à conta FlorFin.
-   Mensagens de texto são interpretadas corretamente nos cenários
    suportados.
-   Áudios podem ser transcritos e interpretados.
-   A assistente reconhece contas, cartões e categorias cadastrados.
-   Informações ambíguas geram pedidos de esclarecimento.
-   Operações são confirmadas antes do registro, conforme as regras
    definidas.
-   Os lançamentos são gravados na mesma estrutura financeira da
    aplicação.
-   Mensagens repetidas não geram lançamentos duplicados.
-   Os dados de diferentes usuários permanecem isolados.
-   Falhas de integração são tratadas sem perda ou duplicidade de
    movimentações.

## 9. Dependências

O início deste ciclo dependerá de: - Ciclo 1 concluído e validado. - API
da FlorFin documentada e estável. - Modelo de autenticação e vinculação
de usuários definido. - Escolha do provedor de WhatsApp. - Escolha dos
serviços de IA e transcrição. - Avaliação de custos. - Política de
privacidade e retenção de dados. - Aprovação explícita do início do
Ciclo 2.

## 10. Relação com o Ciclo 3

O Ciclo 2 deverá utilizar a estrutura financeira e a API da FlorFin. Ele
não deverá depender de integração bancária.

A eventual integração com instituições financeiras será tratada
separadamente no Ciclo 3.

**Este documento descreve exclusivamente o planejamento futuro do Ciclo
2. Não implementar durante o Ciclo 1.**
