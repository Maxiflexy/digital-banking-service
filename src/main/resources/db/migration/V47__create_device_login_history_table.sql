CREATE TABLE device_login_history (
    id VARCHAR(26) NOT NULL,
    version TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    user_id VARCHAR(26) NOT NULL,
    device_fingerprint VARCHAR(64) NOT NULL,
    ip_address VARCHAR(45),
    login_at TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_device_login_history_user_fingerprint
    ON device_login_history (user_id, device_fingerprint);

CREATE INDEX idx_device_login_history_login_at
    ON device_login_history (login_at DESC);
