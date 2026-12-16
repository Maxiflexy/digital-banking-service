CREATE TABLE investment_partial_withdrawal
(
    id                  VARCHAR(26)              NOT NULL,
    investment_id       VARCHAR(26)              NOT NULL REFERENCES fixed_deposit_investment (id),
    user_id             VARCHAR(26)              NOT NULL,
    amount              NUMERIC(19, 4)           NOT NULL,
    principal_after     NUMERIC(19, 4),
    reference           VARCHAR(200),
    withdrawal_date     DATE                     NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE,
    deleted             BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by          VARCHAR(26),
    updated_by          VARCHAR(26),
    version             TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_investment_partial_withdrawal_investment
    ON investment_partial_withdrawal (investment_id, withdrawal_date DESC) WHERE deleted = FALSE;
