import fs from 'node:fs'

// mapper: Menu -> MenuVO
const m = 'backend/framework/src/main/java/cn/lili/modules/permission/convert/PermissionConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toMenuVO(')) {
  const add = `
    /**
     * 菜单实体 → 菜单视图。
     *
     * @param menu 菜单实体
     * @return 菜单视图
     */
    MenuVO toMenuVO(Menu menu);

    /**
     * 角色实体 → 角色视图。
     *
     * @param role 角色实体
     * @return 角色视图
     */
    RoleVO toRoleVO(Role role);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  if (!mt.includes('import cn.lili.modules.permission.entity.vo.RoleVO;')) mt = mt.replace(/^import /m, 'import cn.lili.modules.permission.entity.vo.RoleVO;\nimport ')
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

function patch(file, rules) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  if (!t.includes('import cn.lili.modules.permission.convert.PermissionConvertMapper;')) t = t.replace(/^import /m, 'import cn.lili.modules.permission.convert.PermissionConvertMapper;\nimport ')
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/permission/MenuManagerController.java', [
  ['public ResultMessage<List<Menu>> searchPermissionList(MenuSearchParams searchParams) {', 'public ResultMessage<List<MenuVO>> searchPermissionList(MenuSearchParams searchParams) {'],
  ['return ResultUtil.data(menuService.searchList(searchParams));',
   'return ResultUtil.data(menuService.searchList(searchParams).stream()\n                  .map(PermissionConvertMapper.INSTANCE::toMenuVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<Menu> add(Menu menu) {', 'public ResultMessage<MenuVO> add(Menu menu) {'],
  ['return ResultUtil.data(menu);', 'return ResultUtil.data(PermissionConvertMapper.INSTANCE.toMenuVO(menu));'],
  ['public ResultMessage<Menu> edit(@PathVariable String id, Menu menu) {', 'public ResultMessage<MenuVO> edit(@PathVariable String id, Menu menu) {'],
  ['public ResultMessage<Menu> delByIds(@PathVariable List<String> ids) {', 'public ResultMessage<Object> delByIds(@PathVariable List<String> ids) {'],
])
