-- ============================================================
-- 演示机位：5 个（上海 3 + 杭州 1 + 重庆 1），可重复执行
-- 执行：mysql -uroot -p123456 photospot < sql/seed/03-demo-spots.sql
-- ============================================================

USE `photospot`;

DELETE FROM `spot` WHERE `name` IN ('外滩·滨江步道东段','武康大楼转角','陆家嘴·三件套观景台','西湖·集贤亭','洪崖洞观景台');

INSERT INTO `spot`
  (`name`, `creator_id`, `province`, `city`, `lat`, `lng`, `geohash`, `privacy`, `theme`,
   `best_time`, `best_season`, `orientation`, `difficulty`, `access`, `tips`,
   `photo_count`, `fav_count`, `status`)
VALUES
  ('外滩·滨江步道东段', 1, '上海市', '上海', 31.2401000, 121.4905000, 'wtw3sx4dvbdx', 1, '风光',
   '日出前 30 分钟 ~ 日出后 20 分钟', '四季皆宜', '东南', 2,
   '地铁 2/10 号线南京东路站步行 10 分钟', '周末人流大，三脚架需靠边放置', 0, 0, 1),
  ('武康大楼转角', 1, '上海市', '上海', 31.2038000, 121.4374000, 'wtw3e2kp29bm', 1, '街拍',
   '上午 9:00 ~ 11:00，侧光', '春秋', '西南', 1,
   '地铁 10/11 号线交通大学站步行 5 分钟', '路口车流多，注意安全', 0, 0, 1),
  ('陆家嘴·三件套观景台', 1, '上海市', '上海', 31.2397000, 121.4998000, 'wtw3sz12qw1m', 0, '建筑',
   '日落前 30 分钟 ~ 蓝调时刻', '四季皆宜', '西北', 1,
   '地铁 2 号线陆家嘴站步行 8 分钟', '蓝调时刻只有 20 分钟，提前架好机位', 0, 0, 1),
  ('西湖·集贤亭', 1, '浙江省', '杭州', 30.2587000, 120.1475000, 'wtmknh2txwt2', 0, '风光',
   '清晨 6:00 ~ 7:30（晨雾）', '春夏', '东', 1,
   '地铁 1 号线龙翔桥站步行 15 分钟', '清晨人少，注意天气', 0, 0, 1),
  ('洪崖洞观景台', 1, '重庆市', '重庆', 29.5628000, 106.5770000, 'wm7b1jxpb175', 1, '夜景',
   '晚上 19:30 ~ 21:00（亮灯后）', '四季皆宜', '北', 2,
   '地铁 1/6 号线小什字站步行 10 分钟', '对岸视角最佳，周末人多', 0, 0, 1);

-- 把 3 张演示作品挂到对应机位
UPDATE `photo` p JOIN `spot` s ON s.name = '外滩·滨江步道东段' SET p.spot_id = s.id WHERE p.id = 1;
UPDATE `photo` p JOIN `spot` s ON s.name = '武康大楼转角' SET p.spot_id = s.id WHERE p.id = 2;
UPDATE `photo` p JOIN `spot` s ON s.name = '陆家嘴·三件套观景台' SET p.spot_id = s.id WHERE p.id = 3;

UPDATE `spot` s SET s.photo_count = (SELECT COUNT(*) FROM `photo` p WHERE p.spot_id = s.id AND p.deleted_at IS NULL AND p.status = 2) WHERE s.city IN ('上海','杭州','重庆');
