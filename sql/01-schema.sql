-- ============================================================
-- PhotoSpot 建表脚本（第 1 周版本：只建 3 张表）
-- 用法：数据库启动后执行本文件。可重复执行（会先删表，仅限开发环境！）
-- 后续完整 24 张表见设计文档 §8.4，按周往上加，不要一次全建。
-- ============================================================

CREATE DATABASE IF NOT EXISTS `photospot`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE `photospot`;

-- 注意：DROP 会清空数据，只允许在本地开发环境跑
DROP TABLE IF EXISTS `photo`;
DROP TABLE IF EXISTS `asset`;
DROP TABLE IF EXISTS `user`;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE `user` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`        VARCHAR(32)  NOT NULL                COMMENT '登录名，唯一，不区分大小写',
  `nickname`        VARCHAR(32)  NOT NULL                COMMENT '昵称',
  `password_hash`   VARCHAR(100) NOT NULL                COMMENT '密码（BCrypt 加密后的串，绝不存明文）',
  `email`           VARCHAR(128) NULL                    COMMENT '邮箱',
  `avatar_url`      VARCHAR(512) NULL                    COMMENT '头像地址',
  `bio`             VARCHAR(200) NULL                    COMMENT '个人简介',
  `city`            VARCHAR(64)  NULL                    COMMENT '常驻城市',
  `role`            VARCHAR(16)  NOT NULL DEFAULT 'USER' COMMENT 'USER/CREATOR/MODERATOR/ADMIN',
  `status`          TINYINT      NOT NULL DEFAULT 1      COMMENT '1正常 0禁用',
  `follower_count`  INT          NOT NULL DEFAULT 0      COMMENT '粉丝数（冗余字段）',
  `following_count` INT          NOT NULL DEFAULT 0      COMMENT '关注数（冗余字段）',
  `photo_count`     INT          NOT NULL DEFAULT 0      COMMENT '作品数（冗余字段）',
  `created_at`      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at`      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  `deleted_at`      DATETIME(3)  NULL                    COMMENT '软删除时间，NULL 表示未删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户';

-- ------------------------------------------------------------
-- 2. 文件表（图片原件，按 md5 去重）
-- ------------------------------------------------------------
CREATE TABLE `asset` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `md5`        CHAR(32)     NOT NULL             COMMENT '文件内容指纹，用于秒传去重',
  `storage`    VARCHAR(16)  NOT NULL DEFAULT 'LOCAL' COMMENT 'LOCAL/MINIO/OSS',
  `bucket`     VARCHAR(64)  NULL,
  `object_key` VARCHAR(255) NOT NULL             COMMENT '存储里的路径',
  `size`       BIGINT       NOT NULL             COMMENT '字节数',
  `mime`       VARCHAR(64)  NOT NULL             COMMENT 'image/jpeg 等',
  `width`      INT          NULL,
  `height`     INT          NULL,
  `ref_count`  INT          NOT NULL DEFAULT 0   COMMENT '被引用次数，0 且创建超 24h 视为垃圾文件',
  `created_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_md5` (`md5`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件原件';

-- ------------------------------------------------------------
-- 3. 作品表
-- ------------------------------------------------------------
CREATE TABLE `photo` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `author_id`      BIGINT UNSIGNED NOT NULL              COMMENT '作者 user.id',
  `title`          VARCHAR(80)   NOT NULL                COMMENT '标题',
  `caption`        VARCHAR(2000) NULL                    COMMENT '描述',
  `cover_asset_id` BIGINT UNSIGNED NOT NULL              COMMENT '封面 asset.id',
  `spot_id`        BIGINT UNSIGNED NULL                  COMMENT '所属机位，第 4 周才用',
  `theme`          VARCHAR(32)   NULL                    COMMENT '题材：风光/人文/街拍/人像/建筑/星空',
  `city`           VARCHAR(64)   NULL                    COMMENT '城市（冗余，方便筛选）',
  `shot_at`        DATETIME      NULL                    COMMENT '拍摄时间（来自 EXIF）',
  `privacy`        TINYINT       NOT NULL DEFAULT 0      COMMENT '0公开 1仅关注者 2私密',
  `status`         TINYINT       NOT NULL DEFAULT 1      COMMENT '0草稿 1待审 2已发布 3驳回 4隐藏 5已删除',
  `like_count`     INT           NOT NULL DEFAULT 0,
  `fav_count`      INT           NOT NULL DEFAULT 0,
  `comment_count`  INT           NOT NULL DEFAULT 0,
  `view_count`     BIGINT        NOT NULL DEFAULT 0,
  `created_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  `published_at`   DATETIME(3)   NULL                    COMMENT '发布时间，列表排序用',
  `deleted_at`     DATETIME(3)   NULL,
  PRIMARY KEY (`id`),
  KEY `idx_feed`   (`status`, `privacy`, `published_at` DESC),
  KEY `idx_author` (`author_id`, `status`, `published_at` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='作品';

-- ------------------------------------------------------------
-- 4. 插入一条测试数据（用来验证连接和查询是否正常）
-- ------------------------------------------------------------
INSERT INTO `user` (`username`, `nickname`, `password_hash`, `city`)
VALUES ('tester', '测试账号', 'not-a-real-hash', '上海');

INSERT INTO `asset` (`md5`, `object_key`, `size`, `mime`, `width`, `height`)
VALUES ('0123456789abcdef0123456789abcdef', 'demo/demo.jpg', 123456, 'image/jpeg', 1920, 1080);

INSERT INTO `photo` (`author_id`, `title`, `caption`, `cover_asset_id`, `theme`, `city`, `status`, `published_at`)
VALUES (1, '外滩的第七次日落', '等了三天才等到这个云。', 1, '城市风光', '上海', 2, NOW(3));

SELECT '建表完成' AS result, COUNT(*) AS user_count FROM `user`;