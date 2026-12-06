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

const MM = 'cn.lili.modules.member.convert.MemberConvertMapper'
const SRVO = 'cn.lili.modules.member.entity.vo.StoreRoleVO'
const MSG = 'cn.lili.modules.message.convert.MessageConvertMapper'
const MMVO = 'cn.lili.modules.message.entity.vo.MemberMessageVO'
const OM = 'cn.lili.modules.order.convert.OrderConvertMapper'
const OIVO = 'cn.lili.modules.order.order.entity.vo.OrderInfoVO'

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/permission/StoreRoleController.java', [
  ['public ResultMessage<StoreRole> add(StoreRole storeRole) {', 'public ResultMessage<StoreRoleVO> add(StoreRole storeRole) {'],
  ['return ResultUtil.data(storeRole);', 'return ResultUtil.data(MemberConvertMapper.INSTANCE.toStoreRoleVO(storeRole));'],
  ['public ResultMessage<Page<StoreRole>> page(PageVO pageVo, StoreRole storeRole) {', 'public ResultMessage<IPage<StoreRoleVO>> page(PageVO pageVo, StoreRole storeRole) {'],
  ['return ResultUtil.data(page);', 'return ResultUtil.data(page.convert(MemberConvertMapper.INSTANCE::toStoreRoleVO));'],
  ['public ResultMessage<StoreRole> edit(@PathVariable String roleId, StoreRole storeRole) {', 'public ResultMessage<StoreRoleVO> edit(@PathVariable String roleId, StoreRole storeRole) {'],
], [MM, SRVO, 'com.baomidou.mybatisplus.core.metadata.IPage'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/message/MemberMessageManagerController.java', [
  ['public ResultMessage<IPage<MemberMessage>> getByCondition(', 'public ResultMessage<IPage<MemberMessageVO>> getByCondition('],
  ['return ResultUtil.data(page);', 'return ResultUtil.data(page.convert(MessageConvertMapper.INSTANCE::toMemberMessageVO));'],
], [MSG, MMVO])

patch('backend/buyer-api/src/main/java/cn/lili/controller/message/MemberMessageBuyerController.java', [
  ['public ResultMessage<IPage<MemberMessage>> page(MemberMessageQueryVO memberMessageQueryVO, PageVO page) {', 'public ResultMessage<IPage<MemberMessageVO>> page(MemberMessageQueryVO memberMessageQueryVO, PageVO page) {'],
  ['return ResultUtil.data(memberMessageService.getPage(memberMessageQueryVO, page));',
   'return ResultUtil.data(memberMessageService\n                  .getPage(memberMessageQueryVO, page)\n                  .convert(MessageConvertMapper.INSTANCE::toMemberMessageVO));'],
  ['public ResultMessage<MemberMessage> get(@PathVariable("message_id") String messageId) {', 'public ResultMessage<MemberMessageVO> get(@PathVariable("message_id") String messageId) {'],
  ['return ResultUtil.data(memberMessage);', 'return ResultUtil.data(MessageConvertMapper.INSTANCE.toMemberMessageVO(memberMessage));'],
], [MSG, MMVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/order/OrderManagerController.java', [
  ['public ResultMessage<Order> consignee(', 'public ResultMessage<OrderInfoVO> consignee('],
  ['return ResultUtil.data(orderService.updateConsignee(orderSn, memberAddressDTO));',
   'return ResultUtil.data(new OrderInfoVO(orderService.updateConsignee(orderSn, memberAddressDTO), null));'],
  ['public ResultMessage<Order> updateOrderPrice(', 'public ResultMessage<OrderInfoVO> updateOrderPrice('],
  ['return ResultUtil.data(orderPriceService.updatePrice(orderSn, price));',
   'return ResultUtil.data(new OrderInfoVO(orderPriceService.updatePrice(orderSn, price), null));'],
  ['public ResultMessage<Order> cancel(@PathVariable String orderSn, @RequestParam String reason) {', 'public ResultMessage<OrderInfoVO> cancel(@PathVariable String orderSn, @RequestParam String reason) {'],
  ['return ResultUtil.data(orderService.cancel(orderSn, reason));',
   'return ResultUtil.data(new OrderInfoVO(orderService.cancel(orderSn, reason), null));'],
], [OIVO])
