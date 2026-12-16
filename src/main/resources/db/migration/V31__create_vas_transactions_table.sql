CREATE TABLE vas_transactions (
    id                VARCHAR(26)    NOT NULL PRIMARY KEY,
    version           TIMESTAMPTZ    NOT NULL,
    created_at        TIMESTAMPTZ    NOT NULL,
    updated_at        TIMESTAMPTZ,
    deleted           BOOLEAN        NOT NULL DEFAULT FALSE,
    created_by        VARCHAR(26),
    updated_by        VARCHAR(26),

    user_id           VARCHAR(26)    NOT NULL,
    payment_reference VARCHAR(50)    NOT NULL UNIQUE,
    transaction_id    VARCHAR(100),
    biller_group_slug VARCHAR(50),
    biller_slug       VARCHAR(100),
    package_slug      VARCHAR(100),
    package_name      VARCHAR(150),
    customer_id       VARCHAR(100)   NOT NULL,
    phone_number      VARCHAR(20),
    amount            NUMERIC(19, 4) NOT NULL,
    convenience_fee   NUMERIC(19, 4),
    status            VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    status_code       VARCHAR(10),
    narration         VARCHAR(500),
    customer_message  VARCHAR(500),
    bypass            BOOLEAN        NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_vas_transactions_user_id ON vas_transactions (user_id);
CREATE INDEX idx_vas_transactions_payment_reference ON vas_transactions (payment_reference);
CREATE INDEX idx_vas_transactions_status ON vas_transactions (status);
