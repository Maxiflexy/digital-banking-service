ALTER TABLE fixed_deposit_investment
    ADD COLUMN IF NOT EXISTS investment_id VARCHAR(100),
    ADD COLUMN IF NOT EXISTS cba_transaction_reference VARCHAR(200);
