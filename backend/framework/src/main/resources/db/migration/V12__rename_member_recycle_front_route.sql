-- 会员回收站菜单的 front_route 与新页面文件对齐
--
-- 菜单里是驼峰的 `member/list/memberRecycle`，而视图文件按项目规范统一 kebab-case
-- （`member/list/member-recycle.vue`）。不改菜单的话，页面建好了也点不进去
-- （`check-menu-views` 会报 front_route 找不到视图）。
-- 用旧值精确匹配，可重复执行。

UPDATE breeze_menu
SET front_route = 'member/list/member-recycle'
WHERE front_route = 'member/list/memberRecycle';

-- 校验：应返回 0 行
-- SELECT id, front_route FROM breeze_menu WHERE front_route = 'member/list/memberRecycle';
