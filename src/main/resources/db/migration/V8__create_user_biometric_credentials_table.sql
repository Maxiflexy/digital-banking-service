-- Create user_biometric_credentials table
CREATE TABLE IF NOT EXISTS user_biometric_credentials (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    user_id VARCHAR(26) NOT NULL,
    device_fingerprint VARCHAR(64) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    last_used_at TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_biometric_credentials_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_biometric_token_hash UNIQUE (token_hash)
);

-- Only one active (enabled) credential per user at a time
CREATE UNIQUE INDEX uq_biometric_credentials_user_enabled
    ON user_biometric_credentials(user_id)
    WHERE deleted = FALSE AND enabled = TRUE;

-- Indexes
CREATE INDEX idx_biometric_credentials_user_id ON user_biometric_credentials(user_id) WHERE deleted = FALSE;
CREATE INDEX idx_biometric_credentials_token_hash ON user_biometric_credentials(token_hash) WHERE deleted = FALSE;
CREATE INDEX idx_biometric_credentials_enabled ON user_biometric_credentials(user_id, enabled) WHERE deleted = FALSE;
CREATE INDEX idx_biometric_credentials_expires_at ON user_biometric_credentials(expires_at) WHERE deleted = FALSE;
