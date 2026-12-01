CREATE TABLE upi_transactions (
    id              BIGSERIAL,
    transaction_ref VARCHAR(35)    NOT NULL,
    account_id      VARCHAR(30)    NOT NULL,
    payer_vpa       VARCHAR(100)   NOT NULL,
    payee_vpa       VARCHAR(100)   NOT NULL,
    amount          NUMERIC(15, 2) NOT NULL CHECK (amount > 0),
    type            VARCHAR(10)    NOT NULL CHECK (type IN ('DEBIT', 'CREDIT')),
    status          VARCHAR(10)    NOT NULL CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED', 'REVERSED')),
    remarks         VARCHAR(100),
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now(),
    PRIMARY KEY (id, created_at),
    UNIQUE (transaction_ref, created_at)
) PARTITION BY RANGE (created_at);

CREATE TABLE upi_transactions_2026_09 PARTITION OF upi_transactions
    FOR VALUES FROM ('2026-09-01 00:00:00+05:30') TO ('2026-10-01 00:00:00');

CREATE TABLE upi_transactions_2026_10 PARTITION OF upi_transactions
    FOR VALUES FROM ('2026-10-01 00:00:00+05:30') TO ('2026-11-01 00:00:00');

CREATE TABLE upi_transactions_2026_11 PARTITION OF upi_transactions
    FOR VALUES FROM ('2026-11-01 00:00:00+05:30') TO ('2026-12-01 00:00:00');

CREATE TABLE upi_transactions_2026_12 PARTITION OF upi_transactions
    FOR VALUES FROM ('2026-12-01 00:00:00+05:30') TO ('2027-01-01 00:00:00');

CREATE TABLE upi_transactions_default PARTITION OF upi_transactions DEFAULT;

CREATE INDEX idx_upi_txn_account_created
    ON upi_transactions (account_id, created_at DESC, id DESC)
    INCLUDE (amount);
