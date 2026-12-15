-- =============================================================
-- java智学 · 智能学习平台 数据库结构 (MySQL 8.0)
-- 编码: utf8mb4 / utf8mb4_0900_ai_ci  引擎: InnoDB
-- 使用: mysql -u root -p < schema.sql
-- =============================================================

CREATE DATABASE IF NOT EXISTS `java_zhixue`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `java_zhixue`;

-- -------------------------------------------------------------
-- 1. 用户表
-- -------------------------------------------------------------
CREATE TABLE `user` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`   VARCHAR(50)     NOT NULL                COMMENT '用户名',
  `password`   VARCHAR(100)    NOT NULL                COMMENT '密码(BCrypt加密)',
  `nickname`   VARCHAR(50)     DEFAULT NULL            COMMENT '昵称',
  `email`      VARCHAR(100)    DEFAULT NULL            COMMENT '邮箱',
  `avatar`     VARCHAR(255)    DEFAULT NULL            COMMENT '头像URL',
  `direction`  VARCHAR(100)    DEFAULT NULL            COMMENT '学习方向',
  `goal`       VARCHAR(255)    DEFAULT NULL            COMMENT '学习目标',
  `status`     TINYINT         NOT NULL DEFAULT 1      COMMENT '状态:1正常/0禁用',
  `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP
               ON UPDATE CURRENT_TIMESTAMP             COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- -------------------------------------------------------------
