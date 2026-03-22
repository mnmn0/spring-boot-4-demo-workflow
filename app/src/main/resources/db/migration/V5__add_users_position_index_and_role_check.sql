CREATE INDEX idx_users_position ON users(position_id);

ALTER TABLE users ADD CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'USER'));
