ALTER TABLE fixed_deposit_investment
    ADD COLUMN interest_at_maturity BOOLEAN NOT NULL DEFAULT FALSE;
