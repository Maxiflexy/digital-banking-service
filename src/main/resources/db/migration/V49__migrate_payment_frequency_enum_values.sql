UPDATE fixed_deposit_investment SET payment_frequency = 'MONTHLY' WHERE payment_frequency = 'WEEKLY';
UPDATE fixed_deposit_investment SET payment_frequency = 'SEMI_ANNUALLY' WHERE payment_frequency = 'SEMI_ANNUAL';
