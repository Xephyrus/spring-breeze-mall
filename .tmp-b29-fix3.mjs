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

const M = 'cn.lili.modules.member.convert.MemberConvertMapper'
const collect = (expr, ref) => `return ResultUtil.data((${expr}).stream().map(MemberConvertMapper.INSTANCE::${ref}).collect(java.util.stream.Collectors.toList()));`

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberBenefitManagerController.java', [
  ['return ResultUtil.data(memberBenefitService.getBenefitPage(keyword, state, page));',
   'return ResultUtil.data(memberBenefitService\n                  .getBenefitPage(keyword, state, page)\n                  .convert(MemberConvertMapper.INSTANCE::toMemberBenefitVO));'],
  ['return ResultUtil.data(memberBenefitService.listBenefits(onlyOpen));', collect('memberBenefitService.listBenefits(onlyOpen)', 'toMemberBenefitVO')],
], [M])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberGradeManagerController.java', [
  ['return ResultUtil.data(memberGradeService.listForUpgrade());', collect('memberGradeService.listForUpgrade()', 'toMemberGradeDetailVO')],
  ['return ResultUtil.data(memberExperienceService.getExperiencePage(mobile, ruleKey, page));',
   'return ResultUtil.data(memberExperienceService\n                  .getExperiencePage(mobile, ruleKey, page)\n                  .convert(MemberConvertMapper.INSTANCE::toMemberExperienceLogVO));'],
  ['return ResultUtil.data(memberBenefitService.listByIdList(ids, false));', collect('memberBenefitService.listByIdList(ids, false)', 'toMemberBenefitVO')],
], [M])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/member/MemberGroupManagerController.java', [
  ['return ResultUtil.data(memberGroupService.getById(id));',
   'return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberGroupVO(memberGroupService.getById(id)));'],
  ['return ResultUtil.data(result);', 'return ResultUtil.data(result.convert(MemberConvertMapper.INSTANCE::toMemberGroupVO));'],
  ['return ResultUtil.data(memberGroupUserService.pageByGroupId(groupId, page));',
   'return ResultUtil.data(memberGroupUserService\n                  .pageByGroupId(groupId, page)\n                  .convert(MemberConvertMapper.INSTANCE::toMemberGroupUserVO));'],
], [M])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/message/MemberNoticeManagerController.java', [
  ['return ResultUtil.data(memberNotice);', 'return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberNoticeVO(memberNotice));'],
  ['return ResultUtil.data(data);', 'return ResultUtil.data(data.convert(MemberConvertMapper.INSTANCE::toMemberNoticeVO));'],
], [M])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/statistics/MemberStatisticsManagerController.java', [
  ['return ResultUtil.data(memberStatisticsService.statistics(statisticsQueryParam));',
   collect('memberStatisticsService.statistics(statisticsQueryParam)', 'toMemberStatisticsDataVO')],
], [M])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/wallet/MemberWithdrawApplyManagerController.java', [
  ['return ResultUtil.data(memberWithdrawApplyPage);',
   'return ResultUtil.data(memberWithdrawApplyPage.convert(MemberConvertMapper.INSTANCE::toMemberWithdrawApplyVO));'],
], [M])

patch('backend/buyer-api/src/main/java/cn/lili/controller/wallet/MemberWithdrawApplyBuyerController.java', [
  ['return ResultUtil.data(memberWithdrawApplyPage);',
   'return ResultUtil.data(memberWithdrawApplyPage.convert(MemberConvertMapper.INSTANCE::toMemberWithdrawApplyVO));'],
], [M])

patch('backend/buyer-api/src/main/java/cn/lili/controller/member/MemberSignBuyerController.java', [
  ['return ResultUtil.data(memberSignService.getMonthSignDay(time));', collect('memberSignService.getMonthSignDay(time)', 'toMemberSignVO')],
], [M])

patch('backend/buyer-api/src/main/java/cn/lili/controller/member/PointsHistoryBuyerController.java', [
  ['return ResultUtil.data(memberPointsHistoryService.pageByMemberId(\n          UserContext.getCurrentUser().getId(), page));',
   'return ResultUtil.data(memberPointsHistoryService\n                  .pageByMemberId(UserContext.getCurrentUser().getId(), page)\n                  .convert(MemberConvertMapper.INSTANCE::toMemberPointsHistoryVO));'],
], [M])
