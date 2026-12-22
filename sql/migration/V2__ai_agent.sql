-- ============================================================
-- V2__ai_agent.sql · 「机位规划 Agent」4 张表
-- 目标库：MySQL 8.0+（utf8mb4 / utf8mb4_0900_ai_ci）
-- 说明：本迁移只新增 ai_ 前缀的表，不改动 V1 的任何业务表。
-- ------------------------------------------------------------
-- 表清单：
--   ai_session    一次规划会话（每个用户每次提问一条）
--   ai_message    会话里的消息流水（user / assistant / tool）
--   ai_tool_call  每次工具调用的入参、出参、耗时、成败
--   ai_plan       最终生成的机位规划（plan_json 存完整 PlanVO）
-- 注意：ai_message 的角色字段叫 msg_role，不用 role（MySQL 8 保留字）
-- ============================================================

SET NAMES utf8mb4;

CREATE TABLE `ai_session` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`    BIGINT UNSIGNED NOT NULL COMMENT '提问用户 user.id',
  `scene`      VARCHAR(32)  NOT NULL DEFAULT 'plan' COMMENT '场景：plan=机位规划',
  `status`     TINYINT      NOT NULL DEFAULT 1 COMMENT '1进行中 2已完成 3失败',
  `created_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_created` (`user_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI 会话';

CREATE TABLE `ai_message` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` BIGINT UNSIGNED NOT NULL COMMENT '所属会话 ai_session.id',
  `msg_role`   VARCHAR(16)  NOT NULL COMMENT '角色：user / assistant / tool',
  `content`    MEDIUMTEXT   NULL     COMMENT '消息内容（assistant 的文本或 tool 的返回）',
  `tokens_in`  INT          NULL     COMMENT '输入 token 数',
  `tokens_out` INT          NULL     COMMENT '输出 token 数',
  `latency_ms` INT          NULL     COMMENT '本次 LLM 调用耗时（毫秒）',
  `created_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_session` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI 消息流水';

CREATE TABLE `ai_tool_call` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `message_id`  BIGINT UNSIGNED NOT NULL COMMENT '所属 assistant 消息 ai_message.id',
  `tool_name`   VARCHAR(64)  NOT NULL COMMENT '工具名，如 search_spots',
  `args_json`   JSON         NULL     COMMENT '工具入参（JSON）',
  `result_json` MEDIUMTEXT   NULL     COMMENT '工具返回（JSON 文本）',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
  `error`       VARCHAR(512) NULL     COMMENT '失败原因',
  `cost_ms`     INT          NULL     COMMENT '本次工具耗时（毫秒）',
  `created_at`  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_msg` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI 工具调用记录';

CREATE TABLE `ai_plan` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` BIGINT UNSIGNED NOT NULL COMMENT '所属会话 ai_session.id',
  `user_id`    BIGINT UNSIGNED NOT NULL COMMENT '用户 user.id',
  `city`       VARCHAR(64)  NULL     COMMENT '本次规划的城市',
  `plan_json`  JSON         NOT NULL COMMENT '完整 PlanVO 的 JSON',
  `accepted`   TINYINT      NOT NULL DEFAULT 0 COMMENT '0未采纳 1已采纳',
  `created_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI 生成的机位规划';