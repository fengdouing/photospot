-- ============================================================
-- 演示数据：2 个用户 + 3 张封面图 + 3 个作品
-- 用途：让第一个功能「作品列表」有真实数据可显示
-- 可重复执行：先清空这 3 张表再插入（仅本地开发环境！）
-- ============================================================

USE `photospot`;

SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM `photo`;
DELETE FROM `asset`;
DELETE FROM `user`;
ALTER TABLE `user` AUTO_INCREMENT = 1;
ALTER TABLE `asset` AUTO_INCREMENT = 1;
ALTER TABLE `photo` AUTO_INCREMENT = 1;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户（password_hash 是假值，第 2 周做注册时会换成真的 BCrypt）
INSERT INTO `user` (`username`, `nickname`, `password_hash`, `city`, `bio`, `role`, `status`)
VALUES
  ('aying',  '阿影',  '$2a$10$demo.hash.not.real.000000000000000000000000000000', '上海', '拍城市，也拍城市里的人。', 'CREATOR', 1),
  ('xiaolin','小林',  '$2a$10$demo.hash.not.real.000000000000000000000000000000', '上海', '周末扫街，器材党。',       'USER',    1);

-- 文件（object_key 指向 server/src/main/resources/static/files/ 下的图片，
--       Spring Boot 会自动把 static 目录映射成 /files/** 的访问路径）
INSERT INTO `asset` (`md5`, `storage`, `object_key`, `size`, `mime`, `width`, `height`, `ref_count`)
VALUES
  ('aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa1', 'LOCAL', 'files/demo1.jpg', 51712, 'image/jpeg', 1200, 800, 1),
  ('aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa2', 'LOCAL', 'files/demo2.jpg', 40755, 'image/jpeg', 1200, 800, 1),
  ('aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa3', 'LOCAL', 'files/demo3.jpg', 44749, 'image/jpeg', 1200, 800, 1);

-- 作品（status = 2 表示已发布；published_at 决定列表排序）
INSERT INTO `photo`
  (`author_id`, `title`, `caption`, `cover_asset_id`, `theme`, `city`,
   `like_count`, `fav_count`, `comment_count`, `view_count`, `status`, `published_at`)
VALUES
  (1, '外滩的第七次日落', '等了三天才等到这个云。', 1, '城市风光', '上海', 128, 42, 9, 3021, 2, '2026-12-15 17:42:00'),
  (2, '武康路的春天',     '梧桐刚发芽的那个下午。', 2, '街拍',     '上海',  86, 31, 5, 1204, 2, '2026-12-16 15:10:00'),
  (1, '陆家嘴的蓝调',     '蓝调只有二十分钟，跑慢了就没有。', 3, '建筑', '上海', 203, 77, 12, 5320, 2, '2026-12-17 18:05:00');

SELECT id, title, theme, city, status, like_count, published_at FROM `photo` ORDER BY published_at DESC;
