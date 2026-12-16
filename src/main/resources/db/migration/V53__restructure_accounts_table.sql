-- accounts is now a local mirror of account-service data (synced via Kafka).
-- A user may own several accounts, so user_id is no longer unique.
ALTER TABLE accounts DROP CONSTRAINT IF EXISTS accounts_user_id_key;

-- Balances and limits are owned by the account service / CBA.
ALTER TABLE accounts DROP CONSTRAINT IF EXISTS chk_balance;
ALTER TABLE accounts DROP COLUMN IF EXISTS balance;
ALTER TABLE accounts DROP COLUMN IF EXISTS daily_transaction_limit;
ALTER TABLE accounts DROP COLUMN IF EXISTS monthly_transaction_limit;

ALTER TABLE accounts ADD COLUMN IF NOT EXISTS account_type VARCHAR(20) NOT NULL DEFAULT 'QUEST_PAY';
ALTER TABLE accounts ADD CONSTRAINT chk_account_type CHECK (account_type IN ('QUEST_PAY', 'GOAL_VEST'));

-- Keep tier values aligned with account-service (adds CORPORATE).
ALTER TABLE accounts DROP CONSTRAINT IF EXISTS chk_tier;
ALTER TABLE accounts ADD CONSTRAINT chk_tier CHECK (tier IN ('TIER_1', 'TIER_2', 'TIER_3', 'CORPORATE'));