-- 2. 知识点树表 (4 模块 / 16 分组 / 36 叶子 = 56 节点)
-- -------------------------------------------------------------
CREATE TABLE `knowledge_point` (
  `kp_id`           VARCHAR(32)  NOT NULL COMMENT '知识点编号 PK(EX-01-03-01)',
  `title`           VARCHAR(200) NOT NULL COMMENT '节点标题',
  `level`           TINYINT      NOT NULL COMMENT '层级:1模块/2分组/3叶子',
  `parent_id`       VARCHAR(32)  DEFAULT NULL COMMENT '父节点编号(一级为NULL)',
  `sort_order`      INT          NOT NULL DEFAULT 1 COMMENT '同级排序',
  `summary`         VARCHAR(500) DEFAULT NULL COMMENT '摘要',
  `keywords`        JSON         DEFAULT NULL COMMENT '关键词数组',
  `difficulty`      TINYINT      DEFAULT NULL COMMENT '难度:1-3',
  `prerequisites`   JSON         DEFAULT NULL COMMENT '前置知识点kp_id数组',
  `related`         JSON         DEFAULT NULL COMMENT '关联知识点kp_id数组',
  `common_mistakes` JSON         DEFAULT NULL COMMENT '常见错误数组',
  `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1启用/0弃用',
  `kb_version`      VARCHAR(20)  NOT NULL COMMENT '所属知识库版本',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`kp_id`),
  KEY `idx_parent` (`parent_id`),
  KEY `idx_level_sort` (`level`, `sort_order`),
  CONSTRAINT `fk_kp_parent` FOREIGN KEY (`parent_id`)
    REFERENCES `knowledge_point` (`kp_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='知识点树表';

-- -------------------------------------------------------------
-- 3. 叶子知识点详解表 (1:1, 对应 content.js)
-- -------------------------------------------------------------
CREATE TABLE `knowledge_content` (
  `kp_id`            VARCHAR(32) NOT NULL COMMENT '叶子知识点编号 PK/FK',
  `overview`         TEXT COMMENT '概述(o)',
  `core_concepts`    TEXT COMMENT '核心概念(c)',
  `syntax_rules`     TEXT COMMENT '语法规则(s)',
  `app_notes`        TEXT COMMENT '应用注意(a)',
  `code`             TEXT COMMENT '代码讲解(code)',
  `output`           TEXT COMMENT '运行结果(out)',
  `example_question` TEXT COMMENT '例题题干(q)',
  `example_answer`   TEXT COMMENT '例题答案(ans)',
  `example_analysis` TEXT COMMENT '例题解析(an)',
  PRIMARY KEY (`kp_id`),
  CONSTRAINT `fk_kc_kp` FOREIGN KEY (`kp_id`)
    REFERENCES `knowledge_point` (`kp_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='叶子知识点详解表';

-- -------------------------------------------------------------
-- 4. 知识片段表 (RAG 语料)
-- -------------------------------------------------------------
CREATE TABLE `chunk` (
  `chunk_id`             VARCHAR(32)  NOT NULL COMMENT '片段编号 PK(EX-CH-0001)',
  `kb_version`           VARCHAR(20)  NOT NULL COMMENT '知识库版本',
  `title`                VARCHAR(200) NOT NULL COMMENT '片段标题',
  `type`                 VARCHAR(20)  NOT NULL COMMENT 'concept/syntax/code/output/mistake/faq/best-practice',
  `difficulty`           TINYINT      NOT NULL COMMENT '难度:1-3',
  `text`                 TEXT         NOT NULL COMMENT '正文(纯文字,向量化主料)',
  `code_language`        VARCHAR(20)  DEFAULT NULL COMMENT '代码语言',
  `code`                 TEXT         DEFAULT NULL COMMENT '代码',
  `code_expected_output` TEXT         DEFAULT NULL COMMENT '预期输出',
  `source_id`            VARCHAR(50)  DEFAULT NULL COMMENT '来源ID',
  `source_title`         VARCHAR(200) DEFAULT NULL COMMENT '来源标题',
  `source_url`           VARCHAR(500) DEFAULT NULL COMMENT '来源链接',
  `source_locator`       VARCHAR(200) DEFAULT NULL COMMENT '精确定位',
  `source_license`       VARCHAR(255) DEFAULT NULL COMMENT '使用条款',
  `keywords`             JSON         DEFAULT NULL COMMENT '关键词数组',
  `min_jdk`              INT          DEFAULT NULL COMMENT '最低JDK版本',
  `status`               VARCHAR(20)  NOT NULL DEFAULT 'active' COMMENT 'active/deprecated',
  `updated_at`           DATE         DEFAULT NULL COMMENT '更新日期',
  `created_at`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`chunk_id`),
  KEY `idx_chunk_type` (`type`),
  KEY `idx_chunk_kbv` (`kb_version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='知识片段表';

-- -------------------------------------------------------------
-- 5. 片段-知识点 关联表 (M:N)
-- -------------------------------------------------------------
CREATE TABLE `chunk_kp` (
  `id`       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `chunk_id` VARCHAR(32) NOT NULL COMMENT '片段编号',
  `kp_id`    VARCHAR(32) NOT NULL COMMENT '知识点编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_chunk_kp` (`chunk_id`, `kp_id`),
  KEY `idx_kp` (`kp_id`),
  CONSTRAINT `fk_ck_chunk` FOREIGN KEY (`chunk_id`) REFERENCES `chunk` (`chunk_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ck_kp`    FOREIGN KEY (`kp_id`)    REFERENCES `knowledge_point` (`kp_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='片段-知识点关联表';

-- -------------------------------------------------------------
-- 6. 题目表
-- -------------------------------------------------------------
CREATE TABLE `question` (
  `question_id`  VARCHAR(32) NOT NULL COMMENT '题目编号 PK(EX-Q-0001)',
  `type`         VARCHAR(20) NOT NULL COMMENT 'single/multiple/judge/fill/code-reading/code-completion',
  `difficulty`   TINYINT     NOT NULL COMMENT '难度:1-3',
  `stem`         TEXT        NOT NULL COMMENT '题干',
  `code`         TEXT        DEFAULT NULL COMMENT '代码片段(code-*类型)',
  `options`      JSON        DEFAULT NULL COMMENT '选项[{key,text}]',
  `answer`       JSON        NOT NULL COMMENT '答案数组["B"]',
  `explanation`  TEXT        NOT NULL COMMENT '解析',
  `common_wrong` JSON        DEFAULT NULL COMMENT '易错提示{"A":"..."}',
  `score`        INT         NOT NULL DEFAULT 2 COMMENT '分值',
  `tags`         JSON        DEFAULT NULL COMMENT '标签数组',
  `judge_rules`  JSON        DEFAULT NULL COMMENT '代码补全判题规则{required[],forbidden[]}',
  `status`       TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用/0弃用',
  `kb_version`   VARCHAR(20) NOT NULL COMMENT '知识库版本',
  `created_at`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
                 ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`question_id`),
  KEY `idx_q_type` (`type`),
  KEY `idx_q_diff` (`difficulty`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='题目表';

-- -------------------------------------------------------------
-- 7. 题目-知识点 关联表 (M:N)
-- -------------------------------------------------------------
CREATE TABLE `question_kp` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `question_id` VARCHAR(32) NOT NULL COMMENT '题目编号',
  `kp_id`       VARCHAR(32) NOT NULL COMMENT '知识点编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_question_kp` (`question_id`, `kp_id`),
  KEY `idx_qk_kp` (`kp_id`),
  CONSTRAINT `fk_qk_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`question_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_qk_kp`       FOREIGN KEY (`kp_id`)       REFERENCES `knowledge_point` (`kp_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='题目-知识点关联表';

-- -------------------------------------------------------------
-- 8. 题目-片段 关联表 (M:N, 对应 source_chunk_ids)
-- -------------------------------------------------------------
CREATE TABLE `question_chunk` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `question_id` VARCHAR(32) NOT NULL COMMENT '题目编号',
  `chunk_id`    VARCHAR(32) NOT NULL COMMENT '片段编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_question_chunk` (`question_id`, `chunk_id`),
  KEY `idx_qc_chunk` (`chunk_id`),
  CONSTRAINT `fk_qc_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`question_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_qc_chunk`    FOREIGN KEY (`chunk_id`)    REFERENCES `chunk` (`chunk_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='题目-片段关联表';

-- -------------------------------------------------------------
-- 9. 学习进度表
-- -------------------------------------------------------------
CREATE TABLE `learning_progress` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`        BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `kp_id`          VARCHAR(32)  NOT NULL COMMENT '知识点编号',
  `progress`       TINYINT      NOT NULL DEFAULT 0 COMMENT '进度0-100',
  `status`         VARCHAR(20)  NOT NULL DEFAULT 'not_started' COMMENT 'not_started/learning/mastered',
  `view_count`     INT          NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `last_viewed_at` DATETIME     DEFAULT NULL COMMENT '最近学习时间',
  `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_kp` (`user_id`, `kp_id`),
  KEY `idx_kp` (`kp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学习进度表';

-- -------------------------------------------------------------
-- 10. 练习记录表 (流水)
-- -------------------------------------------------------------
CREATE TABLE `practice_record` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`      BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `question_id`  VARCHAR(32) NOT NULL COMMENT '题目编号',
  `user_answer`  JSON        DEFAULT NULL COMMENT '用户提交答案',
  `is_correct`   TINYINT     NOT NULL COMMENT '1对/0错',
  `elapsed_ms`   INT         DEFAULT NULL COMMENT '作答耗时(ms)',
  `submitted_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`, `submitted_at`),
  KEY `idx_question` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='练习记录表';

-- -------------------------------------------------------------
-- 11. 错题本表
-- -------------------------------------------------------------
CREATE TABLE `wrong_question` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `question_id`   VARCHAR(32) NOT NULL COMMENT '题目编号',
  `wrong_count`   INT         NOT NULL DEFAULT 1 COMMENT '累计错误次数',
  `last_wrong_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最近答错时间',
  `resolved`      TINYINT     NOT NULL DEFAULT 0 COMMENT '0未解决/1已重练通过',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_question` (`user_id`, `question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='错题本表';

-- -------------------------------------------------------------
-- 12. AI 会话表
-- -------------------------------------------------------------
CREATE TABLE `ai_conversation` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID(可空支持游客)',
  `title`      VARCHAR(200) DEFAULT NULL COMMENT '会话标题',
  `context`    JSON         DEFAULT NULL COMMENT '页面上下文(leafId/questionId/page/code)',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI会话表';

-- -------------------------------------------------------------
-- 13. AI 消息表
-- -------------------------------------------------------------
CREATE TABLE `ai_message` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `conversation_id` BIGINT UNSIGNED NOT NULL COMMENT '会话ID',
  `role`            VARCHAR(20) NOT NULL COMMENT 'user/assistant',
  `content`         TEXT        NOT NULL COMMENT '消息内容',
  `refs`            JSON        DEFAULT NULL COMMENT '引用来源(chunkId+标题+URL)',
  `created_at`      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_conv` (`conversation_id`),
  CONSTRAINT `fk_msg_conv` FOREIGN KEY (`conversation_id`)
    REFERENCES `ai_conversation` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI消息表';

-- -------------------------------------------------------------
-- 14. 搜索日志表 (可选, 热门搜索统计)
-- -------------------------------------------------------------
CREATE TABLE `search_log` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT UNSIGNED DEFAULT NULL COMMENT '用户ID(可空)',
  `keyword`     VARCHAR(200) NOT NULL COMMENT '搜索关键词',
  `searched_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '搜索时间',
  PRIMARY KEY (`id`),
  KEY `idx_keyword` (`keyword`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='搜索日志表';

-- -------------------------------------------------------------
-- 15. 热门搜索统计表 (可选, 由触发器 trg_search_log 聚合)
-- -------------------------------------------------------------
CREATE TABLE `hot_search` (
  `keyword`    VARCHAR(200) NOT NULL COMMENT '搜索关键词',
  `count`      INT          NOT NULL DEFAULT 0 COMMENT '搜索次数',
  `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
               ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`keyword`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='热门搜索统计表';

-- -------------------------------------------------------------
-- 16. CHECK 约束 (数据完整性兜底, 对应数据库详细设计 §5.3)
-- -------------------------------------------------------------
ALTER TABLE knowledge_point  ADD CONSTRAINT ck_kp_level     CHECK (level IN (1,2,3));
ALTER TABLE knowledge_point  ADD CONSTRAINT ck_kp_diff      CHECK (difficulty IS NULL OR difficulty BETWEEN 1 AND 3);
ALTER TABLE chunk            ADD CONSTRAINT ck_chunk_diff   CHECK (difficulty BETWEEN 1 AND 3);
ALTER TABLE question         ADD CONSTRAINT ck_q_diff       CHECK (difficulty BETWEEN 1 AND 3);
ALTER TABLE learning_progress ADD CONSTRAINT ck_lp_progress CHECK (progress BETWEEN 0 AND 100);
ALTER TABLE practice_record  ADD CONSTRAINT ck_pr_correct   CHECK (is_correct IN (0,1));
ALTER TABLE wrong_question   ADD CONSTRAINT ck_wq_resolved  CHECK (resolved IN (0,1));

-- -------------------------------------------------------------
-- 17. 统计视图 (学习记录页聚合口径, 对应数据库详细设计 §7)
-- -------------------------------------------------------------
CREATE OR REPLACE VIEW v_practice_stats AS
SELECT user_id,
       COUNT(DISTINCT question_id)                     AS tried_questions,
       SUM(is_correct = 1)                             AS correct_count,
       SUM(is_correct = 0)                             AS wrong_count,
       ROUND(SUM(is_correct = 1) / COUNT(*) * 100, 1)  AS correct_rate
FROM practice_record
GROUP BY user_id;

CREATE OR REPLACE VIEW v_mastery AS
SELECT lp.user_id,
       m.kp_id  AS module_id,
       m.title  AS module_title,
       ROUND(AVG(CASE lp.status WHEN 'mastered' THEN 100 ELSE lp.progress END), 1) AS mastery
FROM learning_progress lp
JOIN knowledge_point leaf ON leaf.kp_id = lp.kp_id AND leaf.level = 3
JOIN knowledge_point m    ON m.kp_id = SUBSTRING(leaf.kp_id, 1, 5)
GROUP BY lp.user_id, m.kp_id, m.title;

-- -------------------------------------------------------------
-- 18. 触发器 (写入一致性, 对应数据库详细设计 §8)
-- -------------------------------------------------------------
DELIMITER $$

CREATE TRIGGER trg_practice_wrong AFTER INSERT ON practice_record
FOR EACH ROW
BEGIN
  IF NEW.is_correct = 0 THEN
    INSERT INTO wrong_question (user_id, question_id, wrong_count, last_wrong_at, resolved)
    VALUES (NEW.user_id, NEW.question_id, 1, NEW.submitted_at, 0)
    ON DUPLICATE KEY UPDATE
      wrong_count = wrong_count + 1,
      last_wrong_at = NEW.submitted_at,
      resolved = 0;
  ELSE
    UPDATE wrong_question SET resolved = 1
    WHERE user_id = NEW.user_id AND question_id = NEW.question_id;
  END IF;
END$$

CREATE TRIGGER trg_search_log AFTER INSERT ON search_log
FOR EACH ROW
  INSERT INTO hot_search (keyword, count, updated_at)
  VALUES (NEW.keyword, 1, NOW())
  ON DUPLICATE KEY UPDATE count = count + 1, updated_at = NOW()$$

DELIMITER ;
