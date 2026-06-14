-- V5: 内容收藏 + 反馈
CREATE TABLE saved_items (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  task_id VARCHAR(64) NOT NULL,
  item_type VARCHAR(32) NOT NULL DEFAULT 'ANSWER',
  title VARCHAR(500),
  content TEXT,
  tags VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_saved_items_user ON saved_items(user_id, created_at DESC);

CREATE TABLE feedback (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  task_id VARCHAR(64) NOT NULL,
  rating VARCHAR(16) NOT NULL,
  comment VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_feedback_task ON feedback(task_id);
