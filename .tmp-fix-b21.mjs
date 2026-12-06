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

const L = 'cn.lili.modules.live.convert.LiveConvertMapper'
const LMVO = 'cn.lili.modules.live.entity.vos.LiveMessageVO'
const LGVO = 'cn.lili.modules.live.entity.vos.LiveGoodsVO'
const SYS = 'cn.lili.modules.system.convert.SystemConvertMapper'
const NVO = 'cn.lili.modules.system.entity.vo.NoticeMessageVO'
const A = 'cn.lili.modules.appointment.convert.AppointmentConvertMapper'
const AVO = 'cn.lili.modules.appointment.entity.vo.AppointmentSystemFormVO'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/live/LiveMessageManagerController.java', [
  ['public ResultMessage<IPage<LiveMessage>> getByPage(LiveMessageSearchDTO liveMessageSearchDTO) {', 'public ResultMessage<IPage<LiveMessageVO>> getByPage(LiveMessageSearchDTO liveMessageSearchDTO) {'],
  ['return ResultUtil.data(liveMessageService.queryMessagePage(liveMessageSearchDTO));',
   'return ResultUtil.data(liveMessageService\n                  .queryMessagePage(liveMessageSearchDTO)\n                  .convert(LiveConvertMapper.INSTANCE::toLiveMessageVO));'],
  ['public ResultMessage<LiveMessage> authMessage(@RequestBody LiveMessage liveMessage) {', 'public ResultMessage<LiveMessageVO> authMessage(@RequestBody LiveMessage liveMessage) {'],
  ['return ResultUtil.data(liveMessage);', 'return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveMessageVO(liveMessage));'],
  ['public ResultMessage<LiveMessage> getById(@NotNull(message = "消息ID不能为空") @PathVariable String id) {', 'public ResultMessage<LiveMessageVO> getById(@NotNull(message = "消息ID不能为空") @PathVariable String id) {'],
  ['return ResultUtil.data(liveMessageService.getById(id));',
   'return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveMessageVO(liveMessageService.getById(id)));'],
], [L, LMVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/live/LiveGoodsManagerController.java', [
  ['public ResultMessage<List<LiveGoods>> getByLiveId(', 'public ResultMessage<List<LiveGoodsVO>> getByLiveId('],
  ['return ResultUtil.data(liveGoodsService.queryByLiveId(liveId));',
   'return ResultUtil.data(liveGoodsService.queryByLiveId(liveId).stream()\n                  .map(LiveConvertMapper.INSTANCE::toLiveGoodsVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<List<LiveGoods>> getByCache(', 'public ResultMessage<List<LiveGoodsVO>> getByCache('],
  ['return ResultUtil.data(liveGoodsService.getByCache(liveId));',
   'return ResultUtil.data(liveGoodsService.getByCache(liveId).stream()\n                  .map(LiveConvertMapper.INSTANCE::toLiveGoodsVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<List<LiveGoods>> getByIds(@RequestParam List<String> ids) {', 'public ResultMessage<List<LiveGoodsVO>> getByIds(@RequestParam List<String> ids) {'],
  ['return ResultUtil.data(liveGoodsService.getLiveGoodsById(ids));',
   'return ResultUtil.data(liveGoodsService.getLiveGoodsById(ids).stream()\n                  .map(LiveConvertMapper.INSTANCE::toLiveGoodsVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<LiveGoods> getById(@NotNull(message = "商品ID不能为空") @PathVariable String id) {', 'public ResultMessage<LiveGoodsVO> getById(@NotNull(message = "商品ID不能为空") @PathVariable String id) {'],
  ['return ResultUtil.data(liveGoodsService.getById(id));',
   'return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveGoodsVO(liveGoodsService.getById(id)));'],
], [L, LGVO])

patch('backend/buyer-api/src/main/java/cn/lili/controller/live/LiveMessageBuyerController.java', [
  ['public ResultMessage<LiveMessage> sendMessage(@RequestBody LiveMessage liveMessage) {', 'public ResultMessage<LiveMessageVO> sendMessage(@RequestBody LiveMessage liveMessage) {'],
  ['return ResultUtil.data(liveMessage);', 'return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveMessageVO(liveMessage));'],
], [L, LMVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/setting/NoticeMessageManagerController.java', [
  ['public ResultMessage<IPage<NoticeMessage>> getPage(PageVO pageVO, String type) {', 'public ResultMessage<IPage<NoticeMessageVO>> getPage(PageVO pageVO, String type) {'],
  ['return ResultUtil.data(noticeMessageService.getMessageTemplate(pageVO, type));',
   'return ResultUtil.data(noticeMessageService\n                  .getMessageTemplate(pageVO, type)\n                  .convert(SystemConvertMapper.INSTANCE::toNoticeMessageVO));'],
  ['public ResultMessage<NoticeMessage> updateNoticeTemplate(', 'public ResultMessage<NoticeMessageVO> updateNoticeTemplate('],
  ['public ResultMessage<NoticeMessage> status(@PathVariable String id, @PathVariable String status) {', 'public ResultMessage<NoticeMessageVO> status(@PathVariable String id, @PathVariable String status) {'],
  ['return ResultUtil.data(messageTemplate);', 'return ResultUtil.data(SystemConvertMapper.INSTANCE.toNoticeMessageVO(messageTemplate));'],
  ['public ResultMessage<NoticeMessage> emailStatus(@PathVariable String id, @PathVariable String status) {', 'public ResultMessage<NoticeMessageVO> emailStatus(@PathVariable String id, @PathVariable String status) {'],
], [SYS, NVO])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/appointment/AppointmentStoreController.java', [
  ['public ResultMessage<IPage<AppointmentSystemForm>> pageSystemForms(', 'public ResultMessage<IPage<AppointmentSystemFormVO>> pageSystemForms('],
  ['public ResultMessage<List<AppointmentSystemForm>> listEnabledSystemForms() {', 'public ResultMessage<List<AppointmentSystemFormVO>> listEnabledSystemForms() {'],
  ['public ResultMessage<AppointmentSystemForm> getSystemForm(@PathVariable String id) {', 'public ResultMessage<AppointmentSystemFormVO> getSystemForm(@PathVariable String id) {'],
  ['public ResultMessage<AppointmentSystemForm> saveSystemForm(@Valid @RequestBody AppointmentSystemFormDTO dto) {', 'public ResultMessage<AppointmentSystemFormVO> saveSystemForm(@Valid @RequestBody AppointmentSystemFormDTO dto) {'],
], [A, AVO])
