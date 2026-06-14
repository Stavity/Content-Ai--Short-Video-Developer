-- V6: saved_items 增加 section_title，支持按 tab 级别收藏
ALTER TABLE saved_items ADD COLUMN section_title VARCHAR(256);

-- 确保同一用户对同一任务的同一 tab 只能收藏一次
CREATE UNIQUE INDEX idx_saved_items_unique ON saved_items(user_id, task_id, section_title);
