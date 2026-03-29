CREATE TABLE proxy_approvals (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    original_user_id BIGINT NOT NULL REFERENCES users(id),
    proxy_user_id    BIGINT NOT NULL REFERENCES users(id),
    start_date       DATE NOT NULL,
    end_date         DATE NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CHECK (start_date <= end_date),
    CHECK (original_user_id != proxy_user_id)
);

CREATE INDEX idx_proxy_approvals_original ON proxy_approvals (original_user_id);
CREATE INDEX idx_proxy_approvals_proxy ON proxy_approvals (proxy_user_id);
