-- 拼团/砍价：补齐菜单拼音残留（V8 之后）
--
-- V8 已改 breeze_menu 的 path / front_component / front_route 前缀，但仍会留下：
--   * front_route 尾段：promotions/group-buy/pintuan、promotions/bargain/kanjia-activity-goods
--   * name / permission 整列未动（仍含 pintuan / kanJiaGoods）
--   * breeze_store_menu 整表未覆盖（商家端拼团菜单）
--
-- 目标与前端对齐：
--   manager 视图 promotions/group-buy/*、promotions/bargain/*；
--   API /manager/promotion/group-buy*、/manager/promotion/bargain-goods*；
--   seller 视图 promotion/group-buy/*；API /store/promotion/group-buy*。
--
-- REPLACE 大小写敏感：先处理 kanJiaGoods / kanJia，再处理 kanjia / pintuan。

-- ========== breeze_menu ==========

-- permission（API 赋权，须先于通用片段替换）
UPDATE breeze_menu
SET permission = REPLACE(permission, '/manager/promotion/kanJiaGoods', '/manager/promotion/bargain-goods')
WHERE permission LIKE '%/manager/promotion/kanJiaGoods%';

UPDATE breeze_menu
SET permission = REPLACE(permission, '/manager/promotion/kanjiaGoods', '/manager/promotion/bargain-goods')
WHERE permission LIKE '%/manager/promotion/kanjiaGoods%';

UPDATE breeze_menu
SET permission = REPLACE(permission, '/manager/promotion/pintuan', '/manager/promotion/group-buy')
WHERE permission LIKE '%/manager/promotion/pintuan%';

UPDATE breeze_menu
SET permission = REPLACE(permission, '/store/promotion/pintuan', '/store/promotion/group-buy')
WHERE permission LIKE '%/store/promotion/pintuan%';

-- front_route（含 V8 留下的尾段拼音）
UPDATE breeze_menu
SET front_route = REPLACE(front_route, 'add-kanJia-activity-goods', 'add-bargain-activity-goods')
WHERE front_route LIKE '%add-kanJia-activity-goods%';

UPDATE breeze_menu
SET front_route = REPLACE(front_route, 'edit-kanJia-activity-goods', 'edit-bargain-activity-goods')
WHERE front_route LIKE '%edit-kanJia-activity-goods%';

UPDATE breeze_menu
SET front_route = REPLACE(front_route, 'add-kan-jia-activity-goods', 'add-bargain-activity-goods')
WHERE front_route LIKE '%add-kan-jia-activity-goods%';

UPDATE breeze_menu
SET front_route = REPLACE(front_route, 'edit-kan-jia-activity-goods', 'edit-bargain-activity-goods')
WHERE front_route LIKE '%edit-kan-jia-activity-goods%';

UPDATE breeze_menu
SET front_route = REPLACE(front_route, 'kanJia', 'bargain')
WHERE front_route LIKE '%kanJia%';

UPDATE breeze_menu
SET front_route = REPLACE(front_route, 'kanjia', 'bargain')
WHERE front_route LIKE '%kanjia%';

UPDATE breeze_menu
SET front_route = REPLACE(front_route, 'pintuan', 'group-buy')
WHERE front_route LIKE '%pintuan%';

-- name
UPDATE breeze_menu
SET name = REPLACE(name, 'kanJia', 'bargain')
WHERE name LIKE '%kanJia%';

UPDATE breeze_menu
SET name = REPLACE(name, 'kanjia', 'bargain')
WHERE name LIKE '%kanjia%';

UPDATE breeze_menu
SET name = REPLACE(name, 'pintuan', 'group-buy')
WHERE name LIKE '%pintuan%';

-- path（兜底；V8 通常已改前缀）
UPDATE breeze_menu
SET path = REPLACE(path, 'kanJia', 'bargain')
WHERE path LIKE '%kanJia%';

UPDATE breeze_menu
SET path = REPLACE(path, 'kanjia', 'bargain')
WHERE path LIKE '%kanjia%';

UPDATE breeze_menu
SET path = REPLACE(path, 'pintuan', 'group-buy')
WHERE path LIKE '%pintuan%';

-- front_component（兜底）
UPDATE breeze_menu
SET front_component = REPLACE(front_component, 'kanJia', 'bargain')
WHERE front_component LIKE '%kanJia%';

UPDATE breeze_menu
SET front_component = REPLACE(front_component, 'kanjia', 'bargain')
WHERE front_component LIKE '%kanjia%';

UPDATE breeze_menu
SET front_component = REPLACE(front_component, 'pintuan', 'group-buy')
WHERE front_component LIKE '%pintuan%';

-- ========== breeze_store_menu（V8 未覆盖；无 front_component 列）==========

UPDATE breeze_store_menu
SET permission = REPLACE(permission, '/store/promotion/kanJiaGoods', '/store/promotion/bargain-goods')
WHERE permission LIKE '%/store/promotion/kanJiaGoods%';

UPDATE breeze_store_menu
SET permission = REPLACE(permission, '/store/promotion/kanjiaGoods', '/store/promotion/bargain-goods')
WHERE permission LIKE '%/store/promotion/kanjiaGoods%';

UPDATE breeze_store_menu
SET permission = REPLACE(permission, '/store/promotion/pintuan', '/store/promotion/group-buy')
WHERE permission LIKE '%/store/promotion/pintuan%';

UPDATE breeze_store_menu
SET permission = REPLACE(permission, '/manager/promotion/pintuan', '/manager/promotion/group-buy')
WHERE permission LIKE '%/manager/promotion/pintuan%';

UPDATE breeze_store_menu
SET front_route = REPLACE(front_route, 'kanJia', 'bargain')
WHERE front_route LIKE '%kanJia%';

UPDATE breeze_store_menu
SET front_route = REPLACE(front_route, 'kanjia', 'bargain')
WHERE front_route LIKE '%kanjia%';

UPDATE breeze_store_menu
SET front_route = REPLACE(front_route, 'pintuan', 'group-buy')
WHERE front_route LIKE '%pintuan%';

UPDATE breeze_store_menu
SET name = REPLACE(name, 'kanJia', 'bargain')
WHERE name LIKE '%kanJia%';

UPDATE breeze_store_menu
SET name = REPLACE(name, 'kanjia', 'bargain')
WHERE name LIKE '%kanjia%';

UPDATE breeze_store_menu
SET name = REPLACE(name, 'pintuan', 'group-buy')
WHERE name LIKE '%pintuan%';

UPDATE breeze_store_menu
SET path = REPLACE(path, 'kanJia', 'bargain')
WHERE path LIKE '%kanJia%';

UPDATE breeze_store_menu
SET path = REPLACE(path, 'kanjia', 'bargain')
WHERE path LIKE '%kanjia%';

UPDATE breeze_store_menu
SET path = REPLACE(path, 'pintuan', 'group-buy')
WHERE path LIKE '%pintuan%';

-- 校验（手工，均应 0 行）：
-- SELECT id, name, path, front_route, permission FROM breeze_menu
--  WHERE name LIKE '%pintuan%' OR name LIKE '%kanjia%' OR name LIKE '%kanJia%'
--     OR path LIKE '%pintuan%' OR path LIKE '%kanjia%' OR path LIKE '%kanJia%'
--     OR front_route LIKE '%pintuan%' OR front_route LIKE '%kanjia%' OR front_route LIKE '%kanJia%'
--     OR permission LIKE '%pintuan%' OR permission LIKE '%kanJia%' OR permission LIKE '%kanjia%';
-- SELECT id, name, path, front_route, permission FROM breeze_store_menu
--  WHERE name LIKE '%pintuan%' OR name LIKE '%kanjia%' OR name LIKE '%kanJia%'
--     OR path LIKE '%pintuan%' OR path LIKE '%kanjia%' OR path LIKE '%kanJia%'
--     OR front_route LIKE '%pintuan%' OR front_route LIKE '%kanjia%' OR front_route LIKE '%kanJia%'
--     OR permission LIKE '%pintuan%' OR permission LIKE '%kanJia%' OR permission LIKE '%kanjia%';
