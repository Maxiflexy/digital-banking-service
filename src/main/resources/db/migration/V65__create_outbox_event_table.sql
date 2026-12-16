CREATE TABLE outbox_event
(
    id              VARCHAR(26)              NOT NULL,
    topic           VARCHAR(200)             NOT NULL,
    event_key       VARCHAR(200),
    payload         TEXT                     NOT NULL,
    status          VARCHAR(20)              NOT NULL DEFAULT 'NEW',
    attempts        INTEGER                  NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_error      VARCHAR(1000),
    sent_at         TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE,
    deleted         BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by      VARCHAR(26),
    updated_by      VARCHAR(26),
    version         TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

-- Rows still waiting to be sent; the relay polls this.
CREATE INDEX idx_outbox_event_pending
    ON outbox_event (created_at, id) WHERE status = 'NEW' AND deleted = FALSE;

-- Keeps events for the same key in order.
CREATE INDEX idx_outbox_event_pending_key
    ON outbox_event (event_key, created_at, id) WHERE status = 'NEW' AND deleted = FALSE;

CREATE INDEX idx_outbox_event_sent_at
    ON outbox_event (sent_at) WHERE status = 'SENT';
