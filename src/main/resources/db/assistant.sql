-- AI v2 增量迁移。旧库由 DatabaseInitializer 按列检查后执行前两条。
ALTER TABLE ai_conversation ADD COLUMN pinned BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE ai_message ADD COLUMN metadata JSON NULL, MODIFY COLUMN content MEDIUMTEXT NOT NULL;
CREATE TABLE IF NOT EXISTS ai_attachment (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  conversation_id BIGINT UNSIGNED NOT NULL,
  message_id BIGINT UNSIGNED NULL,
  name VARCHAR(255) NOT NULL,
  body MEDIUMTEXT NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (conversation_id) REFERENCES ai_conversation(id) ON DELETE CASCADE,
  FOREIGN KEY (message_id) REFERENCES ai_message(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS ai_retrieval_log (
  message_id BIGINT UNSIGNED PRIMARY KEY,
  intent VARCHAR(32) NOT NULL,
  hits JSON NOT NULL,
  retrieval_ms INT NOT NULL,
  total_ms INT NOT NULL,
  FOREIGN KEY (message_id) REFERENCES ai_message(id) ON DELETE CASCADE
);

-- 每月共用一行事务锁，序列化跨进程预算检查。用量记录独立于聊天记录。
CREATE TABLE IF NOT EXISTS ai_budget_lock (
  month_start DATE PRIMARY KEY
);
CREATE TABLE IF NOT EXISTS ai_usage (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  request_id VARCHAR(80) NOT NULL,
  bill_day DATE NOT NULL,
  started_at DATETIME(3) NOT NULL,
  model VARCHAR(80) NOT NULL,
  web_enabled BOOLEAN NOT NULL,
  state VARCHAR(16) NOT NULL,
  input_tokens BIGINT NULL,
  cached_tokens BIGINT NULL,
  output_tokens BIGINT NULL,
  searches INT NULL,
  cost_cny DECIMAL(18,8) NOT NULL,
  UNIQUE KEY uq_ai_request(user_id,request_id),
  KEY idx_usage_day(bill_day),
  KEY idx_usage_user(user_id,bill_day),
  KEY idx_usage_site_time(started_at),
  KEY idx_usage_minute(user_id,started_at)
);
