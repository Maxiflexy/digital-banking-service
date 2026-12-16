ALTER TABLE vas_transactions
    ADD COLUMN IF NOT EXISTS customer_name VARCHAR(200);
