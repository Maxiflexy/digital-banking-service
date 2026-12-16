ALTER TABLE users
    ADD COLUMN IF NOT EXISTS cba_customer_id   INTEGER,
    ADD COLUMN IF NOT EXISTS cba_customer_code VARCHAR(50);
