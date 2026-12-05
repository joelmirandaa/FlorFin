-- Bloqueia o acesso às tabelas por APIs automáticas do provedor de banco (ex.: Data API do Supabase).
-- A API do FlorFin conecta como dona das tabelas e não é afetada pelo RLS; sem políticas, qualquer
-- outro papel fica sem acesso.
alter table users enable row level security;
alter table password_reset_tokens enable row level security;
alter table categories enable row level security;
alter table accounts enable row level security;
alter table cards enable row level security;
alter table installment_plans enable row level security;
alter table transactions enable row level security;
alter table invoice_payments enable row level security;
