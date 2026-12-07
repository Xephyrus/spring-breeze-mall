import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = []
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss.push(from.slice(0, 45)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const OC = 'cn.lili.modules.order.convert.OrderConvertMapper'

for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/order/OrderComplaintManagerController.java',
  'backend/buyer-api/src/main/java/cn/lili/controller/order/OrderComplaintBuyerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/order/OrderComplaintStoreController.java',
]) {
  patch(f, [
    ['public ResultMessage<IPage<OrderComplaint>> get(OrderComplaintSearchParams searchParams, PageVO pageVO) {', 'public ResultMessage<IPage<OrderComplaintVO>> get(\n              OrderComplaintSearchParams searchParams, PageVO pageVO) {'],
    ['return ResultUtil.data(orderComplaintVO);', 'return ResultUtil.data(orderComplaintVO);'],
  ], ['cn.lili.modules.order.order.entity.vo.OrderComplaintVO'])
}

// 三个分页方法体（不同 service 名，逐文件处理）
for (const [f, expr] of [
  ['backend/manager-api/src/main/java/cn/lili/controller/manager/order/OrderComplaintManagerController.java', 'orderComplaintService.getOrderComplainList(searchParams, pageVO)'],
  ['backend/buyer-api/src/main/java/cn/lili/controller/order/OrderComplaintBuyerController.java', 'orderComplaintService.getOrderComplainList(searchParams, pageVO)'],
  ['backend/manager-api/src/main/java/cn/lili/controller/seller/order/OrderComplaintStoreController.java', 'orderComplaintService.getOrderComplainList(searchParams, pageVO)'],
]) {
  let t = fs.readFileSync(f, 'utf8')
  const re = /return ResultUtil\.data\(orderComplaintService\.getOrderComplainList\(searchParams, pageVO\)\);/
  if (re.test(t)) {
    t = t.replace(re, 'return ResultUtil.data(orderComplaintService\n                .getOrderComplainList(searchParams, pageVO)\n                .convert(OrderComplaintVO::new));')
    fs.writeFileSync(f, t, 'utf8')
    console.log('  ✓ page body ' + f.split('/').pop())
  } else {
    console.log('  ! page body 未匹配 ' + f.split('/').pop())
  }
}

// 买家 add
patch('backend/buyer-api/src/main/java/cn/lili/controller/order/OrderComplaintBuyerController.java', [
  ['public ResultMessage<OrderComplaint> add(@Valid OrderComplaintDTO orderComplaintDTO) {', 'public ResultMessage<OrderComplaintVO> add(@Valid OrderComplaintDTO orderComplaintDTO) {'],
  ['return ResultUtil.data(orderComplaintService.addOrderComplain(orderComplaintDTO));',
   'return ResultUtil.data(new OrderComplaintVO(\n                  orderComplaintService.addOrderComplain(orderComplaintDTO)));'],
], [])

// 权限关联
patch('backend/manager-api/src/main/java/cn/lili/controller/manager/permission/RoleMenuManagerController.java', [
  ['public ResultMessage<List<RoleMenu>> get(@PathVariable String roleId) {', 'public ResultMessage<List<RoleMenuVO>> get(@PathVariable String roleId) {'],
  ['return ResultUtil.data(roleMenuService.findByRoleId(roleId));',
   'return ResultUtil.data(roleMenuService.findByRoleId(roleId).stream()\n                .map(PermissionConvertMapper.INSTANCE::toRoleMenuVO)\n                .collect(java.util.stream.Collectors.toList()));'],
], ['cn.lili.modules.permission.convert.PermissionConvertMapper', 'cn.lili.modules.permission.entity.vo.RoleMenuVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/permission/UserRoleManagerController.java', [
  ['public ResultMessage<UserRole> get(@PathVariable String userId) {', 'public ResultMessage<UserRoleVO> get(@PathVariable String userId) {'],
  ['return ResultUtil.data(userRole);', 'return ResultUtil.data(PermissionConvertMapper.INSTANCE.toUserRoleVO(userRole));'],
  ['public ResultMessage<UserRole> update(@PathVariable String userId, List<UserRole> userRole) {', 'public ResultMessage<Object> update(@PathVariable String userId, List<UserRole> userRole) {'],
], ['cn.lili.modules.permission.convert.PermissionConvertMapper', 'cn.lili.modules.permission.entity.vo.UserRoleVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/StoreMenuRoleController.java', [
  ['public ResultMessage<List<StoreMenuRole>> get(@PathVariable String roleId) {', 'public ResultMessage<List<StoreMenuRoleVO>> get(@PathVariable String roleId) {'],
  ['return ResultUtil.data(storeMenuRoleService.findByRoleId(roleId));',
   'return ResultUtil.data(storeMenuRoleService.findByRoleId(roleId).stream()\n                .map(MemberConvertMapper.INSTANCE::toStoreMenuRoleVO)\n                .collect(java.util.stream.Collectors.toList()));'],
], ['cn.lili.modules.member.convert.MemberConvertMapper', 'cn.lili.modules.member.entity.vo.StoreMenuRoleVO'])
