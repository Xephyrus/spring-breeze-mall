import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/setting/RegionSettingManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(/regionService\.updateById\(region\);\s*\n\s*return ResultUtil\.data\(region\);/, 'regionService.updateById(region);\n          return ResultUtil.data(SystemConvertMapper.INSTANCE.toRegionVO(region));')
t = t.replace(/regionService\.save\(region\);\s*\n\s*return ResultUtil\.data\(region\);/, 'regionService.save(region);\n          return ResultUtil.data(SystemConvertMapper.INSTANCE.toRegionVO(region));')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 两处 return 包装')
