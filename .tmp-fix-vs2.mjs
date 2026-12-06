import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/other/VerificationSourceController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.split('return ResultUtil.data(verificationSource);').join('return ResultUtil.data(VerificationConvertMapper.INSTANCE.toVerificationSourceVO(verificationSource));')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 全部替换')
