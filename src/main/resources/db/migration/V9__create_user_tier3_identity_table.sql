CREATE TABLE user_tier3_identity
(
    id                  VARCHAR(26)              NOT NULL,
    user_id             VARCHAR(26)              NOT NULL REFERENCES users (id),
    is_politician       BOOLEAN                  DEFAULT FALSE,
    identity_type       VARCHAR(50),
    identity_number     VARCHAR(100),
    date_of_issuance    DATE,
    date_of_expiry      DATE,
    document_file_name  VARCHAR(255),
    document_file_url   VARCHAR(500),
    document_cache_key  VARCHAR(255),
    created_at          TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE,
    deleted             BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by          VARCHAR(26),
    updated_by          VARCHAR(26),
    version             TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_tier3_identity_user_id ON user_tier3_identity (user_id) WHERE deleted = FALSE;
CREATE INDEX idx_tier3_identity_identity_type ON user_tier3_identity (identity_type) WHERE deleted = FALSE;
CREATE INDEX idx_tier3_identity_deleted ON user_tier3_identity (deleted);
