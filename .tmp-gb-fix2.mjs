import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/GroupBuyServiceImpl.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(/&& promotions instanceof GroupBuyVO\) \{\s*\n\s*GroupBuyVO groupBuyVO = \(GroupBuyVO\) promotions;\s*\n\s*this\.updateGroupBuyPromotionGoods\(groupBuyVO\);/,
  '&& promotions.getPromotionGoodsList() != null) {\n              this.updateGroupBuyPromotionGoods(promotions);')
if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 修正 instanceof 与 import')
