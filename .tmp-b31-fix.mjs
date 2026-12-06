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

const W = 'cn.lili.modules.wxchannels.convert.WxChannelConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wxchannels/WxChannelCategoryManagerController.java', [
  ['public ResultMessage<IPage<WxChannelCategory>> page(PageVO page, String status) {', 'public ResultMessage<IPage<WxChannelCategoryVO>> page(PageVO page, String status) {'],
  ['return ResultUtil.data(wxChannelCategoryService.page(page, status));',
   'return ResultUtil.data(wxChannelCategoryService\n                  .page(page, status)\n                  .convert(WxChannelConvertMapper.INSTANCE::toCategoryVO));'],
  ['public ResultMessage<WxChannelCategory> update(@PathVariable String id, @RequestBody WxChannelCategory body) {', 'public ResultMessage<WxChannelCategoryVO> update(\n              @PathVariable String id, @RequestBody WxChannelCategory body) {'],
  ['return ResultUtil.data(body);',
   'return ResultUtil.data(WxChannelConvertMapper.INSTANCE.toCategoryVO(body));'],
], [W, 'cn.lili.modules.wxchannels.entity.vo.WxChannelCategoryVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wxchannels/WxChannelGoodsManagerController.java', [
  ['public ResultMessage<IPage<WxChannelGoods>> page(WxChannelGoodsSearchParams params) {', 'public ResultMessage<IPage<WxChannelGoodsVO>> page(WxChannelGoodsSearchParams params) {'],
  ['return ResultUtil.data(wxChannelGoodsService.page(params));',
   'return ResultUtil.data(wxChannelGoodsService\n                  .page(params)\n                  .convert(WxChannelConvertMapper.INSTANCE::toGoodsVO));'],
  ['public ResultMessage<WxChannelGoods> update(@PathVariable String id, @RequestBody WxChannelGoods body) {', 'public ResultMessage<WxChannelGoodsVO> update(\n              @PathVariable String id, @RequestBody WxChannelGoods body) {'],
  ['return ResultUtil.data(body);',
   'return ResultUtil.data(WxChannelConvertMapper.INSTANCE.toGoodsVO(body));'],
], [W, 'cn.lili.modules.wxchannels.entity.vo.WxChannelGoodsVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wxchannels/WxChannelOrderManagerController.java', [
  ['public ResultMessage<IPage<WxChannelOrder>> page(WxChannelOrderSearchParams params) {', 'public ResultMessage<IPage<WxChannelOrderVO>> page(WxChannelOrderSearchParams params) {'],
  ['return ResultUtil.data(wxChannelOrderService.page(params));',
   'return ResultUtil.data(wxChannelOrderService\n                  .page(params)\n                  .convert(WxChannelConvertMapper.INSTANCE::toOrderVO));'],
  ['public ResultMessage<WxChannelOrder> get(@PathVariable String id) {', 'public ResultMessage<WxChannelOrderVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(wxChannelOrderService.getById(id));',
   'return ResultUtil.data(WxChannelConvertMapper.INSTANCE.toOrderVO(wxChannelOrderService.getById(id)));'],
], [W, 'cn.lili.modules.wxchannels.entity.vo.WxChannelOrderVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wxchannels/WxChannelRefundManagerController.java', [
  ['public ResultMessage<IPage<WxChannelRefund>> page(WxChannelRefundSearchParams params) {', 'public ResultMessage<IPage<WxChannelRefundVO>> page(WxChannelRefundSearchParams params) {'],
  ['return ResultUtil.data(wxChannelRefundService.page(params));',
   'return ResultUtil.data(wxChannelRefundService\n                  .page(params)\n                  .convert(WxChannelConvertMapper.INSTANCE::toRefundVO));'],
  ['public ResultMessage<WxChannelRefund> get(@PathVariable String id) {', 'public ResultMessage<WxChannelRefundVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(wxChannelRefundService.getById(id));',
   'return ResultUtil.data(WxChannelConvertMapper.INSTANCE.toRefundVO(wxChannelRefundService.getById(id)));'],
], [W, 'cn.lili.modules.wxchannels.entity.vo.WxChannelRefundVO'])
