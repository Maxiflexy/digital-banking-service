CREATE TABLE user_next_of_kin
(
    id           VARCHAR(26)              NOT NULL,
    user_id      VARCHAR(26)              NOT NULL REFERENCES users (id),
    full_name    VARCHAR(200)             NOT NULL,
    phone_number VARCHAR(20)              NOT NULL,
    relationship VARCHAR(50)              NOT NULL,
    gender       VARCHAR(10)              NOT NULL,
    address      VARCHAR(500)             NOT NULL,
    state        VARCHAR(100)             NOT NULL,
    lga          VARCHAR(100)             NOT NULL,
    landmark     VARCHAR(255),
    email        VARCHAR(255),
    created_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE,
    deleted      BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_by   VARCHAR(26),
    updated_by   VARCHAR(26),
    version      TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (id)
);

CREATE UNIQUE INDEX idx_next_of_kin_user_id ON user_next_of_kin (user_id) WHERE deleted = FALSE;
CREATE INDEX idx_next_of_kin_relationship ON user_next_of_kin (relationship) WHERE deleted = FALSE;
CREATE INDEX idx_next_of_kin_deleted ON user_next_of_kin (deleted);
