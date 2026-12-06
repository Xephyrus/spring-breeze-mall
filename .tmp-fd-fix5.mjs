import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/FullDiscountServiceImpl.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`        if (CollUtils.isNotEmpty(promotions.getPromotionGoodsList())) {
            promotions.getPromotionGoodsList().stream()
                        .filter(Objects::nonNull)
                        .map(PromotionGoods::getSkuId)
                        .filter(Strings::isNotBlank)
                        .forEach(skuIds::add);
            }
        }`,
`        if (CollUtils.isNotEmpty(promotions.getPromotionGoodsList())) {
            promotions.getPromotionGoodsList().stream()
                    .filter(Objects::nonNull)
                    .map(PromotionGoods::getSkuId)
                    .filter(Strings::isNotBlank)
                    .forEach(skuIds::add);
        }`)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 修复缩进与多余大括号')
