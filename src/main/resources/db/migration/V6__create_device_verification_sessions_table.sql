-- Create device_verification_sessions table
CREATE TABLE IF NOT EXISTS device_verification_sessions (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    session_reference VARCHAR(26) UNIQUE NOT NULL,
    user_id VARCHAR(26) NOT NULL,
    device_fingerprint VARCHAR(64) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    otp_sent BOOLEAN NOT NULL DEFAULT FALSE,
    otp_sent_at TIMESTAMP WITH TIME ZONE,
    verified_at TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT fk_device_verification_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_device_verification_status CHECK (status IN ('PENDING', 'OTP_SENT', 'VERIFIED', 'EXPIRED'))
    );

-- Indexes
CREATE INDEX idx_device_ver_sessions_user_id ON device_verification_sessions(user_id) WHERE deleted = FALSE;
CREATE INDEX idx_device_ver_sessions_status ON device_verification_sessions(status) WHERE deleted = FALSE;
CREATE INDEX idx_device_ver_sessions_expires_at ON device_verification_sessions(expires_at);
CREATE INDEX idx_device_ver_sessions_deleted ON device_verification_sessions(deleted);
CREATE INDEX idx_device_ver_sessions_session_ref ON device_verification_sessions(session_reference) WHERE deleted = FALSE;