ALTER TABLE user_beneficiaries
    ADD COLUMN favourite BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX idx_user_beneficiaries_user_favourite
    ON user_beneficiaries (user_id, favourite) WHERE deleted = FALSE;
