-- java_zhixue 代码补全题改造：question 增加 judge_rules 列，EX-Q-0023 改为自由书写代码 + 规则判题
SET NAMES utf8mb4;

-- 幂等：仅当列不存在时添加
SET @col := (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'question' AND column_name = 'judge_rules');
SET @ddl := IF(@col = 0, 'ALTER TABLE question ADD COLUMN judge_rules JSON DEFAULT NULL COMMENT ''代码补全判题规则{required[],forbidden[]}'' AFTER tags', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- EX-Q-0023：取消选项，改为参考答案代码 + 判题规则
UPDATE `question`
SET `options` = NULL,
    `answer` = JSON_ARRAY('throw new OrderException("下单失败", e);'),
    `judge_rules` = JSON_OBJECT('required', JSON_ARRAY('throw new OrderException(', ', e)'), 'forbidden', JSON_ARRAY('getMessage()', 'toString()', 'getCause()'))
WHERE `question_id` = 'EX-Q-0023';
