ALTER TABLE fixed_deposit_investment ADD COLUMN IF NOT EXISTS initial_principal_amount NUMERIC(19, 4);
ALTER TABLE fixed_deposit_investment ADD COLUMN IF NOT EXISTS start_date DATE;

ALTER TABLE investment_partial_withdrawal ADD COLUMN IF NOT EXISTS fees NUMERIC(19, 4);
ALTER TABLE investment_partial_withdrawal ADD COLUMN IF NOT EXISTS withholding_tax NUMERIC(19, 4);
