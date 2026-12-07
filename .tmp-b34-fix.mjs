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

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/AppVersionManagerController.java', [
  ['public ResultMessage<IPage<AppVersion>> getByPage(PageVO page, String type) {', 'public ResultMessage<IPage<AppVersionVO>> getByPage(PageVO page, String type) {'],
  ['return ResultUtil.data(this.appVersionService.pageByType(type, page));',
   'return ResultUtil.data(this.appVersionService\n                  .pageByType(type, page)\n                  .convert(SystemConvertMapper.INSTANCE::toAppVersionVO));'],
], ['cn.lili.modules.system.convert.SystemConvertMapper', 'cn.lili.modules.system.entity.vo.AppVersionVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/FeedbackManagerController.java', [
  ['public ResultMessage<Feedback> getFeedback(', 'public ResultMessage<FeedbackVO> getFeedback('],
  ['return ResultUtil.data(this.feedbackService.getById(id));',
   'return ResultUtil.data(PageConvertMapper.INSTANCE.toFeedbackVO(this.feedbackService.getById(id)));'],
  ['public ResultMessage<IPage<Feedback>> page(PageVO pageVO) {', 'public ResultMessage<IPage<FeedbackVO>> page(PageVO pageVO) {'],
  ['return ResultUtil.data(feedbackService.page(PageUtil.initPage(pageVO)));',
   'return ResultUtil.data(feedbackService\n                  .page(PageUtil.initPage(pageVO))\n                  .convert(PageConvertMapper.INSTANCE::toFeedbackVO));'],
], ['cn.lili.modules.page.convert.PageConvertMapper', 'cn.lili.modules.page.entity.vos.FeedbackVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/store/BillManagerController.java', [
  ['public ResultMessage<Bill> get(@PathVariable @NotNull String id) {', 'public ResultMessage<BillVO> get(@PathVariable @NotNull String id) {'],
  ['return ResultUtil.data(billService.getById(id));',
   'return ResultUtil.data(StoreConvertMapper.INSTANCE.toBillVO(billService.getById(id)));'],
], ['cn.lili.modules.store.convert.StoreConvertMapper', 'cn.lili.modules.store.entity.vos.BillVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/member/BillStoreController.java', [
  ['public ResultMessage<Bill> get(@PathVariable String id) {', 'public ResultMessage<BillVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(OperationalJudgment.judgment(billService.getById(id), o -> null, o -> o.getStoreId()));',
   'return ResultUtil.data(StoreConvertMapper.INSTANCE.toBillVO(\n                  OperationalJudgment.judgment(billService.getById(id), o -> null, o -> o.getStoreId())));'],
], ['cn.lili.modules.store.convert.StoreConvertMapper', 'cn.lili.modules.store.entity.vos.BillVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/goods/GoodsGroupManagerController.java', [
  ['public ResultMessage<IPage<GoodsGroup>> getByPage(PageVO page) {', 'public ResultMessage<IPage<GoodsGroupVO>> getByPage(PageVO page) {'],
  ['return ResultUtil.data(goodsGroupService.getByPage(page));',
   'return ResultUtil.data(goodsGroupService\n                  .getByPage(page)\n                  .convert(GoodsConvertMapper.INSTANCE::toGoodsGroupVO));'],
  ['public ResultMessage<GoodsGroup> get(@PathVariable String id) {', 'public ResultMessage<GoodsGroupVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(goodsGroupService.getById(id));',
   'return ResultUtil.data(GoodsConvertMapper.INSTANCE.toGoodsGroupVO(goodsGroupService.getById(id)));'],
], ['cn.lili.modules.goods.convert.GoodsConvertMapper', 'cn.lili.modules.goods.entity.vos.GoodsGroupVO'])
