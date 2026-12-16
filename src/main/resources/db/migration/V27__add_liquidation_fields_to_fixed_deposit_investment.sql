ALTER TABLE fixed_deposit_investment
    ADD COLUMN liquidation_date        DATE,
    ADD COLUMN liquidation_payout      DECIMAL(19, 4),
    ADD COLUMN liquidation_penal_amount DECIMAL(19, 4),
    ADD COLUMN liquidation_wht_amount  DECIMAL(19, 4);
