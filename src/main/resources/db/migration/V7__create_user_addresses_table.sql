CREATE TABLE IF NOT EXISTS user_addresses (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    user_id VARCHAR(26) NOT NULL,
    state VARCHAR(100) NOT NULL,
    lga VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    landmark VARCHAR(255),
    address_verified BOOLEAN NOT NULL DEFAULT FALSE,
    address_status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    document_type VARCHAR(30),
    file_name VARCHAR(255),
    file_url VARCHAR(500),

    CONSTRAINT fk_user_address_user FOREIGN KEY (user_id) REFERENCES users(id)
    );

CREATE INDEX idx_user_addresses_user_id ON user_addresses(user_id) WHERE deleted = FALSE;
CREATE INDEX idx_user_addresses_status ON user_addresses(address_status) WHERE deleted = FALSE;