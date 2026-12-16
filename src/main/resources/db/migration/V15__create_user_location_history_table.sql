CREATE TABLE user_location_history (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    user_id VARCHAR(26) NOT NULL,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    formatted_address VARCHAR(500),

    CONSTRAINT fk_location_history_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_location_history_user ON user_location_history(user_id);
CREATE INDEX idx_location_history_user_created ON user_location_history(user_id, created_at DESC);
