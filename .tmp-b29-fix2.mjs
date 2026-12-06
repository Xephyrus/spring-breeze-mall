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

const M = 'cn.lili.modules.member.convert.MemberConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberBenefitManagerController.java', [
  ['public ResultMessage<IPage<MemberBenefit>> getByPage(', 'public ResultMessage<IPage<MemberBenefitVO>> getByPage('],
  ['public ResultMessage<List<MemberBenefit>> list(@RequestParam(required = false) Boolean onlyOpen) {', 'public ResultMessage<List<MemberBenefitVO>> list(\n              @RequestParam(required = false) Boolean onlyOpen) {'],
], [M, 'cn.lili.modules.member.entity.vo.MemberBenefitVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberGroupManagerController.java', [
  ['public ResultMessage<MemberGroup> get(@PathVariable String id) {', 'public ResultMessage<MemberGroupVO> get(@PathVariable String id) {'],
  ['public ResultMessage<IPage<MemberGroup>> getByPage(PageVO page) {', 'public ResultMessage<IPage<MemberGroupVO>> getByPage(PageVO page) {'],
  ['public ResultMessage<IPage<MemberGroupUser>> getGroupUsers(@PathVariable String groupId, PageVO page) {', 'public ResultMessage<IPage<MemberGroupUserVO>> getGroupUsers(\n              @PathVariable String groupId, PageVO page) {'],
], [M, 'cn.lili.modules.member.entity.vo.MemberGroupVO', 'cn.lili.modules.member.entity.vo.MemberGroupUserVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/message/MemberNoticeManagerController.java', [
  ['public ResultMessage<MemberNotice> get(@PathVariable String id) {', 'public ResultMessage<MemberNoticeVO> get(@PathVariable String id) {'],
  ['public ResultMessage<IPage<MemberNotice>> getByPage(PageVO page) {', 'public ResultMessage<IPage<MemberNoticeVO>> getByPage(PageVO page) {'],
], [M, 'cn.lili.modules.member.entity.vo.MemberNoticeVO'])

for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/wallet/MemberWithdrawApplyManagerController.java',
  'backend/buyer-api/src/main/java/cn/lili/controller/wallet/MemberWithdrawApplyBuyerController.java',
]) {
  patch(f, [
    ['public ResultMessage<IPage<MemberWithdrawApply>> getByPage(', 'public ResultMessage<IPage<MemberWithdrawApplyVO>> getByPage('],
  ], [M, 'cn.lili.modules.member.entity.vo.MemberWithdrawApplyVO'])
}

patch('backend/buyer-api/src/main/java/cn/lili/controller/member/MemberSignBuyerController.java', [
  ['public ResultMessage<List<MemberSign>> memberSign(String time) {', 'public ResultMessage<List<MemberSignVO>> memberSign(String time) {'],
], [M, 'cn.lili.modules.member.entity.vo.MemberSignVO'])

patch('backend/buyer-api/src/main/java/cn/lili/controller/member/PointsHistoryBuyerController.java', [
  ['public ResultMessage<IPage<MemberPointsHistory>> getByPage(PageVO page) {', 'public ResultMessage<IPage<MemberPointsHistoryVO>> getByPage(PageVO page) {'],
], [M, 'cn.lili.modules.member.entity.vo.MemberPointsHistoryVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/statistics/MemberStatisticsManagerController.java', [
  ['public ResultMessage<List<MemberStatisticsData>> getByList(StatisticsQueryParam statisticsQueryParam) {', 'public ResultMessage<List<MemberStatisticsDataVO>> getByList(\n              StatisticsQueryParam statisticsQueryParam) {'],
], [M, 'cn.lili.modules.member.entity.vo.MemberStatisticsDataVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberGradeManagerController.java', [
  ['public ResultMessage<List<MemberGrade>> getByPage() {', 'public ResultMessage<List<MemberGradeDetailVO>> getByPage() {'],
  ['public ResultMessage<IPage<MemberExperienceLog>> getExperienceByPage(', 'public ResultMessage<IPage<MemberExperienceLogVO>> getExperienceByPage('],
  ['public ResultMessage<List<MemberBenefit>> getBenefits(@PathVariable String gradeId) {', 'public ResultMessage<List<MemberBenefitVO>> getBenefits(@PathVariable String gradeId) {'],
], [M, 'cn.lili.modules.member.entity.vo.MemberBenefitVO', 'cn.lili.modules.member.entity.vo.MemberExperienceLogVO'])
