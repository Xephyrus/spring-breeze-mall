import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/goods/CategoryManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(
  /categoryService\.updateCategory\(category\);\s*\n\s*return ResultUtil\.data\(GoodsConvertMapper\.INSTANCE\.toCategoryVO\(category\)\);/,
  'categoryService.updateCategory(category);\n          return ResultUtil.data(category);',
)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ updateCategory 直接返回 VO')
