import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/GroupBuyStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('if (groupBuyService.savePromotions(groupBuy)) {', 'if (groupBuyService.savePromotions(PromotionConvertMapper.INSTANCE.toGroupBuy(groupBuy))) {')
t = t.replace('if (groupBuyService.updatePromotions(groupBuy)) {', 'if (groupBuyService.updatePromotions(PromotionConvertMapper.INSTANCE.toGroupBuy(groupBuy))) {')
if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ controller 转换')
