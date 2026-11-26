-- ============================================================
-- 字典种子数据（可选，不参与 Flyway 自动迁移）
-- 执行：mysql -uroot -p123456 photospot < sql/seed/01-dictionary.sql
-- 可重复执行（ON DUPLICATE KEY UPDATE）
-- 说明：管理员账号不在此文件创建，避免仓库中出现任何密码哈希。
-- ============================================================

SET NAMES utf8mb4;

-- 题材标签
INSERT INTO `tag` (`name`, `type`) VALUES
  ('风光', 'THEME'),
  ('人文', 'THEME'),
  ('街拍', 'THEME'),
  ('人像', 'THEME'),
  ('建筑', 'THEME'),
  ('星空', 'THEME'),
  ('微距', 'THEME'),
  ('夜景', 'THEME'),
  ('日出日落', 'TOPIC'),
  ('城市天际线', 'TOPIC')
ON DUPLICATE KEY UPDATE `use_count` = `use_count`;

-- 常见器材（EXIF 识别不到时可手工选择）
INSERT INTO `gear` (`type`, `brand`, `model`, `mount`, `focal_min`, `focal_max`) VALUES
  ('BODY', 'Sony',        'A7M4',   'Sony E',  NULL, NULL),
  ('BODY', 'Sony',        'A7C2',   'Sony E',  NULL, NULL),
  ('BODY', 'Canon',       'R6 Mark II', 'Canon RF', NULL, NULL),
  ('BODY', 'Nikon',       'Z6 III', 'Nikon Z', NULL, NULL),
  ('BODY', 'Fujifilm',    'X-T5',   'Fujifilm X', NULL, NULL),
  ('LENS', 'Sony',        'FE 16-35mm F2.8 GM II', 'Sony E', 16, 35),
  ('LENS', 'Sony',        'FE 24-70mm F2.8 GM II', 'Sony E', 24, 70),
  ('LENS', 'Sony',        'FE 70-200mm F2.8 GM OSS II', 'Sony E', 70, 200),
  ('LENS', 'Canon',       'RF 15-35mm F2.8 L IS USM', 'Canon RF', 15, 35),
  ('LENS', 'Nikon',       'NIKKOR Z 14-24mm f/2.8 S', 'Nikon Z', 14, 24)
ON DUPLICATE KEY UPDATE `usage_count` = `usage_count`;