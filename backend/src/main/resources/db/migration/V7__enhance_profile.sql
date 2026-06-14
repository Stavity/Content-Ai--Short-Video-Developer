-- V7: 创作者画像深化
ALTER TABLE creator_profiles ADD COLUMN account_name VARCHAR(100);
ALTER TABLE creator_profiles ADD COLUMN account_bio TEXT;
ALTER TABLE creator_profiles ADD COLUMN target_audience TEXT;
ALTER TABLE creator_profiles ADD COLUMN content_style VARCHAR(100);
ALTER TABLE creator_profiles ADD COLUMN available_devices TEXT;
ALTER TABLE creator_profiles ADD COLUMN shooting_condition VARCHAR(100);
ALTER TABLE creator_profiles ADD COLUMN weekly_time_budget VARCHAR(50);
ALTER TABLE creator_profiles ADD COLUMN past_hits TEXT;
ALTER TABLE creator_profiles ADD COLUMN past_failures TEXT;
