import fs from 'node:fs'
const p = 'backend/buyer-api/src/main/java/cn/lili/controller/member/PointsHistoryBuyerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`        return ResultUtil.data(memberPointsHistoryService.pageByMemberId(
                UserContext.getCurrentUser().getId(), page));`,
`        return ResultUtil.data(memberPointsHistoryService
                .pageByMemberId(UserContext.getCurrentUser().getId(), page)
                .convert(MemberConvertMapper.INSTANCE::toMemberPointsHistoryVO));`)
if (!t.includes('import cn.lili.modules.member.convert.MemberConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.member.convert.MemberConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 积分历史分页转换')
