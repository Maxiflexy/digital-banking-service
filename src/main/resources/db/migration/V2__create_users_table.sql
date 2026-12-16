-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    phone_number VARCHAR(15) UNIQUE NOT NULL,
    bvn VARCHAR(11) UNIQUE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    middle_name VARCHAR(100),
    email VARCHAR(255),
    date_of_birth DATE,
    gender VARCHAR(20),
    password VARCHAR(255),
    transaction_pin VARCHAR(255),
    passcode VARCHAR(255),
    nationality VARCHAR(100),
    state_of_origin VARCHAR(100),
    lga_of_origin VARCHAR(100),
    nin VARCHAR(11) UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    phone_verified BOOLEAN NOT NULL DEFAULT TRUE,
    bvn_verified BOOLEAN NOT NULL DEFAULT FALSE,
    nin_verified BOOLEAN NOT NULL DEFAULT FALSE,
    onboarding_complete BOOLEAN NOT NULL DEFAULT FALSE,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',

    CONSTRAINT chk_gender CHECK (gender IS NULL OR gender IN ('MALE', 'FEMALE'))
    );

-- Indexes
CREATE INDEX idx_users_phone ON users(phone_number) WHERE deleted = FALSE;
CREATE INDEX idx_users_bvn ON users(bvn) WHERE deleted = FALSE;
CREATE INDEX idx_users_nin ON users(nin) WHERE deleted = FALSE;
CREATE UNIQUE INDEX idx_users_email_verified ON users(email) WHERE email_verified = TRUE AND deleted = FALSE;
CREATE INDEX idx_users_email ON users(email) WHERE deleted = FALSE;
CREATE INDEX idx_users_status ON users(status) WHERE deleted = FALSE;
CREATE INDEX idx_users_deleted ON users(deleted);
CREATE INDEX idx_users_created_at ON users(created_at);
CREATE INDEX idx_users_role ON users(role) WHERE deleted = FALSE;
CREATE INDEX idx_users_phone_status ON users(phone_number, status) WHERE deleted = FALSE;
CREATE INDEX idx_users_onboarding ON users(onboarding_complete) WHERE deleted = FALSE AND onboarding_complete = FALSE;
CREATE INDEX idx_users_identity_duplicate_check ON users(first_name, last_name, date_of_birth)
WHERE deleted = FALSE AND first_name IS NOT NULL AND last_name IS NOT NULL AND date_of_birth IS NOT NULL;
CREATE INDEX idx_users_identity_verified ON users(bvn_verified, nin_verified) WHERE deleted = FALSE;