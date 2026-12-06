import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/FullDiscountServiceImpl.java'
let t = fs.readFileSync(p, 'utf8')
const origin = t

const rules = [
  // 1) checkPromotions：直接做时间校验
  [/ {8}if \(promotions instanceof FullDiscountVO\) \{\r?\n {12}FullDiscountVO fullDiscountVO = \(FullDiscountVO\) promotions;\r?\n {12}PromotionTools\.checkPromotionTime\(fullDiscountVO\.getStartTime\(\), fullDiscountVO\.getEndTime\(\)\);\r?\n {8}\}/,
   '        PromotionTools.checkPromotionTime(promotions.getStartTime(), promotions.getEndTime());'],
  // 2) updatePromotionsGoods
  [/ {16}&& promotions instanceof FullDiscountVO\) \{\r?\n {12}FullDiscountVO fullDiscountVO = \(FullDiscountVO\) promotions;\r?\n {12}List<PromotionGoods> promotionGoodsList = PromotionTools\.promotionGoodsInit\(\r?\n {20}fullDiscountVO\.getPromotionGoodsList\(\), fullDiscountVO, PromotionTypeEnum\.FULL_DISCOUNT\);/,
   '                && promotions.getPromotionGoodsList() != null) {\n            List<PromotionGoods> promotionGoodsList = PromotionTools.promotionGoodsInit(\n                    promotions.getPromotionGoodsList(), promotions, PromotionTypeEnum.FULL_DISCOUNT);'],
  // 3) collectSkuIds
  [/ {8}if \(promotions instanceof FullDiscountVO\) \{\r?\n {12}FullDiscountVO vo = \(FullDiscountVO\) promotions;\r?\n {12}if \(CollUtils\.isNotEmpty\(vo\.getPromotionGoodsList\(\)\)\) \{\r?\n {16}vo\.getPromotionGoodsList\(\)\.stream\(\)/,
   '        if (CollUtils.isNotEmpty(promotions.getPromotionGoodsList())) {\n            promotions.getPromotionGoodsList().stream()'],
  // 4) 写回规则列表
  [/ {8}if \(fullDiscount instanceof FullDiscountVO\) \{\r?\n {12}\(\(FullDiscountVO\) fullDiscount\)\.setRuleList\(ruleList\);\r?\n {8}\}/,
   '        fullDiscount.setRuleList(ruleList);'],
  // 5) extractRuleList
  [/ {8}if \(fullDiscount instanceof FullDiscountVO\) \{\r?\n {12}FullDiscountVO vo = \(FullDiscountVO\) fullDiscount;\r?\n {12}if \(CollUtils\.isNotEmpty\(vo\.getRuleList\(\)\)\) \{\r?\n {16}return vo\.getRuleList\(\);\r?\n {12}\}\r?\n {8}\}/,
   '        if (CollUtils.isNotEmpty(fullDiscount.getRuleList())) {\n            return fullDiscount.getRuleList();\n        }'],
]
let applied = 0
for (const [re, to] of rules) {
  if (re.test(t)) { t = t.replace(re, to); applied++ } else { console.log('  ! 未匹配规则 ' + applied) }
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 应用 ' + applied + '/5，变化=' + (origin !== t))
