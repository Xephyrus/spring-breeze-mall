import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/settings/PageDataStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(/return ResultUtil\.data\(pageData\);\r?\n/, 'return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageData));\n')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ getPageData 包装')
