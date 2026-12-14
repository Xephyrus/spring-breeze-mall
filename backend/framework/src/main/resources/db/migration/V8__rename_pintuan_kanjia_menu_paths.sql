-- 拼团/砍价：后端菜单路径去拼音（与前端 router、lazy-loading 对齐）
--
-- 前端 router 的 path / lazy-loading 的 key 都来自 breeze_menu，
-- 三处必须一致，否则菜单点开是空白页。
--
-- 注意：组件路径列名是 front_component（不是 component）；
--       历史错误写法会导致 Unknown column 并使 Flyway 记一条 success=0。

UPDATE breeze_menu SET front_component = REPLACE(front_component, 'promotions/pintuan', 'promotions/group-buy')
 WHERE front_component LIKE '%promotions/pintuan%';
UPDATE breeze_menu SET front_component = REPLACE(front_component, 'promotions/kanjia', 'promotions/bargain')
 WHERE front_component LIKE '%promotions/kanjia%';

UPDATE breeze_menu SET front_route = REPLACE(front_route, 'promotions/pintuan', 'promotions/group-buy')
 WHERE front_route LIKE '%promotions/pintuan%';
UPDATE breeze_menu SET front_route = REPLACE(front_route, 'promotions/kanjia', 'promotions/bargain')
 WHERE front_route LIKE '%promotions/kanjia%';
UPDATE breeze_menu SET front_route = REPLACE(front_route, 'manager-pintuan', 'manager-group-buy')
 WHERE front_route LIKE '%manager-pintuan%';
UPDATE breeze_menu SET front_route = REPLACE(front_route, 'add-kanJia-activity-goods', 'add-bargain-activity-goods')
 WHERE front_route LIKE '%add-kanJia-activity-goods%';
UPDATE breeze_menu SET front_route = REPLACE(front_route, 'edit-kanJia-activity-goods', 'edit-bargain-activity-goods')
 WHERE front_route LIKE '%edit-kanJia-activity-goods%';

UPDATE breeze_menu SET path = REPLACE(path, 'promotions/pintuan', 'promotions/group-buy')
 WHERE path LIKE '%promotions/pintuan%';
UPDATE breeze_menu SET path = REPLACE(path, 'promotions/kanjia', 'promotions/bargain')
 WHERE path LIKE '%promotions/kanjia%';
UPDATE breeze_menu SET path = REPLACE(path, 'manager-pintuan', 'manager-group-buy')
 WHERE path LIKE '%manager-pintuan%';
UPDATE breeze_menu SET path = REPLACE(path, 'add-kanJia-activity-goods', 'add-bargain-activity-goods')
 WHERE path LIKE '%add-kanJia-activity-goods%';
UPDATE breeze_menu SET path = REPLACE(path, 'edit-kanJia-activity-goods', 'edit-bargain-activity-goods')
 WHERE path LIKE '%edit-kanJia-activity-goods%';

-- 校验：应返回 0 行
-- SELECT id, name, path, front_route, front_component FROM breeze_menu
--  WHERE path LIKE '%pintuan%' OR path LIKE '%kanJia%'
--     OR front_route LIKE '%pintuan%' OR front_route LIKE '%kanJia%'
--     OR front_component LIKE '%pintuan%' OR front_component LIKE '%kanjia%';
