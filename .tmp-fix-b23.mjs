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

const OM = 'cn.lili.modules.order.convert.OrderConvertMapper'
const OLVO = 'cn.lili.modules.order.trade.entity.vo.OrderLogVO'
const WM = 'cn.lili.modules.wallet.convert.WalletConvertMapper'
const RVO = 'cn.lili.modules.wallet.entity.vo.RechargeVO'
const PM = 'cn.lili.modules.permission.convert.PermissionConvertMapper'
const DRVO = 'cn.lili.modules.permission.entity.vo.DepartmentRoleVO'
const DVO = 'cn.lili.modules.permission.entity.vo.DepartmentVO'
const SMVO = 'cn.lili.modules.member.entity.vo.StoreMenuVO'
const MM = 'cn.lili.modules.member.convert.MemberConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/order/OrderLogManagerController.java', [
  ['public ResultMessage<OrderLog> get(@PathVariable String id) {', 'public ResultMessage<OrderLogVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(orderLogService.getById(id));', 'return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderLogVO(orderLogService.getById(id)));'],
  ['public ResultMessage<IPage<OrderLog>> getByPage(OrderLog entity, SearchVO searchVo, PageVO page) {', 'public ResultMessage<IPage<OrderLogVO>> getByPage(OrderLog entity, SearchVO searchVo, PageVO page) {'],
  ['return ResultUtil.data(orderLogService.getByPage(entity, searchVo, page));',
   'return ResultUtil.data(orderLogService\n                  .getByPage(entity, searchVo, page)\n                  .convert(OrderConvertMapper.INSTANCE::toOrderLogVO));'],
], [OM, OLVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/order/OrderLogStoreController.java', [
  ['public ResultMessage<List<OrderLog>> get(@PathVariable String orderSn) {', 'public ResultMessage<List<OrderLogVO>> get(@PathVariable String orderSn) {'],
  ['return ResultUtil.data(orderLogService.getOrderLog(orderSn));',
   'return ResultUtil.data(orderLogService.getOrderLog(orderSn).stream()\n                  .map(OrderConvertMapper.INSTANCE::toOrderLogVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], [OM, OLVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wallet/RechargeManagerController.java', [
  ['public ResultMessage<IPage<Recharge>> getByPage(PageVO page, RechargeQueryVO rechargeQueryVO) {', 'public ResultMessage<IPage<RechargeVO>> getByPage(PageVO page, RechargeQueryVO rechargeQueryVO) {'],
  ['return ResultUtil.data(rechargePage);', 'return ResultUtil.data(rechargePage.convert(WalletConvertMapper.INSTANCE::toRechargeVO));'],
], [WM, RVO])

patch('backend/buyer-api/src/main/java/cn/lili/controller/wallet/RechargeBuyerController.java', [
  ['public ResultMessage<IPage<Recharge>> getByPage(PageVO page) {', 'public ResultMessage<IPage<RechargeVO>> getByPage(PageVO page) {'],
  ['return ResultUtil.data(rechargePage);', 'return ResultUtil.data(rechargePage.convert(WalletConvertMapper.INSTANCE::toRechargeVO));'],
], [WM, RVO])

patch('backend/buyer-api/src/main/java/cn/lili/controller/order/RechargeTradeBuyerController.java', [
  ['public ResultMessage<Recharge> create(', 'public ResultMessage<RechargeVO> create('],
  ['return ResultUtil.data(recharge);', 'return ResultUtil.data(WalletConvertMapper.INSTANCE.toRechargeVO(recharge));'],
], [WM, RVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/permission/DepartmentManagerController.java', [
  ['public ResultMessage<Department> get(@PathVariable String id) {', 'public ResultMessage<DepartmentVO> get(@PathVariable String id) {'],
  ['public ResultMessage<Department> save(@Validated Department department) {', 'public ResultMessage<DepartmentVO> save(@Validated Department department) {'],
  ['public ResultMessage<Department> update(@PathVariable String id, @Validated Department department) {', 'public ResultMessage<DepartmentVO> update(@PathVariable String id, @Validated Department department) {'],
  ['return ResultUtil.data(department);', 'return ResultUtil.data(PermissionConvertMapper.INSTANCE.toDepartmentVO(department));'],
], [PM, DVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/permission/DepartmentRoleManagerController.java', [
  ['public ResultMessage<List<DepartmentRole>> get(@PathVariable String departmentId) {', 'public ResultMessage<List<DepartmentRoleVO>> get(@PathVariable String departmentId) {'],
  ['return ResultUtil.data(departmentRoleService.listByDepartmentId(departmentId));',
   'return ResultUtil.data(departmentRoleService.listByDepartmentId(departmentId).stream()\n                  .map(PermissionConvertMapper.INSTANCE::toDepartmentRoleVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<DepartmentRole> update(', 'public ResultMessage<Object> update('],
], [PM, DRVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/StoreDepartmentRoleController.java', [
  ['public ResultMessage<DepartmentRole> update(', 'public ResultMessage<Object> update('],
], [])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/permission/StoreMenuManagerController.java', [
  ['public ResultMessage<List<StoreMenu>> searchPermissionList(MenuSearchParams searchParams) {', 'public ResultMessage<List<StoreMenuVO>> searchPermissionList(MenuSearchParams searchParams) {'],
  ['return ResultUtil.data(storeMenuService.searchList(searchParams));',
   'return ResultUtil.data(storeMenuService.searchList(searchParams).stream()\n                  .map(MemberConvertMapper.INSTANCE::toStoreMenuVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<StoreMenu> add(StoreMenu menu) {', 'public ResultMessage<StoreMenuVO> add(StoreMenu menu) {'],
  ['public ResultMessage<StoreMenu> edit(@PathVariable String id, StoreMenu menu) {', 'public ResultMessage<StoreMenuVO> edit(@PathVariable String id, StoreMenu menu) {'],
  ['return ResultUtil.data(menu);', 'return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreMenuVO(menu));'],
], [MM, SMVO])
