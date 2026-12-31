ALTER TABLE transactions ADD COLUMN processing_started_at TIMESTAMPTZ;
UPDATE transactions SET processing_started_at = now() WHERE status = 'PROCESSING';