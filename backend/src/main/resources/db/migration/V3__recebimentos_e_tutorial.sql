-- FlorFin — recebimento previsto nas contas, frequência quinzenal e tutorial de primeiro acesso.
-- Só acrescenta colunas e amplia restrições: nenhum dado existente é alterado, exceto marcar o
-- tutorial como já visto para quem já usa a aplicação.

-- Frequência quinzenal (a cada 14 dias) para lançamentos e parcelamentos.
alter table transactions drop constraint if exists transactions_frequency_check;
alter table transactions add constraint transactions_frequency_check
    check (frequency in ('UNICA', 'SEMANAL', 'QUINZENAL', 'MENSAL', 'ANUAL'));

alter table installment_plans drop constraint if exists installment_plans_frequency_check;
alter table installment_plans add constraint installment_plans_frequency_check
    check (frequency in ('SEMANAL', 'QUINZENAL', 'MENSAL', 'ANUAL'));

-- Recebimento regular da conta (ex.: salário todo dia 5). As ocorrências são receitas previstas
-- ligadas por income_series_id; só entram no saldo quando o recebimento é confirmado.
alter table accounts add column income_description varchar(120);
alter table accounts add column income_amount      numeric(14, 2) check (income_amount is null or income_amount > 0);
alter table accounts add column income_frequency   varchar(10)
    check (income_frequency is null or income_frequency in ('SEMANAL', 'QUINZENAL', 'MENSAL'));
alter table accounts add column income_first_date  date;
alter table accounts add column income_series_id   uuid;
alter table accounts add constraint accounts_income_complete check (
    (income_amount is null and income_frequency is null and income_first_date is null and income_series_id is null)
    or (income_amount is not null and income_frequency is not null and income_first_date is not null
        and income_series_id is not null));

-- Tutorial de primeiro acesso: quem já tinha conta não precisa vê-lo de novo.
alter table users add column tutorial_completed_at timestamptz;
update users set tutorial_completed_at = now();
