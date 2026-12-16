ALTER TABLE vas_transactions ADD COLUMN biller_name VARCHAR(150);

-- Index to speed up the frequent-transactions query (user + type + status)
CREATE INDEX idx_vas_transactions_user_group_status
    ON vas_transactions (user_id, biller_group_slug, status);
