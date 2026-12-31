ALTER TABLE transactions
    ADD COLUMN failed_attempts INT NOT NULL DEFAULT 0,
    ADD COLUMN next_retry_at   TIMESTAMPTZ;