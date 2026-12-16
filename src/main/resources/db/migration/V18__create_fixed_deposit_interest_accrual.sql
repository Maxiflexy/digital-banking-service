CREATE TABLE fixed_deposit_interest_accrual (
    id                  VARCHAR(26)             PRIMARY KEY,
    version             TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE,
    deleted             BOOLEAN                 NOT NULL DEFAULT FALSE,
    created_by          VARCHAR(255),
    updated_by          VARCHAR(255),

    investment_id       VARCHAR(26)             NOT NULL REFERENCES fixed_deposit_investment(id),
    accrual_date        DATE                    NOT NULL,
    daily_interest      DECIMAL(19, 4)          NOT NULL,
    tax_deducted        DECIMAL(19, 4)          NOT NULL,
    net_daily_interest  DECIMAL(19, 4)          NOT NULL,
    running_total       DECIMAL(19, 4)          NOT NULL,

    UNIQUE (investment_id, accrual_date)
);

CREATE INDEX idx_fdia_investment_id ON fixed_deposit_interest_accrual(investment_id);
