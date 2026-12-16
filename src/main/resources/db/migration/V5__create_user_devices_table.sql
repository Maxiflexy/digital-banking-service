-- Create user_devices table
CREATE TABLE IF NOT EXISTS user_devices (
                                            id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    user_id VARCHAR(26) NOT NULL,
    device_fingerprint VARCHAR(64) NOT NULL,
    device_id VARCHAR(255),
    device_name VARCHAR(100) NOT NULL,
    device_type VARCHAR(50) NOT NULL,
    os_name VARCHAR(255) NOT NULL,
    os_version VARCHAR(50),
    browser_name VARCHAR(100),
    browser_version VARCHAR(50),
    user_agent VARCHAR(512),
    last_used_ip_address VARCHAR(45),
    status VARCHAR(25) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    verified_at TIMESTAMP WITH TIME ZONE,
    last_used_at TIMESTAMP WITH TIME ZONE,
    is_primary_device BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_user_devices_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_device_type CHECK (device_type IN ('MOBILE', 'TABLET', 'DESKTOP', 'WEB')),
    CONSTRAINT chk_device_status CHECK (status IN ('PENDING_VERIFICATION', 'VERIFIED', 'BLOCKED', 'REVOKED'))
    );

-- Composite unique constraint: same device can be used by multiple users,
-- but one user cannot register the same device twice
CREATE UNIQUE INDEX user_devices_user_device_unique ON user_devices(user_id, device_fingerprint) WHERE deleted = FALSE;

-- Indexes
CREATE INDEX idx_user_devices_user_id ON user_devices(user_id) WHERE deleted = FALSE;
CREATE INDEX idx_user_devices_fingerprint ON user_devices(device_fingerprint) WHERE deleted = FALSE;
CREATE INDEX idx_user_devices_status ON user_devices(status) WHERE deleted = FALSE;
CREATE INDEX idx_user_devices_is_primary ON user_devices(user_id, is_primary_device) WHERE deleted = FALSE AND is_primary_device = TRUE;
CREATE INDEX idx_user_devices_deleted ON user_devices(deleted);
CREATE INDEX idx_user_devices_created_at ON user_devices(created_at);
CREATE INDEX idx_user_devices_last_used ON user_devices(last_used_at) WHERE deleted = FALSE;
CREATE INDEX idx_user_devices_device_id ON user_devices(device_id) WHERE deleted = FALSE AND device_id IS NOT NULL;