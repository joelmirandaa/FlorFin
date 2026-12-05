# FlorFin — Ciclo 1: Regras financeiras implementadas

**Tipo de documento:** Especificação das regras (item 3 do [planejamento do Ciclo 1](ciclo-1-mvp.md))\
**Projeto:** FlorFin\
**Versão:** 1.1\
**Código:** `backend/src/main/java/br/com/florfin/finance/Ledger.java` e `card/InvoiceCycle.java`\
**Testes:** `LedgerTest`, `InvoiceCycleTest`, `InstallmentSplitTest` e `ApiIntegrationTest`

> Estas são as regras adotadas na primeira implementação. Qualquer mudança deve vir acompanhada de um teste que a
> descreva.

## 1. Saldo atual, saldo projetado e disponível para gastar

- **Saldo de uma conta** = saldo informado pelo usuário + receitas recebidas − despesas pagas − faturas pagas por essa
  conta, contando só o que foi concluído **na data do saldo informado ou depois**. O que aconteceu antes já está dentro
  do saldo informado e não é contado de novo.
- **Saldo atual** = soma dos saldos das contas ativas. Contas arquivadas ficam de fora.
- **Saldo projetado em uma data** = saldo atual + receitas previstas − despesas pendentes − faturas não pagas, com data
  até aquele dia.
- **Disponível para gastar** = saldo atual − tudo o que ainda precisa ser pago até o fim do mês (despesas pendentes,
  atrasadas e faturas em aberto). **Receitas previstas não entram**: só contam depois de recebidas. Ex.: saldo
  R$ 1.500,00 e R$ 200,00 comprometidos → R$ 1.300,00 disponíveis. (Até a versão 1.0, era o menor saldo projetado do
  mês, que contava receitas futuras.)
- **Dívidas e despesas do mês** (painel) = o mesmo total comprometido, incluindo atrasos de meses anteriores.
- O saldo de cada conta é **sempre calculado** a partir dos lançamentos, nunca guardado. Por isso pagar, desfazer o
  pagamento, editar o valor ou a conta, ou excluir um lançamento ajusta o saldo sozinho: não existe estorno à parte que
  possa ficar esquecido, e a mesma movimentação nunca é contada duas vezes.
- A tela deixa claro que o saldo é o informado pelo usuário, e não o saldo real do banco.

## 2. Receitas e despesas

| Situação mostrada | Quando |
|---|---|
| Prevista | Receita ainda não recebida |
| Recebida | Receita marcada como recebida |
| Pendente | Despesa ainda não paga, com vencimento hoje ou depois |
| Atrasada | Despesa não paga com vencimento antes de hoje |
| Paga | Despesa marcada como paga |
| No cartão | Compra feita no cartão de crédito |

- Marcar como paga ou recebida exige a **conta** e uma **data que não seja no futuro**. O valor efetivo pode ser
  diferente do previsto.
- Uma despesa pendente sai da projeção e entra no saldo atual quando é paga: o mesmo compromisso nunca é descontado
  duas vezes.
- **Atrasos continuam comprometendo o saldo:** na projeção, uma despesa atrasada é tratada como se vencesse hoje.
- É possível reabrir um lançamento concluído (desfazer o pagamento ou o recebimento): o valor volta para a conta.
- Um lançamento concluído não pode ficar sem conta: o valor sumiria do saldo.
- Excluir um lançamento pago ou recebido tira o efeito dele do saldo da conta. A tela avisa antes de confirmar.
- Parcelas não são excluídas uma a uma: a exclusão de uma parcela (pela lista ou pela edição) exclui o parcelamento.

## 3. Recorrência

- Lançamentos que se repetem geram as ocorrências dos **próximos 12 meses** (semanal: 52 semanas; quinzenal, a cada
  14 dias: 26 ocorrências; anual: 3 anos), ligadas pelo mesmo `seriesId`.
- Datas mensais partem sempre da data original: um lançamento no dia 31 cai no último dia dos meses mais curtos e volta
  ao dia 31 quando o mês tem 31 dias.
