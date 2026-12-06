import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
t = t.replace('import cn.lili.modules.member.entity.dos.MemberWithdrawApply;', 'import cn.lili.modules.wallet.entity.dos.MemberWithdrawApply;')
t = t.replace('import cn.lili.modules.member.entity.dos.MemberStatisticsData;', 'import cn.lili.modules.statistics.entity.dos.MemberStatisticsData;')
fs.writeFileSync(m, t, 'utf8')
console.log('  ✓ import 包名修正')
