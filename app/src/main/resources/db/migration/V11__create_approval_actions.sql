CREATE TABLE approval_actions (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    approval_step_id        BIGINT NOT NULL REFERENCES approval_steps(id),
    actor_user_id           BIGINT NOT NULL REFERENCES users(id),
    proxy_user_id           BIGINT REFERENCES users(id),
    action_type             VARCHAR(20) NOT NULL,
    comment                 TEXT,
    send_back_to_step_order INT,
    acted_at                TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_approval_actions_step ON approval_actions (approval_step_id);
CREATE INDEX idx_approval_actions_actor ON approval_actions (actor_user_id);

ALTER TABLE approval_actions
    ADD CONSTRAINT chk_approval_action_type CHECK (
        action_type IN ('APPROVE', 'REJECT', 'SEND_BACK', 'CIRCULATE')
    );

CREATE INDEX idx_approval_steps_assignee_status ON approval_steps (assignee_id, status);
