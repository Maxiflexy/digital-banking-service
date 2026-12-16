CREATE TABLE IF NOT EXISTS registration_sessions (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    session_reference VARCHAR(26) UNIQUE NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    current_step VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    bvn VARCHAR(11),
    nin VARCHAR(11),
    identity_type VARCHAR(10),
    otp_verified BOOLEAN NOT NULL DEFAULT FALSE,
    password_set BOOLEAN NOT NULL DEFAULT FALSE,
    identity_verified BOOLEAN NOT NULL DEFAULT FALSE,
    identity_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    selfie_verified BOOLEAN NOT NULL DEFAULT FALSE,
    transaction_pin_set BOOLEAN NOT NULL DEFAULT FALSE,
    dashboard_access_granted BOOLEAN NOT NULL DEFAULT FALSE,
    email_captured BOOLEAN NOT NULL DEFAULT FALSE,
    email_otp_verified BOOLEAN NOT NULL DEFAULT FALSE,
    user_id VARCHAR(26),
    session_type VARCHAR(30) NOT NULL DEFAULT 'NEW_CUSTOMER',

    CONSTRAINT chk_step CHECK (current_step IN (
        'PHONE_NUMBER_ENTRY',
        'OTP_VERIFICATION',
        'PASSWORD_SETUP',
        'EMAIL_CAPTURE',
        'EMAIL_OTP_VERIFICATION',
        'IDENTITY_VERIFICATION',
        'IDENTITY_CONFIRMATION',
        'SELFIE_VERIFICATION',
        'TRANSACTION_PIN_SETUP',
        'ACCOUNT_CREATION',
        'COMPLETED',
        'EXISTING_CUSTOMER_OTP_VERIFICATION',
        'EXISTING_CUSTOMER_PASSWORD_SETUP',
        'EXISTING_CUSTOMER_TRANSACTION_PIN_SETUP')
    ),
    CONSTRAINT chk_session_status CHECK (status IN (
        'IN_PROGRESS',
        'COMPLETED',
        'EXPIRED',
        'ABANDONED')
    ),
    CONSTRAINT chk_session_type CHECK (session_type IN ('NEW_CUSTOMER', 'EXISTING_CUSTOMER')),
    CONSTRAINT chk_identity_type CHECK (identity_type IS NULL OR identity_type IN ('NIN', 'BVN')),
    CONSTRAINT fk_reg_session_user FOREIGN KEY (user_id) REFERENCES users(id)
    );

-- Indexes
CREATE INDEX idx_reg_session_ref ON registration_sessions(session_reference) WHERE deleted = FALSE;
CREATE INDEX idx_reg_phone ON registration_sessions(phone_number) WHERE deleted = FALSE;
CREATE INDEX idx_reg_status ON registration_sessions(status) WHERE deleted = FALSE;
CREATE INDEX idx_reg_expires_at ON registration_sessions(expires_at);
CREATE INDEX idx_reg_deleted ON registration_sessions(deleted);
CREATE INDEX idx_reg_user_id ON registration_sessions(user_id) WHERE deleted = FALSE;
CREATE INDEX idx_reg_identity_type ON registration_sessions(identity_type) WHERE deleted = FALSE;
CREATE INDEX idx_reg_phone_status ON registration_sessions(phone_number, status) WHERE deleted = FALSE;
CREATE INDEX idx_reg_dashboard_access ON registration_sessions(dashboard_access_granted, status) WHERE deleted = FALSE AND dashboard_access_granted = TRUE;
