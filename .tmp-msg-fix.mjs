import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = []
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss.push(from.slice(0, 40)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const MM = 'cn.lili.modules.member.convert.MemberConvertMapper'
const W = 'cn.lili.modules.wechat.convert.WechatConvertMapper'
const IM = 'cn.lili.modules.im.convert.ImConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/message/MemberNoticeLogManagerController.java', [
  ['public ResultMessage<MemberNoticeLog> get(@PathVariable String id) {', 'public ResultMessage<MemberNoticeLogVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(memberNoticeLog);', 'return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberNoticeLogVO(memberNoticeLog));'],
  ['public ResultMessage<List<MemberNoticeLog>> getAll() {', 'public ResultMessage<List<MemberNoticeLogVO>> getAll() {'],
  ['return ResultUtil.data(list);', 'return ResultUtil.data(list.stream()\n                  .map(MemberConvertMapper.INSTANCE::toMemberNoticeLogVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<IPage<MemberNoticeLog>> getByPage(PageVO page) {', 'public ResultMessage<IPage<MemberNoticeLogVO>> getByPage(PageVO page) {'],
  ['return ResultUtil.data(data);', 'return ResultUtil.data(data.convert(MemberConvertMapper.INSTANCE::toMemberNoticeLogVO));'],
  ['public ResultMessage<MemberNoticeLog> saveOrUpdate(MemberNoticeLog memberNoticeLog) {', 'public ResultMessage<MemberNoticeLogVO> saveOrUpdate(MemberNoticeLog memberNoticeLog) {'],
], [MM, 'cn.lili.modules.member.entity.vo.MemberNoticeLogVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/message/MemberNoticeSenterManagerController.java', [
  ['public ResultMessage<MemberNoticeSenter> get(@PathVariable String id) {', 'public ResultMessage<MemberNoticeSenterVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(memberNoticeSenter);', 'return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberNoticeSenterVO(memberNoticeSenter));'],
  ['public ResultMessage<List<MemberNoticeSenter>> getAll() {', 'public ResultMessage<List<MemberNoticeSenterVO>> getAll() {'],
  ['return ResultUtil.data(list);', 'return ResultUtil.data(list.stream()\n                  .map(MemberConvertMapper.INSTANCE::toMemberNoticeSenterVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ['public ResultMessage<IPage<MemberNoticeSenter>> getByPage(', 'public ResultMessage<IPage<MemberNoticeSenterVO>> getByPage('],
  ['return ResultUtil.data(memberNoticeSenterService.getByPage(entity, searchVo, page));',
   'return ResultUtil.data(memberNoticeSenterService\n                  .getByPage(entity, searchVo, page)\n                  .convert(MemberConvertMapper.INSTANCE::toMemberNoticeSenterVO));'],
  ['public ResultMessage<MemberNoticeSenter> saveOrUpdate(MemberNoticeSenter memberNoticeSenter) {', 'public ResultMessage<MemberNoticeSenterVO> saveOrUpdate(MemberNoticeSenter memberNoticeSenter) {'],
], [MM, 'cn.lili.modules.member.entity.vo.MemberNoticeSenterVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wechat/WechatMessageManageController.java', [
  ['public ResultMessage<WechatMessage> get(@PathVariable String id) {', 'public ResultMessage<WechatMessageVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(wechatMessage);', 'return ResultUtil.data(WechatConvertMapper.INSTANCE.toWechatMessageVO(wechatMessage));'],
  ['public ResultMessage<IPage<WechatMessage>> getByPage(PageVO page) {', 'public ResultMessage<IPage<WechatMessageVO>> getByPage(PageVO page) {'],
  ['return ResultUtil.data(data);', 'return ResultUtil.data(data.convert(WechatConvertMapper.INSTANCE::toWechatMessageVO));'],
  ['public ResultMessage<WechatMessage> save(WechatMessage wechatMessage) {', 'public ResultMessage<WechatMessageVO> save(WechatMessage wechatMessage) {'],
  ['public ResultMessage<WechatMessage> update(@PathVariable String id, WechatMessage wechatMessage) {', 'public ResultMessage<WechatMessageVO> update(@PathVariable String id, WechatMessage wechatMessage) {'],
], [W, 'cn.lili.modules.wechat.entity.vo.WechatMessageVO'])

patch('backend/im-api/src/main/java/cn/lili/controller/ImMessageController.java', [
  ['public ResultMessage<ImMessage> get(@PathVariable String id) {', 'public ResultMessage<ImMessageVO> get(@PathVariable String id) {'],
  ['return ResultUtil.data(imMessage);', 'return ResultUtil.data(ImConvertMapper.INSTANCE.toImMessageVO(imMessage));'],
  ['public ResultMessage<List<ImMessage>> historyMessage(MessageQueryParams messageQueryParams) {', 'public ResultMessage<List<ImMessageVO>> historyMessage(MessageQueryParams messageQueryParams) {'],
  ['public ResultMessage<ImMessage> save(ImMessage imMessage) {', 'public ResultMessage<ImMessageVO> save(ImMessage imMessage) {'],
  ['public ResultMessage<ImMessage> update(@PathVariable String id, ImMessage imMessage) {', 'public ResultMessage<ImMessageVO> update(@PathVariable String id, ImMessage imMessage) {'],
], [IM, 'cn.lili.modules.im.entity.vo.ImMessageVO'])
