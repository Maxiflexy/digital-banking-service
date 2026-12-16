CREATE TABLE contact_change_requests
(
    id            VARCHAR(26)              NOT NULL,
    user_id       VARCHAR(26)              NOT NULL REFERENCES users (id),
    change_type   VARCHAR(20)              NOT NULL,
    status        VARCHAR(20)              NOT NULL,
    new_value     VARCHAR(500),
    decline_note  VARCHAR(500),
    approver_id   VARCHAR(255),
    completed_at  TIMESTAMP WITH TIME ZONE,
    created_at    TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE,
    deleted       BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by    VARCHAR(26),
    updated_by    VARCHAR(26),
    version       TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_contact_change_requests_user_id ON contact_change_requests (user_id) WHERE deleted = FALSE;

-- At most one pending request per user per change type
CREATE UNIQUE INDEX uq_contact_change_requests_pending
    ON contact_change_requests (user_id, change_type)
    WHERE status = 'PENDING' AND deleted = FALSE;
