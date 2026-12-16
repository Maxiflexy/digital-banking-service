CREATE TABLE fixed_deposit_investment (
    id                  VARCHAR(26)             PRIMARY KEY,
    version             TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE,
    deleted             BOOLEAN                 NOT NULL DEFAULT FALSE,
    created_by          VARCHAR(255),
    updated_by          VARCHAR(255),

    user_id             VARCHAR(26)             NOT NULL REFERENCES users(id),
    product_config_id   VARCHAR(26)             NOT NULL REFERENCES fixed_deposit_product_config(id),
    cp_id               VARCHAR(50)             NOT NULL,
    deal_id             VARCHAR(100),
    plan_name           VARCHAR(100)            NOT NULL,
    principal_amount    DECIMAL(19, 4)          NOT NULL,
    interest_rate       DECIMAL(7, 4)           NOT NULL,
    tax_rate            DECIMAL(7, 4)           NOT NULL,
    tenure_days         INT                     NOT NULL,
    start_date          DATE,
    maturity_date       DATE                    NOT NULL,
    settlement_account  VARCHAR(20)             NOT NULL,
    status              VARCHAR(30)             NOT NULL DEFAULT 'PENDING_APPROVAL',
    accrued_interest    DECIMAL(19, 4)          NOT NULL DEFAULT 0,
    net_interest        DECIMAL(19, 4)          NOT NULL DEFAULT 0,
    last_synced_at      TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_fdi_user_id ON fixed_deposit_investment(user_id);
CREATE INDEX idx_fdi_status  ON fixed_deposit_investment(status) WHERE deleted = FALSE;
