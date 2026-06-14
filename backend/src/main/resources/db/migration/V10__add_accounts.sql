-- V10: 多账号空间
CREATE TABLE accounts (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  account_name VARCHAR(100) NOT NULL,
  platform VARCHAR(64) NOT NULL,
  bio TEXT,
  avatar_url VARCHAR(500),
  is_active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_accounts_user ON accounts(user_id);

ALTER TABLE conversation_records ADD COLUMN account_id BIGINT REFERENCES accounts(id);
ALTER TABLE creator_profiles ADD COLUMN account_id BIGINT REFERENCES accounts(id);
