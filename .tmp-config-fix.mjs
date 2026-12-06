import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

const SYS = 'cn.lili.modules.system.convert.SystemConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/order/AfterSaleReasonManagerController.java', [
  ['public ResultMessage<AfterSaleReason> get(@PathVariable String id) {', 'public ResultMessage<AfterSaleReasonVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(afterSaleReasonService.getById(id));',
   'return ResultUtil.data(AfterSaleConvertMapper.INSTANCE.toAfterSaleReasonVO(afterSaleReasonService.getById(id)));'],
  ['public ResultMessage<IPage<AfterSaleReason>> getByPage(PageVO page, @RequestParam String serviceType) {', 'public ResultMessage<IPage<AfterSaleReasonVO>> getByPage(PageVO page, @RequestParam String serviceType) {'],
  ['return ResultUtil.data(afterSaleReasonService.pageByServiceType(page, serviceType));',
   'return ResultUtil.data(afterSaleReasonService\n                  .pageByServiceType(page, serviceType)\n                  .convert(AfterSaleConvertMapper.INSTANCE::toAfterSaleReasonVO));'],
  ['public ResultMessage<AfterSaleReason> save(@Valid AfterSaleReason afterSaleReason) {', 'public ResultMessage<AfterSaleReasonVO> save(@Valid AfterSaleReason afterSaleReason) {'],
  ['return ResultUtil.data(afterSaleReason);', 'return ResultUtil.data(AfterSaleConvertMapper.INSTANCE.toAfterSaleReasonVO(afterSaleReason));'],
  ['public ResultMessage<AfterSaleReason> update(', 'public ResultMessage<AfterSaleReasonVO> update('],
  ['return ResultUtil.data(afterSaleReasonService.editAfterSaleReason(afterSaleReason));',
   'return ResultUtil.data(AfterSaleConvertMapper.INSTANCE.toAfterSaleReasonVO(\n                  afterSaleReasonService.editAfterSaleReason(afterSaleReason)));'],
], ['cn.lili.modules.order.convert.OrderConvertMapper', 'cn.lili.modules.order.aftersale.convert.AfterSaleConvertMapper', 'cn.lili.modules.order.aftersale.entity.vo.AfterSaleReasonVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/LogisticsManagerController.java', [
  ['public ResultMessage<Logistics> get(@Parameter(description = "物流公司ID", required = true) @PathVariable String id) {', 'public ResultMessage<LogisticsVO> get(\n              @Parameter(description = "物流公司ID", required = true) @PathVariable String id) {'],
  ['return ResultUtil.data(logisticsService.getById(id));',
   'return ResultUtil.data(SystemConvertMapper.INSTANCE.toLogisticsVO(logisticsService.getById(id)));'],
  ['public ResultMessage<IPage<Logistics>> getByPage(PageVO page) {', 'public ResultMessage<IPage<LogisticsVO>> getByPage(PageVO page) {'],
  ['return ResultUtil.data(logisticsService.page(PageUtil.initPage(page)));',
   'return ResultUtil.data(logisticsService\n                  .page(PageUtil.initPage(page))\n                  .convert(SystemConvertMapper.INSTANCE::toLogisticsVO));'],
  ['public ResultMessage<Logistics> update(', 'public ResultMessage<LogisticsVO> update('],
  ['return ResultUtil.data(logistics);', 'return ResultUtil.data(SystemConvertMapper.INSTANCE.toLogisticsVO(logistics));'],
  ['public ResultMessage<Logistics> save(@Valid Logistics logistics) {', 'public ResultMessage<LogisticsVO> save(@Valid Logistics logistics) {'],
], [SYS, 'cn.lili.modules.system.entity.vo.LogisticsVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/message/ServiceNoticeManagerController.java', [
  ['public ResultMessage<ServiceNotice> get(@PathVariable String id) {', 'public ResultMessage<ServiceNoticeVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(serviceNotice);', 'return ResultUtil.data(SystemConvertMapper.INSTANCE.toServiceNoticeVO(serviceNotice));'],
  ['public ResultMessage<IPage<ServiceNotice>> getByPage(ServiceNotice entity, SearchVO searchVo, PageVO page) {', 'public ResultMessage<IPage<ServiceNoticeVO>> getByPage(ServiceNotice entity, SearchVO searchVo, PageVO page) {'],
  ['return ResultUtil.data(serviceNoticeService.getByPage(entity, searchVo, page));',
   'return ResultUtil.data(serviceNoticeService\n                  .getByPage(entity, searchVo, page)\n                  .convert(SystemConvertMapper.INSTANCE::toServiceNoticeVO));'],
  ['public ResultMessage<ServiceNotice> save(ServiceNotice serviceNotice) {', 'public ResultMessage<ServiceNoticeVO> save(ServiceNotice serviceNotice) {'],
  ['public ResultMessage<ServiceNotice> update(@PathVariable String id, ServiceNotice serviceNotice) {', 'public ResultMessage<ServiceNoticeVO> update(@PathVariable String id, ServiceNotice serviceNotice) {'],
], [SYS, 'cn.lili.modules.system.entity.vo.ServiceNoticeVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/other/SensitiveWordsManagerController.java', [
  ['public ResultMessage<SensitiveWords> get(', 'public ResultMessage<SensitiveWordsVO> get('],
  ['return ResultUtil.data(sensitiveWordsService.getById(id));',
   'return ResultUtil.data(SystemConvertMapper.INSTANCE.toSensitiveWordsVO(sensitiveWordsService.getById(id)));'],
  ['public ResultMessage<IPage<SensitiveWords>> getByPage(PageVO page) {', 'public ResultMessage<IPage<SensitiveWordsVO>> getByPage(PageVO page) {'],
  ['return ResultUtil.data(sensitiveWordsService.page(PageUtil.initPage(page)));',
   'return ResultUtil.data(sensitiveWordsService\n                  .page(PageUtil.initPage(page))\n                  .convert(SystemConvertMapper.INSTANCE::toSensitiveWordsVO));'],
  ['public ResultMessage<SensitiveWords> add(@Valid SensitiveWords sensitiveWords) {', 'public ResultMessage<SensitiveWordsVO> add(@Valid SensitiveWords sensitiveWords) {'],
  ['public ResultMessage<SensitiveWords> edit(', 'public ResultMessage<SensitiveWordsVO> edit('],
  ['return ResultUtil.data(sensitiveWords);', 'return ResultUtil.data(SystemConvertMapper.INSTANCE.toSensitiveWordsVO(sensitiveWords));'],
], [SYS, 'cn.lili.modules.system.entity.vo.SensitiveWordsVO'])

patch('backend/buyer-api/src/main/java/cn/lili/controller/order/AfterSaleBuyerController.java', [
  ['public ResultMessage<List<AfterSaleReason>> getAfterSaleReason(@PathVariable String serviceType) {', 'public ResultMessage<List<AfterSaleReasonVO>> getAfterSaleReason(@PathVariable String serviceType) {'],
  ['return ResultUtil.data(afterSaleReasonService.afterSaleReasonList(serviceType));',
   'return ResultUtil.data(afterSaleReasonService.afterSaleReasonList(serviceType).stream()\n                  .map(AfterSaleConvertMapper.INSTANCE::toAfterSaleReasonVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], ['cn.lili.modules.order.aftersale.entity.vo.AfterSaleReasonVO'])

patch('backend/buyer-api/src/main/java/cn/lili/controller/other/LogisticsBuyerController.java', [
  ['public ResultMessage<List<Logistics>> getByPage() {', 'public ResultMessage<List<LogisticsVO>> getByPage() {'],
  ['return ResultUtil.data(logisticsService.getOpenLogistics());',
   'return ResultUtil.data(logisticsService.getOpenLogistics().stream()\n                  .map(SystemConvertMapper.INSTANCE::toLogisticsVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
], [SYS, 'cn.lili.modules.system.entity.vo.LogisticsVO'])