- Editar ou excluir pode valer para **só este** lançamento ou para **este e os próximos ainda pendentes**. Ocorrências
  futuras que já foram pagas ou recebidas ficam no histórico.
- **Pendente:** estender a série automaticamente quando o horizonte de 12 meses estiver acabando.

## 3.1. Recebimento regular da conta

- A conta pode ter um **recebimento previsto**: avulso (uma receita prevista numa data) ou **regular** (semanal,
  quinzenal ou mensal; ex.: salário de R$ 1.500,00 todo dia 5).
- O recebimento regular gera receitas **previstas** na conta, pela mesma regra de recorrência. Elas aparecem em
  "Receitas previstas" e **não aumentam o saldo** até o recebimento ser confirmado.
- O primeiro recebimento precisa ser a partir da data do saldo informado: o que entrou antes já está nesse saldo.
- Alterar o recebimento refaz só as previsões futuras ainda pendentes, a partir do dia seguinte à última ocorrência
  mantida (recebida ou atrasada): nada se repete na mesma data. Encerrar o recebimento remove as previsões futuras.
- Uma conta com pagamento ou recebimento confirmado (ou fatura paga por ela) **não pode ser excluída**, só arquivada,
  para preservar o histórico e os saldos passados. Sem movimentações, excluir a conta leva junto as previsões dela.

## 4. Cartões de crédito

- A fatura é identificada pelo **mês em que fecha**.
- Compras feitas **antes** do dia de fechamento entram na fatura do mesmo mês. Compras **no dia do fechamento ou
  depois** entram na fatura do mês seguinte.
- Se o dia de vencimento é maior que o de fechamento, a fatura vence no mesmo mês em que fecha; senão, no mês seguinte.
- Dias que não existem no mês (ex.: 31 em fevereiro) viram o último dia do mês.
- **Compras no cartão não mexem no saldo das contas.** Só o **pagamento da fatura** sai de uma conta, na data em que foi
  pago. Assim a compra não é contada duas vezes.
- Situação da fatura: **aberta** (antes do fechamento), **fechada** (fechou e não venceu), **atrasada** (venceu sem
  pagamento) e **paga**.
- Pagar a fatura registra o valor total dela. O pagamento pode ser desfeito.
- **Limite disponível** = limite total − tudo o que ainda não foi pago no cartão, inclusive parcelas futuras.
- Mudar o dia de fechamento vale para compras novas: as já lançadas continuam na fatura em que foram registradas.
- **Parcelas futuras** (painel e tela de cartões) = parcelas em faturas depois da fatura mostrada, ainda não pagas.

## 5. Parcelamentos

- O total é dividido em parcelas iguais arredondadas para baixo; a diferença de centavos vai para a **última parcela**.
  Ex.: R$ 100,00 em 3x = 33,33 + 33,33 + 33,34.
- No cartão, a primeira parcela entra na fatura da data da compra e cada parcela seguinte na fatura do mês seguinte.
  Parcelas no cartão são sempre mensais.
- Fora do cartão, cada parcela é uma despesa (ou receita) pendente com a sua data.
- Uma parcela no cartão conta como paga quando a fatura em que ela está é paga.
- Parcelas não são excluídas uma a uma: exclui-se o parcelamento inteiro.

## 6. Resumo do mês, relatórios e histórico

- O resumo do mês usa a **data de vencimento**. Compras no cartão entram pelo valor da **fatura que vence no mês**,
  nunca compra a compra.
- **Total comprometido** = tudo o que ainda falta pagar até o fim do mês, incluindo atrasos de meses anteriores.
- Nos relatórios por categoria, cada compra aparece **uma vez**, pela data em que foi feita.
- A virada do mês não apaga nada: o histórico é calculado a partir dos lançamentos guardados.

## 7. Isolamento dos dados

- Toda consulta filtra pelo usuário autenticado, obtido da sessão (`CurrentUser`), nunca de um identificador enviado
  pelo frontend.
- Contas, cartões e categorias citados numa requisição são conferidos antes de serem usados (`OwnedRefs`): ninguém
  consegue lançar usando a conta de outra pessoa.
