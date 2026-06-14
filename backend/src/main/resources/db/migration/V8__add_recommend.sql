-- V8: 用户行为日志 + 推荐
CREATE TABLE user_behavior_logs (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  action_type VARCHAR(64) NOT NULL,
  scenario VARCHAR(64),
  task_id VARCHAR(64),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_behavior_user ON user_behavior_logs(user_id, created_at DESC);
CREATE INDEX idx_behavior_action ON user_behavior_logs(user_id, action_type);
