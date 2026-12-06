import fs from 'node:fs'

function patch(file, rules) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/permission/RoleManagerController.java', [
  ['public ResultMessage<Role> add(Role role) {', 'public ResultMessage<RoleVO> add(Role role) {'],
  ['return ResultUtil.data(role);', 'return ResultUtil.data(PermissionConvertMapper.INSTANCE.toRoleVO(role));'],
  ['public ResultMessage<Page<Role>> add(PageVO pageVo, Role role) {', 'public ResultMessage<IPage<RoleVO>> add(PageVO pageVo, Role role) {'],
  ['return ResultUtil.data(page);', 'return ResultUtil.data(page.convert(PermissionConvertMapper.INSTANCE::toRoleVO));'],
  ['public ResultMessage<Role> edit(@PathVariable String roleId, Role role) {', 'public ResultMessage<RoleVO> edit(@PathVariable String roleId, Role role) {'],
  ['public ResultMessage<Role> delByIds(@PathVariable List<String> ids) {', 'public ResultMessage<Object> delByIds(@PathVariable List<String> ids) {'],
])
patch('backend/manager-api/src/main/java/cn/lili/controller/manager/permission/StoreMenuManagerController.java', [
  ['public ResultMessage<Menu> delByIds(@PathVariable List<String> ids) {', 'public ResultMessage<Object> delByIds(@PathVariable List<String> ids) {'],
])
patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/StoreRoleController.java', [
  ['public ResultMessage<Role> delByIds(@PathVariable List<String> ids) {', 'public ResultMessage<Object> delByIds(@PathVariable List<String> ids) {'],
])
