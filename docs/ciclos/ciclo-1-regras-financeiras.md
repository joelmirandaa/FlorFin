# FlorFin — Ciclo 1: Regras financeiras implementadas

**Tipo de documento:** Especificação das regras (item 3 do [planejamento do Ciclo 1](ciclo-1-mvp.md))\
**Projeto:** FlorFin\
**Versão:** 1.0\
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
- **Disponível para gastar** = o **menor** saldo projetado entre hoje e o último dia do mês. Gastar mais do que isso
  deixaria o saldo negativo em algum dia do mês, mesmo que o saldo do fim do mês seja positivo.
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
- É possível reabrir um lançamento concluído.

## 3. Recorrência

- Lançamentos que se repetem geram as ocorrências dos **próximos 12 meses** (semanal: 52 semanas; anual: 3 anos),
  ligadas pelo mesmo `seriesId`.
- Datas mensais partem sempre da data original: um lançamento no dia 31 cai no último dia dos meses mais curtos e volta
  ao dia 31 quando o mês tem 31 dias.
- Editar ou excluir pode valer para **só este** lançamento ou para **este e os próximos ainda pendentes**.
- **Pendente:** estender a série automaticamente quando o horizonte de 12 meses estiver acabando.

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
