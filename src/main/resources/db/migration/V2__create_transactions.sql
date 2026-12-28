CREATE TABLE transactions (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    source_system_id    BIGINT        NOT NULL REFERENCES source_system (id),
    reference_id        VARCHAR(100)  NOT NULL,
    source_account      VARCHAR(34)   NOT NULL,
    destination_account VARCHAR(34)   NOT NULL,
    amount              NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    currency            VARCHAR(3)    NOT NULL,
    transaction_type    VARCHAR(20)   NOT NULL,
    status              VARCHAR(30)   NOT NULL,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uq_transactions_source_reference
        UNIQUE (source_system_id, reference_id)
);