-- ============================================================
-- V1__init.sql · PhotoSpot 初始表结构
-- 目标库：MySQL 8.0+（utf8mb4 / utf8mb4_0900_ai_ci）
-- 由 Flyway 执行；本文件提交后禁止修改，改结构请新增 V2__xxx.sql
-- ------------------------------------------------------------
-- 全局约定：
--   1. 不建外键约束：关系由应用层 + 唯一索引保证（理由见文末注释）
--   2. 时间统一 DATETIME(3)，全站 Asia/Shanghai
--   3. 软删除统一 deleted_at，查询由 MyBatis-Plus 逻辑删除自动拼接
--   4. 所有表、字段必须写 COMMENT
--   5. 计数类字段是冗余值：读接口先读 Redis，miss 回源本表
-- ------------------------------------------------------------
-- 表清单（29 张 = 24 张业务表 + 5 张工程支撑表）
--   用户域：user / follow / refresh_token
--   文件域：asset / asset_variant
--   作品域：photo / photo_asset / gear / photo_gear / tag / photo_tag
--   机位域：spot
--   互动域：comment / critique / reaction / collection / collection_item
--   分发域：feed_inbox / notification
--   运营域：report / audit_log / sensitive_word
--   路线域：route / route_spot / checkin
--   挑战域：challenge / challenge_entry（P1）
--   支撑：pending_task / idempotency_record
-- ============================================================

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1. 用户
-- ------------------------------------------------------------
CREATE TABLE `user` (
  `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`        VARCHAR(32)  NOT NULL COMMENT '登录名，唯一，不区分大小写',
  `nickname`        VARCHAR(32)  NOT NULL COMMENT '昵称',
  `password_hash`   VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希，绝不存明文',
  `email`           VARCHAR(128) NULL COMMENT '邮箱',
  `phone`           VARCHAR(20)  NULL COMMENT '手机号',
  `avatar_url`      VARCHAR(512) NULL COMMENT '头像地址',
  `bio`             VARCHAR(200) NULL COMMENT '个人简介',
  `city`            VARCHAR(64)  NULL COMMENT '常驻城市',
  `role`            VARCHAR(16)  NOT NULL DEFAULT 'USER' COMMENT 'USER/CREATOR/MODERATOR/ADMIN',
  `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
  `reputation`      INT          NOT NULL DEFAULT 0 COMMENT '点评信誉分',
  `follower_count`  INT          NOT NULL DEFAULT 0 COMMENT '粉丝数（冗余）',
  `following_count` INT          NOT NULL DEFAULT 0 COMMENT '关注数（冗余）',
  `photo_count`     INT          NOT NULL DEFAULT 0 COMMENT '作品数（冗余）',
  `created_at`      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  `deleted_at`      DATETIME(3)  NULL COMMENT '软删除时间，NULL 表示未删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_city` (`city`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户';
-- ------------------------------------------------------------
-- 2. 关注关系
-- ------------------------------------------------------------
CREATE TABLE `follow` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `follower_id` BIGINT UNSIGNED NOT NULL COMMENT '关注者 user.id',
  `followee_id` BIGINT UNSIGNED NOT NULL COMMENT '被关注者 user.id',
  `created_at`  DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '关注时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_follow` (`follower_id`, `followee_id`) COMMENT '重复关注幂等',
  KEY `idx_followee` (`followee_id`, `created_at` DESC) COMMENT '粉丝列表',
  CONSTRAINT `ck_follow_self` CHECK (`follower_id` <> `followee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='关注关系';

-- ------------------------------------------------------------
-- 3. 刷新令牌（refresh token 轮换，一次一换）
-- ------------------------------------------------------------
CREATE TABLE `refresh_token` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '归属用户',
  `token_hash`  CHAR(64)    NOT NULL COMMENT '令牌的 SHA-256，不存明文',
  `family_id`   CHAR(36)    NULL COMMENT '轮换链标识，检测重放时整链作废',
  `expires_at`  DATETIME(3) NOT NULL COMMENT '过期时间',
  `revoked_at`  DATETIME(3) NULL COMMENT '作废时间，NULL 表示有效',
  `replaced_by` CHAR(64)    NULL COMMENT '被哪个新令牌替换',
  `ip`          VARCHAR(45) NULL COMMENT '签发 IP（IPv6 最长 45）',
  `user_agent`  VARCHAR(255) NULL COMMENT '签发 UA',
  `created_at`  DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '签发时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_token_hash` (`token_hash`),
  KEY `idx_user_expire` (`user_id`, `expires_at`),
  KEY `idx_expire` (`expires_at`) COMMENT '清理过期令牌'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='刷新令牌';

-- ------------------------------------------------------------
-- 4. 文件原件（按内容 MD5 去重）
-- ------------------------------------------------------------
CREATE TABLE `asset` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `md5`        CHAR(32)     NOT NULL COMMENT '内容指纹，秒传去重',
  `sha256`     CHAR(64)     NULL COMMENT '强校验指纹',
  `storage`    VARCHAR(16)  NOT NULL DEFAULT 'MINIO' COMMENT 'LOCAL/MINIO/OSS',
  `bucket`     VARCHAR(64)  NULL COMMENT '存储桶',
  `object_key` VARCHAR(255) NOT NULL COMMENT '对象存储路径',
  `size`       BIGINT       NOT NULL COMMENT '字节数',
  `mime`       VARCHAR(64)  NOT NULL COMMENT 'image/jpeg 等',
  `width`      INT          NULL COMMENT '宽（像素）',
  `height`     INT          NULL COMMENT '高（像素）',
  `phash`      BIGINT UNSIGNED NULL COMMENT '感知哈希，P1 以图搜图',
  `ref_count`  INT          NOT NULL DEFAULT 0 COMMENT '引用次数，0 且超 24h 视为孤儿',
  `created_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '上传时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_md5` (`md5`),
  KEY `idx_phash` (`phash`),
  KEY `idx_ref_created` (`ref_count`, `created_at`) COMMENT '孤儿文件清理扫描'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件原件';
-- ------------------------------------------------------------
-- 5. 派生规格（thumb / medium / large / watermark）
-- ------------------------------------------------------------
CREATE TABLE `asset_variant` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `asset_id`   BIGINT UNSIGNED NOT NULL COMMENT '原图 asset.id',
  `kind`       VARCHAR(16)  NOT NULL COMMENT 'THUMB/MEDIUM/LARGE/WATERMARK',
  `object_key` VARCHAR(255) NOT NULL COMMENT '派生对象路径',
  `format`     VARCHAR(16)  NOT NULL COMMENT 'webp/jpeg',
  `width`      INT          NOT NULL COMMENT '宽',
  `height`     INT          NOT NULL COMMENT '高',
  `size`       BIGINT       NOT NULL COMMENT '字节数',
  `created_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '生成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_asset_kind` (`asset_id`, `kind`) COMMENT '同图同规格只留一条'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='图片派生规格';

-- ------------------------------------------------------------
-- 6. 器材（机身 / 镜头）
-- ------------------------------------------------------------
CREATE TABLE `gear` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type`        VARCHAR(8)   NOT NULL COMMENT 'BODY 机身 / LENS 镜头',
  `brand`       VARCHAR(64)  NOT NULL COMMENT '品牌，如 Sony',
  `model`       VARCHAR(128) NOT NULL COMMENT '型号，如 A7M4',
  `mount`       VARCHAR(32)  NULL COMMENT '卡口，如 Sony E',
  `focal_min`   SMALLINT     NULL COMMENT '变焦起点 mm（仅镜头）',
  `focal_max`   SMALLINT     NULL COMMENT '变焦终点 mm（仅镜头）',
  `usage_count` INT          NOT NULL DEFAULT 0 COMMENT '被使用次数（冗余）',
  `created_at`  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_gear` (`type`, `brand`, `model`) COMMENT 'EXIF 自动识别时幂等'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='器材';

-- ------------------------------------------------------------
-- 7. 标签 / 题材 / 话题
-- ------------------------------------------------------------
CREATE TABLE `tag` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`       VARCHAR(32) NOT NULL COMMENT '标签名',
  `type`       VARCHAR(16) NOT NULL DEFAULT 'TOPIC' COMMENT 'THEME 题材 / TOPIC 话题',
  `use_count`  INT         NOT NULL DEFAULT 0 COMMENT '使用次数（冗余）',
  `status`     TINYINT     NOT NULL DEFAULT 1 COMMENT '1正常 0隐藏',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name_type` (`name`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='标签';

-- ------------------------------------------------------------
-- 8. 机位（核心实体）
-- ------------------------------------------------------------
CREATE TABLE `spot` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`           VARCHAR(80)   NOT NULL COMMENT '机位名，如"外滩·滨江步道东段"',
  `creator_id`     BIGINT UNSIGNED NOT NULL COMMENT '创建者 user.id',
  `province`       VARCHAR(64)   NULL COMMENT '省',
  `city`           VARCHAR(64)   NOT NULL COMMENT '市',
  `lat`            DECIMAL(10,7) NOT NULL COMMENT 'WGS-84 纬度（对外按隐私档脱敏）',
  `lng`            DECIMAL(10,7) NOT NULL COMMENT 'WGS-84 经度（对外按隐私档脱敏）',
  `geohash`        CHAR(12)      NOT NULL COMMENT '网格聚合与模糊用',
  `privacy`        TINYINT       NOT NULL DEFAULT 1 COMMENT '0精确 1模糊(默认) 2隐藏',
  `theme`          VARCHAR(32)   NULL COMMENT '主打题材',
  `best_time`      VARCHAR(100)  NULL COMMENT '最佳时段，如"日出前 30 分钟"',
  `best_season`    VARCHAR(50)   NULL COMMENT '最佳季节',
  `orientation`    VARCHAR(20)   NULL COMMENT '朝向，如"东南"',
  `difficulty`     TINYINT       NOT NULL DEFAULT 1 COMMENT '到达难度 1~5',
  `access`         VARCHAR(500)  NULL COMMENT '到达方式',
  `tips`           VARCHAR(500)  NULL COMMENT '注意事项',
  `cover_asset_id` BIGINT UNSIGNED NULL COMMENT '封面 asset.id',
  `photo_count`    INT           NOT NULL DEFAULT 0 COMMENT '作品数（冗余）',
  `fav_count`      INT           NOT NULL DEFAULT 0 COMMENT '收藏数（冗余）',
  `status`         TINYINT       NOT NULL DEFAULT 1 COMMENT '0待审 1正常(默认) 2下架',
  `created_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  `deleted_at`     DATETIME(3)   NULL COMMENT '软删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_geo` (`lat`, `lng`) COMMENT '地图视野查询（小数据量）',
  KEY `idx_geohash` (`geohash`) COMMENT '网格聚合',
  KEY `idx_city_theme` (`city`, `theme`, `status`) COMMENT '城市题材筛选',
  KEY `idx_creator` (`creator_id`, `created_at` DESC) COMMENT '我创建的机位',
  KEY `idx_cover` (`cover_asset_id`) COMMENT '封面引用统计'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='机位';
-- ------------------------------------------------------------
-- 9. 作品主表（最核心）
-- ------------------------------------------------------------
CREATE TABLE `photo` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `author_id`      BIGINT UNSIGNED NOT NULL COMMENT '作者 user.id',
  `title`          VARCHAR(80)   NOT NULL COMMENT '标题',
  `caption`        VARCHAR(2000) NULL COMMENT '描述（受限 Markdown）',
  `cover_asset_id` BIGINT UNSIGNED NOT NULL COMMENT '封面 asset.id',
  `spot_id`        BIGINT UNSIGNED NULL COMMENT '所属机位 spot.id',
  `theme`          VARCHAR(32)   NULL COMMENT '题材',
  `city`           VARCHAR(64)   NULL COMMENT '城市（冗余，便于筛选）',
  `shot_at`        DATETIME      NULL COMMENT '拍摄时间（EXIF 或手填）',
  `body_gear_id`   BIGINT UNSIGNED NULL COMMENT '机身 gear.id（冗余）',
  `lens_gear_id`   BIGINT UNSIGNED NULL COMMENT '镜头 gear.id（冗余）',
  `focal_len`      SMALLINT      NULL COMMENT '焦段 mm（冗余，区间筛选用）',
  `aperture`       DECIMAL(4,1)  NULL COMMENT '光圈 f 值',
  `shutter`        VARCHAR(16)   NULL COMMENT '快门，如 1/250',
  `iso`            SMALLINT      NULL COMMENT 'ISO',
  `privacy`        TINYINT       NOT NULL DEFAULT 0 COMMENT '0公开 1仅关注者 2私密',
  `status`         TINYINT       NOT NULL DEFAULT 1 COMMENT '0草稿 1待审 2已发布 3驳回 4隐藏 5已删除',
  `like_count`     INT           NOT NULL DEFAULT 0 COMMENT '点赞数（冗余）',
  `fav_count`      INT           NOT NULL DEFAULT 0 COMMENT '收藏数（冗余）',
  `comment_count`  INT           NOT NULL DEFAULT 0 COMMENT '评论数（冗余）',
  `view_count`     BIGINT        NOT NULL DEFAULT 0 COMMENT '浏览数（冗余）',
  `score`          DOUBLE        NOT NULL DEFAULT 0 COMMENT '热度分，定时计算',
  `exif`           JSON          NULL COMMENT '完整 EXIF（含 GPS，对外必须剔除）',
  `created_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  `published_at`   DATETIME(3)   NULL COMMENT '发布时间（Feed 排序 + 游标）',
  `deleted_at`     DATETIME(3)   NULL COMMENT '软删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_feed` (`status`, `privacy`, `published_at` DESC) COMMENT '最新流：避免 filesort',
  KEY `idx_author` (`author_id`, `status`, `published_at` DESC) COMMENT '作者作品墙',
  KEY `idx_spot` (`spot_id`, `status`, `published_at` DESC) COMMENT '机位样片墙',
  KEY `idx_filter` (`theme`, `city`, `status`) COMMENT '题材 + 城市筛选',
  KEY `idx_gear` (`lens_gear_id`, `focal_len`) COMMENT '器材 / 焦段筛选',
  KEY `idx_score` (`status`, `score` DESC) COMMENT '热门榜',
  KEY `idx_cover` (`cover_asset_id`) COMMENT '封面引用统计'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='作品';

-- ------------------------------------------------------------
-- 10. 作品-图片（组图顺序）
-- ------------------------------------------------------------
CREATE TABLE `photo_asset` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `photo_id`   BIGINT UNSIGNED NOT NULL COMMENT '作品 id',
  `asset_id`   BIGINT UNSIGNED NOT NULL COMMENT '图片 id',
  `sort_no`    SMALLINT     NOT NULL DEFAULT 0 COMMENT '组图顺序，从 0 开始',
  `created_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_photo_asset` (`photo_id`, `asset_id`) COMMENT '同作品不重复挂同图',
  KEY `idx_asset` (`asset_id`) COMMENT '反查引用，维护 ref_count'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='作品-图片';

-- ------------------------------------------------------------
-- 11. 作品-器材
-- ------------------------------------------------------------
CREATE TABLE `photo_gear` (
  `photo_id`   BIGINT UNSIGNED NOT NULL COMMENT '作品 id',
  `gear_id`    BIGINT UNSIGNED NOT NULL COMMENT '器材 id',
  `role`       VARCHAR(8)      NOT NULL COMMENT 'BODY / LENS',
  `created_at` DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`photo_id`, `gear_id`),
  KEY `idx_gear` (`gear_id`, `photo_id`) COMMENT '器材主页聚合'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='作品-器材';

-- ------------------------------------------------------------
-- 12. 作品-标签
-- ------------------------------------------------------------
CREATE TABLE `photo_tag` (
  `photo_id`   BIGINT UNSIGNED NOT NULL COMMENT '作品 id',
  `tag_id`     BIGINT UNSIGNED NOT NULL COMMENT '标签 id',
  `created_at` DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`photo_id`, `tag_id`),
  KEY `idx_tag` (`tag_id`, `photo_id`) COMMENT '标签聚合页'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='作品-标签';
-- ------------------------------------------------------------
-- 13. 评论（一级回复）
-- ------------------------------------------------------------
CREATE TABLE `comment` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `photo_id`    BIGINT UNSIGNED NOT NULL COMMENT '作品 id',
  `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '评论者',
  `parent_id`   BIGINT UNSIGNED NULL COMMENT '一级回复指向根评论',
  `content`     VARCHAR(1000) NOT NULL COMMENT '内容（已过滤敏感词）',
  `like_count`  INT           NOT NULL DEFAULT 0 COMMENT '点赞数（冗余）',
  `reply_count` INT           NOT NULL DEFAULT 0 COMMENT '回复数（冗余）',
  `status`      TINYINT       NOT NULL DEFAULT 1 COMMENT '1正常 0隐藏',
  `created_at`  DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_photo` (`photo_id`, `status`, `created_at` DESC) COMMENT '作品评论列表',
  KEY `idx_user` (`user_id`, `created_at` DESC) COMMENT '我的评论',
  KEY `idx_parent` (`parent_id`, `created_at`) COMMENT '回复列表'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评论';

-- ------------------------------------------------------------
-- 14. 结构化点评（五维评分）
-- ------------------------------------------------------------
CREATE TABLE `critique` (
  `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `photo_id`          BIGINT UNSIGNED NOT NULL COMMENT '作品 id',
  `user_id`           BIGINT UNSIGNED NOT NULL COMMENT '点评者',
  `score_composition` TINYINT NOT NULL COMMENT '构图 1~10',
  `score_light`       TINYINT NOT NULL COMMENT '用光 1~10',
  `score_color`       TINYINT NOT NULL COMMENT '色彩 1~10',
  `score_post`        TINYINT NOT NULL COMMENT '后期 1~10',
  `score_story`       TINYINT NOT NULL COMMENT '表达 1~10',
  `content`           VARCHAR(2000) NULL COMMENT '文字点评',
  `is_adopted`        TINYINT NOT NULL DEFAULT 0 COMMENT '作者是否采纳 1是',
  `like_count`        INT NOT NULL DEFAULT 0 COMMENT '有用数（冗余）',
  `status`            TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0隐藏',
  `created_at`        DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`        DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_photo_user` (`photo_id`, `user_id`) COMMENT '一人一作一条点评',
  KEY `idx_photo_score` (`photo_id`, `status`, `created_at` DESC) COMMENT '详情页点评列表',
  KEY `idx_user` (`user_id`, `created_at` DESC) COMMENT '我的点评'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='结构化点评';

-- ------------------------------------------------------------
-- 15. 点赞 / 收藏（统一表，幂等靠唯一索引）
-- ------------------------------------------------------------
CREATE TABLE `reaction` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '操作人',
  `target_type` VARCHAR(16) NOT NULL COMMENT 'PHOTO/COMMENT/SPOT',
  `target_id`   BIGINT UNSIGNED NOT NULL COMMENT '目标 id',
  `type`        VARCHAR(8)  NOT NULL COMMENT 'LIKE / FAV',
  `created_at`  DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`, `type`) COMMENT '重复点赞/收藏幂等',
  KEY `idx_target` (`target_type`, `target_id`, `type`) COMMENT '统计与列表',
  KEY `idx_user` (`user_id`, `type`, `created_at` DESC) COMMENT '我的点赞/收藏'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='点赞收藏';

-- ------------------------------------------------------------
-- 16. 收藏夹
-- ------------------------------------------------------------
CREATE TABLE `collection` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`        BIGINT UNSIGNED NOT NULL COMMENT '归属用户',
  `name`           VARCHAR(64)   NOT NULL COMMENT '收藏夹名',
  `description`    VARCHAR(255)  NULL COMMENT '描述',
  `cover_asset_id` BIGINT UNSIGNED NULL COMMENT '封面',
  `photo_count`    INT           NOT NULL DEFAULT 0 COMMENT '条目数（冗余）',
  `privacy`        TINYINT       NOT NULL DEFAULT 0 COMMENT '0公开 1私密',
  `created_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  `deleted_at`     DATETIME(3)   NULL COMMENT '软删除时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_name` (`user_id`, `name`) COMMENT '同一用户收藏夹不重名',
  KEY `idx_user` (`user_id`, `updated_at` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收藏夹';

-- ------------------------------------------------------------
-- 17. 收藏夹条目
-- ------------------------------------------------------------
CREATE TABLE `collection_item` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `collection_id` BIGINT UNSIGNED NOT NULL COMMENT '收藏夹 id',
  `photo_id`      BIGINT UNSIGNED NOT NULL COMMENT '作品 id',
  `sort_no`       INT         NOT NULL DEFAULT 0 COMMENT '排序号',
  `created_at`    DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '加入时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_collection_photo` (`collection_id`, `photo_id`) COMMENT '重复收藏幂等',
  KEY `idx_collection_sort` (`collection_id`, `sort_no`),
  KEY `idx_photo` (`photo_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收藏夹条目';
-- ------------------------------------------------------------
-- 18. 站内通知
-- ------------------------------------------------------------
CREATE TABLE `notification` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '接收者',
  `actor_id`    BIGINT UNSIGNED NULL COMMENT '触发者，系统通知为 NULL',
  `type`        VARCHAR(24)   NOT NULL COMMENT 'LIKE/COMMENT/FOLLOW/CRITIQUE/AUDIT/REPLY',
  `target_type` VARCHAR(16)   NULL COMMENT 'PHOTO/COMMENT/SPOT/USER',
  `target_id`   BIGINT UNSIGNED NULL COMMENT '跳转目标 id',
  `content`     VARCHAR(200)  NULL COMMENT '摘要文案',
  `is_read`     TINYINT       NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
  `read_at`     DATETIME(3)   NULL COMMENT '读取时间',
  `created_at`  DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`, `is_read`, `created_at` DESC) COMMENT '未读数 + 未读列表',
  KEY `idx_user_time` (`user_id`, `created_at` DESC) COMMENT '全部通知'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='站内通知';

-- ------------------------------------------------------------
-- 19. 关注流收件箱（推模式）
-- ------------------------------------------------------------
CREATE TABLE `feed_inbox` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`    BIGINT UNSIGNED NOT NULL COMMENT '收件人',
  `photo_id`   BIGINT UNSIGNED NOT NULL COMMENT '作品 id',
  `author_id`  BIGINT UNSIGNED NOT NULL COMMENT '作者 id',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '投递时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_photo` (`user_id`, `photo_id`) COMMENT '重复投递幂等',
  KEY `idx_user_time` (`user_id`, `created_at` DESC, `id` DESC) COMMENT '关注流游标分页'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='关注流收件箱';

-- ------------------------------------------------------------
-- 20. 举报
-- ------------------------------------------------------------
CREATE TABLE `report` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `reporter_id`   BIGINT UNSIGNED NOT NULL COMMENT '举报人',
  `target_type`   VARCHAR(16)  NOT NULL COMMENT 'PHOTO/COMMENT/USER/SPOT',
  `target_id`     BIGINT UNSIGNED NOT NULL COMMENT '被举报对象 id',
  `reason`        VARCHAR(32)  NOT NULL COMMENT '侵权/色情/广告/辱骂/其他',
  `detail`        VARCHAR(500) NULL COMMENT '补充说明',
  `evidence_urls` JSON         NULL COMMENT '证据截图 URL 数组',
  `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '0待处理 1已处理 2忽略',
  `handler_id`    BIGINT UNSIGNED NULL COMMENT '处理人',
  `handle_note`   VARCHAR(500) NULL COMMENT '处理说明',
  `handled_at`    DATETIME(3)  NULL COMMENT '处理时间',
  `created_at`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '举报时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`, `created_at`) COMMENT '待处理队列',
  KEY `idx_target` (`target_type`, `target_id`) COMMENT '同一对象的举报聚合',
  KEY `idx_reporter` (`reporter_id`, `created_at` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='举报';

-- ------------------------------------------------------------
-- 21. 后台操作日志
-- ------------------------------------------------------------
CREATE TABLE `audit_log` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `operator_id` BIGINT UNSIGNED NOT NULL COMMENT '操作人',
  `action`      VARCHAR(32)   NOT NULL COMMENT 'AUDIT_PASS/AUDIT_REJECT/BAN_USER/...',
  `target_type` VARCHAR(16)   NOT NULL COMMENT 'PHOTO/USER/SPOT/REPORT',
  `target_id`   BIGINT UNSIGNED NOT NULL COMMENT '对象 id',
  `detail`      JSON          NULL COMMENT '变更前后快照',
  `trace_id`    VARCHAR(64)   NULL COMMENT '关联请求 traceId',
  `ip`          VARCHAR(45)   NULL COMMENT '操作 IP',
  `user_agent`  VARCHAR(255)  NULL COMMENT 'UA',
  `created_at`  DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_operator_time` (`operator_id`, `created_at` DESC),
  KEY `idx_target` (`target_type`, `target_id`, `created_at` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='后台操作日志';

-- ------------------------------------------------------------
-- 22. 敏感词
-- ------------------------------------------------------------
CREATE TABLE `sensitive_word` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `word`       VARCHAR(64) NOT NULL COMMENT '词条',
  `category`   VARCHAR(16) NOT NULL DEFAULT 'ABUSE' COMMENT 'POLITICS/PORN/AD/ABUSE',
  `action`     TINYINT     NOT NULL DEFAULT 1 COMMENT '1拦截 2替换 3转人工',
  `status`     TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  `created_at` DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_word` (`word`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='敏感词';
-- ------------------------------------------------------------
-- 23. 主题挑战（P1）
-- ------------------------------------------------------------
CREATE TABLE `challenge` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`          VARCHAR(80)   NOT NULL COMMENT '挑战标题',
  `description`    VARCHAR(1000) NULL COMMENT '规则说明',
  `cover_asset_id` BIGINT UNSIGNED NULL COMMENT '封面',
  `start_at`       DATETIME      NOT NULL COMMENT '开始时间',
  `end_at`         DATETIME      NOT NULL COMMENT '结束时间',
  `status`         TINYINT       NOT NULL DEFAULT 0 COMMENT '0未开始 1进行中 2已结束',
  `entry_count`    INT           NOT NULL DEFAULT 0 COMMENT '投稿数（冗余）',
  `created_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`     DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`, `start_at`, `end_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='主题挑战';

-- ------------------------------------------------------------
-- 24. 挑战投稿（P1）
-- ------------------------------------------------------------
CREATE TABLE `challenge_entry` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `challenge_id` BIGINT UNSIGNED NOT NULL COMMENT '挑战 id',
  `photo_id`     BIGINT UNSIGNED NOT NULL COMMENT '作品 id',
  `user_id`      BIGINT UNSIGNED NOT NULL COMMENT '投稿人',
  `created_at`   DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '投稿时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_challenge_photo` (`challenge_id`, `photo_id`) COMMENT '一作一投',
  KEY `idx_challenge_time` (`challenge_id`, `created_at` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='挑战投稿';

-- ------------------------------------------------------------
-- 25. 摄影路线
-- ------------------------------------------------------------
CREATE TABLE `route` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`          BIGINT UNSIGNED NOT NULL COMMENT '作者',
  `title`            VARCHAR(80)   NOT NULL COMMENT '路线标题',
  `description`      VARCHAR(1000) NULL COMMENT '说明',
  `cover_asset_id`   BIGINT UNSIGNED NULL COMMENT '封面',
  `city`             VARCHAR(64)   NULL COMMENT '城市',
  `plan_date`        DATE          NULL COMMENT '计划日期',
  `spot_count`       INT           NOT NULL DEFAULT 0 COMMENT '机位数（冗余）',
  `total_distance_m` INT           NOT NULL DEFAULT 0 COMMENT '相邻机位直线距离累加（米，冗余）',
  `est_minutes`      INT           NOT NULL DEFAULT 0 COMMENT '车程 + 停留 + 缓冲（冗余）',
  `privacy`          TINYINT       NOT NULL DEFAULT 0 COMMENT '0公开 1仅自己',
  `status`           TINYINT       NOT NULL DEFAULT 1 COMMENT '1正常 0删除中 2下架',
  `created_at`       DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`       DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  `deleted_at`       DATETIME(3)   NULL COMMENT '软删除时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`, `status`, `created_at` DESC),
  KEY `idx_city` (`city`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='摄影路线';

-- ------------------------------------------------------------
-- 26. 路线-机位（有序）
-- ------------------------------------------------------------
CREATE TABLE `route_spot` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `route_id`     BIGINT UNSIGNED NOT NULL COMMENT '路线 id',
  `spot_id`      BIGINT UNSIGNED NOT NULL COMMENT '机位 id',
  `order_no`     SMALLINT     NOT NULL COMMENT '顺序，从 1 开始',
  `stay_minutes` SMALLINT     NOT NULL DEFAULT 45 COMMENT '停留分钟',
  `note`         VARCHAR(200) NULL COMMENT '备注，如"先拍东侧再走过江"',
  `created_at`   DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_route_spot` (`route_id`, `spot_id`) COMMENT '同一路线不重复挂同一机位',
  UNIQUE KEY `uk_route_order` (`route_id`, `order_no`) COMMENT '顺序号在路线内唯一',
  KEY `idx_spot` (`spot_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='路线-机位';

-- ------------------------------------------------------------
-- 27. 打卡（同机位同天只算一次）
-- ------------------------------------------------------------
CREATE TABLE `checkin` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`    BIGINT UNSIGNED NOT NULL COMMENT '用户',
  `spot_id`    BIGINT UNSIGNED NOT NULL COMMENT '机位',
  `photo_id`   BIGINT UNSIGNED NULL COMMENT '可选：打卡附作品',
  `note`       VARCHAR(200) NULL COMMENT '备注',
  `checked_on` DATE         NOT NULL COMMENT '打卡日期（Asia/Shanghai）',
  `created_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_spot_day` (`user_id`, `spot_id`, `checked_on`) COMMENT '防重复打卡',
  KEY `idx_spot` (`spot_id`, `checked_on`),
  KEY `idx_user` (`user_id`, `checked_on` DESC) COMMENT '足迹地图'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='打卡';
-- ------------------------------------------------------------
-- 28. 待执行任务（替代 MQ）
-- ------------------------------------------------------------
CREATE TABLE `pending_task` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_type`   VARCHAR(32)  NOT NULL COMMENT 'IMAGE_DERIVE/NOTIFY/COUNT_FLUSH/FEED_FANOUT',
  `payload`     JSON         NOT NULL COMMENT '任务参数',
  `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0待执行 1执行中 2成功 3失败 4死信',
  `retry_count` TINYINT      NOT NULL DEFAULT 0 COMMENT '已重试次数',
  `max_retry`   TINYINT      NOT NULL DEFAULT 3 COMMENT '最大重试次数',
  `next_run_at` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '下次执行时间（退避）',
  `locked_by`   VARCHAR(64)  NULL COMMENT '执行者标识（主机名:线程）',
  `locked_at`   DATETIME(3)  NULL COMMENT '加锁时间，超时可抢占',
  `last_error`  VARCHAR(500) NULL COMMENT '最后一次错误摘要',
  `created_at`  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_next` (`status`, `next_run_at`) COMMENT '调度扫描',
  KEY `idx_type_status` (`task_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='异步任务表';

-- ------------------------------------------------------------
-- 29. 幂等记录
-- ------------------------------------------------------------
CREATE TABLE `idempotency_record` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `idem_key`      VARCHAR(128) NOT NULL COMMENT '格式：user:{userId}:{clientKey}',
  `user_id`       BIGINT UNSIGNED NULL COMMENT '操作人',
  `endpoint`      VARCHAR(128) NOT NULL COMMENT 'METHOD /path',
  `request_hash`  CHAR(64)     NULL COMMENT '请求体 SHA-256，防同 key 不同内容',
  `response_code` INT          NULL COMMENT '首次响应业务码',
  `response_body` JSON         NULL COMMENT '首次响应体，重放时直接返回',
  `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '0处理中 1已完成',
  `expires_at`    DATETIME(3)  NOT NULL COMMENT '过期时间',
  `created_at`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_idem_key` (`idem_key`) COMMENT '并发重复请求只成功一次',
  KEY `idx_expires` (`expires_at`) COMMENT '定期清理'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='幂等记录';

-- ============================================================
-- 设计说明
-- ------------------------------------------------------------
-- 1. 不建外键（FK）：高并发下 FK 会带来额外锁与 DDL 限制。
--    一致性由「应用层事务 + 唯一索引 + 定时对账」保证；
--    关系见 docs/02-数据库设计.md 的 ER 图。
-- 2. 计数冗余（like_count 等）：只作持久化与对账基准；
--    读接口先读 Redis，miss 回源本表。见 ADR-003。
-- 3. photo.status 默认 1（待审）而非 0（草稿）：
--    按施工规划 §1.3 I3 裁决"创建即 PENDING"，草稿留到 P1。见 ADR-007。
-- 4. spot.status 默认 1（正常）：按 §1.3 I4 裁决"机位不做预审"。见 ADR-008。
-- 5. 纯关联表 photo_gear / photo_tag 用复合主键：
--    聚簇索引即业务索引，省一条二级索引；不参与 BaseMapper 的单 id 操作。
-- 6. 所有软删除表必须带 deleted_at；查询由 MyBatis-Plus 全局逻辑删除补条件。
-- ============================================================