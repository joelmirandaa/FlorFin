-- FlorFin — Ciclo 1: esquema inicial
-- Valores monetários em NUMERIC(14, 2). Todas as tabelas de dados financeiros têm user_id
-- e toda consulta da aplicação filtra por ele.

CREATE TABLE users (
    id              UUID PRIMARY KEY,
    name            VARCHAR(120)  NOT NULL,
    email           VARCHAR(254)  NOT NULL,
    password_hash   VARCHAR(100)  NOT NULL,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX ux_users_email ON users (lower(email));

CREATE TABLE password_reset_tokens (
    id              UUID PRIMARY KEY,
    user_id         UUID          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash      VARCHAR(64)   NOT NULL UNIQUE,
    expires_at      TIMESTAMPTZ   NOT NULL,
    used_at         TIMESTAMPTZ
);

CREATE TABLE categories (
    id              UUID PRIMARY KEY,
    user_id         UUID          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name            VARCHAR(60)   NOT NULL,
    kind            VARCHAR(10)   NOT NULL CHECK (kind IN ('RECEITA', 'DESPESA'))
);

CREATE INDEX ix_categories_user ON categories (user_id);

CREATE TABLE accounts (
    id              UUID PRIMARY KEY,
    user_id         UUID          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name            VARCHAR(80)   NOT NULL,
    institution     VARCHAR(80),
    type            VARCHAR(20)   NOT NULL CHECK (type IN ('CORRENTE', 'POUPANCA', 'DINHEIRO', 'OUTRA')),
    initial_balance NUMERIC(14, 2) NOT NULL,
    balance_date    DATE          NOT NULL,
    archived        BOOLEAN       NOT NULL DEFAULT FALSE
);

CREATE INDEX ix_accounts_user ON accounts (user_id);

CREATE TABLE cards (
    id                  UUID PRIMARY KEY,
    user_id             UUID          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name                VARCHAR(80)   NOT NULL,
    institution         VARCHAR(80),
    credit_limit        NUMERIC(14, 2) NOT NULL,
    closing_day         INTEGER       NOT NULL CHECK (closing_day BETWEEN 1 AND 31),
    due_day             INTEGER       NOT NULL CHECK (due_day BETWEEN 1 AND 31),
    payment_account_id  UUID          REFERENCES accounts (id) ON DELETE SET NULL,
    archived            BOOLEAN       NOT NULL DEFAULT FALSE
);

CREATE INDEX ix_cards_user ON cards (user_id);

CREATE TABLE installment_plans (
    id              UUID PRIMARY KEY,
    user_id         UUID          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    kind            VARCHAR(10)   NOT NULL CHECK (kind IN ('RECEITA', 'DESPESA')),
    description     VARCHAR(120)  NOT NULL,
    total_amount    NUMERIC(14, 2) NOT NULL CHECK (total_amount > 0),
    installments    INTEGER       NOT NULL CHECK (installments BETWEEN 2 AND 120),
    first_date      DATE          NOT NULL,
    frequency       VARCHAR(10)   NOT NULL CHECK (frequency IN ('SEMANAL', 'MENSAL', 'ANUAL')),
    account_id      UUID          REFERENCES accounts (id) ON DELETE SET NULL,
    card_id         UUID          REFERENCES cards (id) ON DELETE CASCADE,
    category_id     UUID          REFERENCES categories (id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX ix_installment_plans_user ON installment_plans (user_id);

CREATE TABLE transactions (
    id                  UUID PRIMARY KEY,
    user_id             UUID          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    kind                VARCHAR(10)   NOT NULL CHECK (kind IN ('RECEITA', 'DESPESA')),
    description         VARCHAR(120)  NOT NULL,
    amount              NUMERIC(14, 2) NOT NULL CHECK (amount > 0),
    due_date            DATE          NOT NULL,
    status              VARCHAR(10)   NOT NULL CHECK (status IN ('PENDENTE', 'CONCLUIDA')),
    settled_date        DATE,
    frequency           VARCHAR(10)   NOT NULL CHECK (frequency IN ('UNICA', 'SEMANAL', 'MENSAL', 'ANUAL')),
    series_id           UUID,
    account_id          UUID          REFERENCES accounts (id) ON DELETE SET NULL,
    card_id             UUID          REFERENCES cards (id) ON DELETE CASCADE,
    invoice_month       DATE,
    category_id         UUID          REFERENCES categories (id) ON DELETE SET NULL,
    installment_plan_id UUID          REFERENCES installment_plans (id) ON DELETE CASCADE,
    installment_number  INTEGER,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CHECK (card_id IS NULL OR (kind = 'DESPESA' AND invoice_month IS NOT NULL)),
    CHECK (status = 'PENDENTE' OR settled_date IS NOT NULL)
);

CREATE INDEX ix_transactions_user_date ON transactions (user_id, due_date);
CREATE INDEX ix_transactions_series ON transactions (series_id);
CREATE INDEX ix_transactions_card_invoice ON transactions (card_id, invoice_month);

CREATE TABLE invoice_payments (
    id              UUID PRIMARY KEY,
    user_id         UUID          NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    card_id         UUID          NOT NULL REFERENCES cards (id) ON DELETE CASCADE,
    invoice_month   DATE          NOT NULL,
    amount          NUMERIC(14, 2) NOT NULL CHECK (amount > 0),
    paid_date       DATE          NOT NULL,
    account_id      UUID          REFERENCES accounts (id) ON DELETE SET NULL,
    UNIQUE (card_id, invoice_month)
);

CREATE INDEX ix_invoice_payments_user ON invoice_payments (user_id);
