CREATE TABLE user_beneficiaries
(
    id             VARCHAR(26)              NOT NULL,
    user_id        VARCHAR(26)              NOT NULL REFERENCES users (id),
    account_number VARCHAR(20)              NOT NULL,
    account_name   VARCHAR(200)             NOT NULL,
    product_type   VARCHAR(20)              NOT NULL DEFAULT 'SAVINGS',
    currency       VARCHAR(10)              NOT NULL DEFAULT 'NGN',
    bank_name      VARCHAR(100)             NOT NULL DEFAULT 'FundQuest',
    created_at     TIMESTAMP WITH TIME ZONE          DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE,
    deleted        BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by     VARCHAR(26),
    updated_by     VARCHAR(26),
    version        TIMESTAMP WITH TIME ZONE          DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_beneficiary_product_type CHECK (product_type IN ('SAVINGS', 'CURRENT', 'FIXED_DEPOSIT', 'DOMICILIARY')),
    CONSTRAINT chk_beneficiary_currency CHECK (currency IN ('NGN', 'USD', 'GBP', 'EUR', 'GHS'))
);

CREATE UNIQUE INDEX idx_user_beneficiaries_user_account_bank_unique
    ON user_beneficiaries (user_id, account_number, bank_name) WHERE deleted = FALSE;

CREATE INDEX idx_user_beneficiaries_user_id
    ON user_beneficiaries (user_id) WHERE deleted = FALSE;

CREATE INDEX idx_user_beneficiaries_account_number
    ON user_beneficiaries (account_number) WHERE deleted = FALSE;

CREATE INDEX idx_user_beneficiaries_bank_name
    ON user_beneficiaries (bank_name) WHERE deleted = FALSE;

CREATE INDEX idx_user_beneficiaries_account_name
    ON user_beneficiaries (account_name) WHERE deleted = FALSE;

CREATE INDEX idx_user_beneficiaries_user_product_type
    ON user_beneficiaries (user_id, product_type) WHERE deleted = FALSE;

CREATE INDEX idx_user_beneficiaries_user_currency
    ON user_beneficiaries (user_id, currency) WHERE deleted = FALSE;

CREATE INDEX idx_user_beneficiaries_deleted
    ON user_beneficiaries (deleted);
