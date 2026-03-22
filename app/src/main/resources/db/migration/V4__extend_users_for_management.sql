ALTER TABLE users
    ADD COLUMN department_id BIGINT REFERENCES departments(id),
    ADD COLUMN position_id   BIGINT REFERENCES positions(id),
    ADD COLUMN role          VARCHAR(50)  NOT NULL DEFAULT 'USER',
    ADD COLUMN enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    ADD COLUMN updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW();

CREATE INDEX idx_users_department ON users(department_id);
