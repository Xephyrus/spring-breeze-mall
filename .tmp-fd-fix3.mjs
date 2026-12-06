import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/FullDiscountServiceImpl.java'
const lines = fs.readFileSync(p, 'utf8').split(/\r?\n/)

// 按行号（1-based）块替换，从下往上避免行号漂移
function replaceBlock(startLine, endLine, replacement) {
  lines.splice(startLine - 1, endLine - startLine + 1, ...replacement)
}

// L419-425: extractRuleList
replaceBlock(419, 425, [
  '        if (CollUtils.isNotEmpty(fullDiscount.getRuleList())) {',
  '            return fullDiscount.getRuleList();',
  '        }',
])
// L406-408
replaceBlock(406, 408, ['        fullDiscount.setRuleList(ruleList);'])
// L283-292
replaceBlock(283, 292, [
  '        if (CollUtils.isNotEmpty(promotions.getPromotionGoodsList())) {',
  '            promotions.getPromotionGoodsList().stream()',
  '                    .filter(Objects::nonNull)',
  '                    .map(PromotionGoods::getSkuId)',
  '                    .filter(Strings::isNotBlank)',
  '                    .forEach(skuIds::add);',
  '        }',
])
// L172-179: 只改条件与取列表的两行
lines[171] = '                && promotions.getPromotionGoodsList() != null) {'
lines.splice(172, 2, '            List<PromotionGoods> promotionGoodsList = PromotionTools.promotionGoodsInit(',
  '                    promotions.getPromotionGoodsList(), promotions, PromotionTypeEnum.FULL_DISCOUNT);')
// L150-153
replaceBlock(150, 153, [
  '        PromotionTools.checkPromotionTime(promotions.getStartTime(), promotions.getEndTime());',
])

fs.writeFileSync(p, lines.join('\n'), 'utf8')
console.log('  ✓ 5 处块替换完成')
