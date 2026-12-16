CREATE TABLE investment_liquidation_request
(
    id                    VARCHAR(26)              NOT NULL,
    investment_id         VARCHAR(26)              NOT NULL REFERENCES fixed_deposit_investment (id),
    user_id               VARCHAR(26)              NOT NULL,
    liquidation_type      VARCHAR(20)              NOT NULL,
    status                VARCHAR(20)              NOT NULL,
    amount                NUMERIC(19, 4),
    failure_reason        VARCHAR(500),
    transaction_reference VARCHAR(200),
    resolved_at           TIMESTAMP WITH TIME ZONE,
    created_at            TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at            TIMESTAMP WITH TIME ZONE,
    deleted               BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by            VARCHAR(26),
    updated_by            VARCHAR(26),
    version               TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_investment_liquidation_request_investment
    ON investment_liquidation_request (investment_id, created_at DESC) WHERE deleted = FALSE;

CREATE UNIQUE INDEX uq_investment_liquidation_request_pending
    ON investment_liquidation_request (investment_id) WHERE status = 'PENDING' AND deleted = FALSE;
