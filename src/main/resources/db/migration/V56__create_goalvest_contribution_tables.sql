CREATE TABLE goalvest_contribution_plan
(
    id                      VARCHAR(26)              NOT NULL,
    investment_id           VARCHAR(26)              NOT NULL REFERENCES fixed_deposit_investment (id),
    user_id                 VARCHAR(26)              NOT NULL,
    contribution_amount     NUMERIC(19, 4)           NOT NULL,
    target_amount           NUMERIC(19, 4)           NOT NULL,
    frequency               VARCHAR(10)              NOT NULL,
    day_of_week             VARCHAR(10),
    day_of_month            INTEGER,
    start_date              DATE                     NOT NULL,
    end_date                DATE                     NOT NULL,
    next_run_date           DATE,
    status                  VARCHAR(20)              NOT NULL DEFAULT 'ACTIVE',
    missed_count            INTEGER                  NOT NULL DEFAULT 0,
    successful_count        INTEGER                  NOT NULL DEFAULT 0,
    total_contributed       NUMERIC(19, 4)           NOT NULL DEFAULT 0,
    created_at              TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at              TIMESTAMP WITH TIME ZONE,
    deleted                 BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by              VARCHAR(26),
    updated_by              VARCHAR(26),
    version                 TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

CREATE UNIQUE INDEX uq_goalvest_plan_investment
    ON goalvest_contribution_plan (investment_id) WHERE deleted = FALSE;

-- The job's "what is due" query (filters on next_run_date, keyset-pages by id). Partial, so it
-- only ever holds active plans and stays small as plans complete.
CREATE INDEX idx_goalvest_plan_due
    ON goalvest_contribution_plan (next_run_date, id) WHERE status = 'ACTIVE' AND deleted = FALSE;

CREATE TABLE goalvest_contribution_run
(
    id              VARCHAR(26)              NOT NULL,
    plan_id         VARCHAR(26)              NOT NULL REFERENCES goalvest_contribution_plan (id),
    scheduled_date  DATE                     NOT NULL,
    amount          NUMERIC(19, 4)           NOT NULL,
    -- PROCESSING (attempt in flight), RETRY_PENDING (failed, will retry), SUCCESS,
    -- MISSED (outside catch-up window), FAILED (retries exhausted, needs manual processing)
    status          VARCHAR(15)              NOT NULL,
    attempt_count   INTEGER                  NOT NULL DEFAULT 0,
    cba_reference   VARCHAR(200),
    failure_reason  VARCHAR(500),
    executed_at     TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE,
    deleted         BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by      VARCHAR(26),
    updated_by      VARCHAR(26),
    version         TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- Idempotency: a given plan can only ever have one run per scheduled date,
-- regardless of restarts, retries or multiple job instances.
CREATE UNIQUE INDEX uq_goalvest_run_plan_date
    ON goalvest_contribution_run (plan_id, scheduled_date);
