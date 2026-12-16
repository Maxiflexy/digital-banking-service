ALTER TABLE vas_transactions
    ADD COLUMN IF NOT EXISTS customer_address VARCHAR(500);
