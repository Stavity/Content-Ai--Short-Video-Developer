-- V6: 工作流 + 多轮上下文
CREATE TABLE conversation_threads (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  title VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_threads_user ON conversation_threads(user_id, created_at DESC);

CREATE TABLE workflow_steps (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  chain_id VARCHAR(64) NOT NULL,
  scenario VARCHAR(64),
  question TEXT,
  task_id VARCHAR(64),
  step_order INT NOT NULL DEFAULT 0,
  parent_step_id BIGINT REFERENCES workflow_steps(id),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_workflow_chain ON workflow_steps(chain_id, step_order);

ALTER TABLE conversation_records ADD COLUMN thread_id BIGINT REFERENCES conversation_threads(id);
ALTER TABLE conversation_records ADD COLUMN context_snapshot TEXT;
ALTER TABLE conversation_records ADD COLUMN parent_task_id VARCHAR(64);
