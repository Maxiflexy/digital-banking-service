ALTER TABLE fixed_deposit_investment
    ADD COLUMN interest_rate NUMERIC(7, 4);

-- Best-effort backfill: existing rows get their product config's current rate.
UPDATE fixed_deposit_investment i
SET interest_rate = c.interest_rate
FROM fixed_deposit_product_config c
WHERE i.product_config_id = c.id;
