-- Replaces the single-column idx_fdi_user_id; the composite prefix serves all user_id-only lookups
-- and additionally covers the (user_id, product_type, ORDER BY created_at) dashboard query
DROP INDEX IF EXISTS idx_fdi_user_id;
CREATE INDEX idx_fdi_user_id_product_type_created_at
    ON fixed_deposit_investment(user_id, product_type, created_at DESC)
    WHERE deleted = FALSE;

-- Covers the background-job maturity scan: status = ACTIVE AND maturity_date <= today
CREATE INDEX idx_fdi_status_maturity_date
    ON fixed_deposit_investment(status, maturity_date)
    WHERE deleted = FALSE;

-- Covers all active-config lookups on fixed_deposit_product_config (no indexes existed before)
CREATE INDEX idx_fdpc_active_tenor
    ON fixed_deposit_product_config(is_active, min_tenor_days, max_tenor_days)
    WHERE is_active = TRUE;
