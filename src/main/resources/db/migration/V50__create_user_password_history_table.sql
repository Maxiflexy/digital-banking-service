CREATE TABLE user_password_history (
    id VARCHAR(26) PRIMARY KEY,
    version TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    user_id VARCHAR(26) NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,

    CONSTRAINT fk_pwd_history_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_pwd_history_user_id ON user_password_history(user_id);
CREATE INDEX idx_pwd_history_user_created ON user_password_history(user_id, created_at DESC);
