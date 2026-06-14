ALTER TABLE users
  ADD COLUMN IF NOT EXISTS monthly_quota INTEGER NOT NULL DEFAULT 30,
  ADD COLUMN IF NOT EXISTS used_count_month INTEGER NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS quota_reset_date DATE,
  ADD COLUMN IF NOT EXISTS pro_expires_at TIMESTAMP;

UPDATE users
SET monthly_quota = CASE WHEN tier = 'PRO' THEN 1500 ELSE 30 END
WHERE monthly_quota IS NULL OR monthly_quota = 0;

CREATE TABLE IF NOT EXISTS creator_profiles (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
  platform VARCHAR(64) NOT NULL,
  follower_range VARCHAR(64) NOT NULL,
  content_niche VARCHAR(100) NOT NULL,
  creator_stage VARCHAR(64) NOT NULL,
  primary_goal VARCHAR(64) NOT NULL,
  pain_points TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_creator_profiles_user_id ON creator_profiles(user_id);
