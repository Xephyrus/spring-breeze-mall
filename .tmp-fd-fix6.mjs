import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/FullDiscountStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('public ResultMessage<FullDiscount> addFullDiscount(@RequestBody FullDiscountVO fullDiscountVO) {',
  'public ResultMessage<FullDiscountVO> addFullDiscount(@RequestBody FullDiscountVO fullDiscountVO) {')
t = t.replace('if (!fullDiscountService.savePromotions(fullDiscountVO)) {',
  'if (!fullDiscountService.savePromotions(PromotionConvertMapper.INSTANCE.toFullDiscount(fullDiscountVO))) {')
t = t.replace('if (!fullDiscountService.updatePromotions(fullDiscountVO)) {',
  'if (!fullDiscountService.updatePromotions(PromotionConvertMapper.INSTANCE.toFullDiscount(fullDiscountVO))) {')
t = t.replace('public ResultMessage<IPage<FullDiscount>> getFullDiscountByPage(', 'public ResultMessage<IPage<FullDiscountVO>> getFullDiscountByPage(')
t = t.replace('IPage<FullDiscount> fullDiscountByPage = fullDiscountService.pageFindAll(searchParams, page);\n          return ResultUtil.data(fullDiscountByPage);',
  'IPage<FullDiscount> fullDiscountByPage = fullDiscountService.pageFindAll(searchParams, page);\n          return ResultUtil.data(fullDiscountByPage.convert(this::toVO));')
if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 控制器改造')
