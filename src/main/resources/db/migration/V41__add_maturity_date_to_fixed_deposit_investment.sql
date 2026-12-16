ALTER TABLE fixed_deposit_investment
    ADD COLUMN IF NOT EXISTS maturity_date DATE;
