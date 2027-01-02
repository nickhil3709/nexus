CREATE TABLE status_changes (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transaction_id BIGINT      NOT NULL REFERENCES transactions (id),
    status         VARCHAR(30) NOT NULL,
    changed_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_status_changes_transaction ON status_changes (transaction_id);

INSERT INTO status_changes (transaction_id, status, changed_at)
SELECT id, 'RECEIVED', created_at FROM transactions;