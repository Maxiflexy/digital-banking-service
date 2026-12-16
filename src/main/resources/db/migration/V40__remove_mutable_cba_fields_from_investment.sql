ALTER TABLE fixed_deposit_investment
    DROP COLUMN IF EXISTS principal_amount,
    DROP COLUMN IF EXISTS interest_rate,
    DROP COLUMN IF EXISTS tax_rate,
    DROP COLUMN IF EXISTS tenure_days,
    DROP COLUMN IF EXISTS start_date,
    DROP COLUMN IF EXISTS maturity_date,
    DROP COLUMN IF EXISTS accrued_interest,
    DROP COLUMN IF EXISTS net_interest;
