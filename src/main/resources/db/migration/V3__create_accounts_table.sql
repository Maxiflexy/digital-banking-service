CREATE TABLE IF NOT EXISTS accounts (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    user_id VARCHAR(26) UNIQUE NOT NULL,
    account_number VARCHAR(10) UNIQUE,
    account_name VARCHAR(200) NOT NULL DEFAULT 'Account Holder',
    balance DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    tier VARCHAR(20) NOT NULL DEFAULT 'TIER_1',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    daily_transaction_limit DECIMAL(19,2),
    monthly_transaction_limit DECIMAL(19,2),

    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_tier CHECK (tier IN ('TIER_1', 'TIER_2', 'TIER_3')),
    CONSTRAINT chk_balance CHECK (balance >= 0)
    );

-- Indexes
CREATE INDEX idx_accounts_user_id ON accounts(user_id) WHERE deleted = FALSE;
CREATE INDEX idx_accounts_number ON accounts(account_number) WHERE deleted = FALSE;
CREATE INDEX idx_accounts_status ON accounts(status) WHERE deleted = FALSE;
CREATE INDEX idx_accounts_deleted ON accounts(deleted);
