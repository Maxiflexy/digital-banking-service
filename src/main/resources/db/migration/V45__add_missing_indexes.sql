-- Critical: account-number login does a full table scan without this index
CREATE INDEX idx_users_cba_customer_id
    ON users (cba_customer_id)
    WHERE deleted = FALSE
      AND cba_customer_id IS NOT NULL;

-- Composite index for manage-devices query (user_id + status filter)
CREATE INDEX idx_user_devices_user_status
    ON user_devices (user_id, status)
    WHERE deleted = FALSE;

-- Covering index for VAS history ordered by created_at DESC
CREATE INDEX idx_vas_transactions_user_created
    ON vas_transactions (user_id, created_at DESC);

-- Composite index for FD interest accrual date-range queries
CREATE INDEX idx_fdia_investment_accrual_date
    ON fixed_deposit_interest_accrual (investment_id, accrual_date);
