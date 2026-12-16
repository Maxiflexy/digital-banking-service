CREATE TABLE IF NOT EXISTS system_configuration (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    config_key VARCHAR(255) UNIQUE NOT NULL,
    config_value TEXT NOT NULL,
    description TEXT,
    hidden TEXT,
    can_be_deleted BOOLEAN DEFAULT FALSE,
    can_be_updated BOOLEAN DEFAULT FALSE
    );

-- Add comment
COMMENT ON TABLE system_configuration IS 'System configuration key-value store with encryption support';

CREATE INDEX IF NOT EXISTS idx_system_config_key
    ON system_configuration(config_key)
    WHERE deleted = FALSE;

CREATE INDEX IF NOT EXISTS idx_system_config_deleted
    ON system_configuration(deleted);

CREATE INDEX IF NOT EXISTS idx_system_config_created_at
    ON system_configuration(created_at);