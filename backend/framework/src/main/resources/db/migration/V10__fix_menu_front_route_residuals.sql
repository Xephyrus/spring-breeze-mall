-- 菜单 front_route 与前端视图对齐（改名 / 目录调整后的残留）
--
-- 背景：V8 / V9 只处理了拼团与砍价相关路径；这些页面的目录也调整过
-- （camelCase → kebab、页面改名），菜单里仍是旧值，点开是空白页。
-- 本迁移逐条精确匹配旧值，可重复执行。

-- 1. 敏感词 / 自定义词：目录已统一 kebab-case
UPDATE breeze_menu SET front_route = 'sensitive-words/index' WHERE front_route = 'sensitiveWords/index';
UPDATE breeze_menu SET front_route = 'custom-words/index' WHERE front_route = 'customWords/index';

-- 2. 短信模板页已改名为 notice-message-template
UPDATE breeze_menu
SET front_route = 'sys/message/notice-message-template'
WHERE front_route = 'sys/message/sms';

-- 3. 校验：以下查询应返回 0 行
-- SELECT id, front_route FROM breeze_menu
--  WHERE front_route IN ('sensitiveWords/index', 'customWords/index', 'sys/message/sms');
