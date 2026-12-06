import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/other/VerificationSourceController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('return ResultUtil.data(verificationSource);', 'return ResultUtil.data(VerificationConvertMapper.INSTANCE.toVerificationSourceVO(verificationSource));')
t = t.replace('public ResultMessage<IPage<VerificationSource>> getByPage(\n              VerificationSource entity, SearchVO searchVo, PageVO page) {\n          IPage<VerificationSource> data = verificationSourceService.getByPage(entity, searchVo, page);\n          return ResultUtil.data(data);\n      }',
  'public ResultMessage<IPage<VerificationSourceVO>> getByPage(\n              VerificationSource entity, SearchVO searchVo, PageVO page) {\n          IPage<VerificationSource> data = verificationSourceService.getByPage(entity, searchVo, page);\n          return ResultUtil.data(data.convert(VerificationConvertMapper.INSTANCE::toVerificationSourceVO));\n      }')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ VerificationSourceController 修正')
