ALTER TABLE fixed_deposit_product_config
    ADD COLUMN penal_rate DECIMAL(7, 4) NOT NULL DEFAULT 0;
