ALTER TABLE conversation_records
  ADD COLUMN IF NOT EXISTS scenario VARCHAR(64) NOT NULL DEFAULT 'VIDEO_SCRIPT';

CREATE INDEX IF NOT EXISTS idx_conversation_records_scenario
  ON conversation_records(scenario);
