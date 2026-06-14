CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE conversation_records (
  id BIGSERIAL PRIMARY KEY,
  task_id VARCHAR(64) NOT NULL UNIQUE,
  question TEXT NOT NULL,
  answer TEXT,
  role_prompt TEXT NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  error_message TEXT,
  retry_count INTEGER NOT NULL DEFAULT 0,
  question_embedding vector(1536),
  answer_embedding vector(1536),
  model_name VARCHAR(100),
  started_at TIMESTAMP,
  completed_at TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_conversation_records_created_at ON conversation_records(created_at DESC);
CREATE INDEX idx_conversation_records_status ON conversation_records(status);
CREATE UNIQUE INDEX uk_conversation_records_task_id ON conversation_records(task_id);
