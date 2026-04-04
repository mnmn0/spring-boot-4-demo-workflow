CREATE TABLE notifications (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipient_user_id BIGINT NOT NULL REFERENCES users(id),
    type              VARCHAR(30) NOT NULL,
    application_id    BIGINT REFERENCES applications(id),
    title             VARCHAR(255) NOT NULL,
    message           TEXT NOT NULL,
    read              BOOLEAN NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_recipient ON notifications (recipient_user_id);
CREATE INDEX idx_notifications_recipient_unread ON notifications (recipient_user_id, read) WHERE read = FALSE;

ALTER TABLE notifications
    ADD CONSTRAINT chk_notification_type CHECK (
        type IN ('APPROVAL_REQUEST', 'APPROVED', 'REJECTED', 'SENT_BACK', 'CIRCULATION', 'PROXY_APPROVED')
    );
