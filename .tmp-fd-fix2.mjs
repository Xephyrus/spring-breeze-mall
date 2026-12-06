import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/FullDiscountServiceImpl.java'
let t = fs.readFileSync(p, 'utf8')

// L150-153：只做时间校验（实体也有 getStartTime/getEndTime）
t = t.replace(`            if (promotions instanceof FullDiscountVO) {
                FullDiscountVO fullDiscountVO = (FullDiscountVO) promotions;
                PromotionTools.checkPromotionTime(fullDiscountVO.getStartTime(), fullDiscountVO.getEndTime());
            }`,
`            PromotionTools.checkPromotionTime(promotions.getStartTime(), promotions.getEndTime());`)

// L172-179：看临时字段
t = t.replace(`                  && promotions instanceof FullDiscountVO) {
                FullDiscountVO fullDiscountVO = (FullDiscountVO) promotions;
                List<PromotionGoods> promotionGoodsList = PromotionTools.promotionGoodsInit(
                        fullDiscountVO.getPromotionGoodsList(), fullDiscountVO, PromotionTypeEnum.FULL_DISCOUNT);`,
`                  && promotions.getPromotionGoodsList() != null) {
                List<PromotionGoods> promotionGoodsList = PromotionTools.promotionGoodsInit(
                        promotions.getPromotionGoodsList(), promotions, PromotionTypeEnum.FULL_DISCOUNT);`)

// L283-291
t = t.replace(`            if (promotions instanceof FullDiscountVO) {
                FullDiscountVO vo = (FullDiscountVO) promotions;
                if (CollUtils.isNotEmpty(vo.getPromotionGoodsList())) {
                    vo.getPromotionGoodsList().stream()`,
`            if (CollUtils.isNotEmpty(promotions.getPromotionGoodsList())) {
                {
                    promotions.getPromotionGoodsList().stream()`)

// L406-408：写回规则列表到实体临时字段
t = t.replace(`            if (fullDiscount instanceof FullDiscountVO) {
                ((FullDiscountVO) fullDiscount).setRuleList(ruleList);
            }`,
`            fullDiscount.setRuleList(ruleList);`)

// L419-424
t = t.replace(`            if (fullDiscount instanceof FullDiscountVO) {
                FullDiscountVO vo = (FullDiscountVO) fullDiscount;
                if (CollUtils.isNotEmpty(vo.getRuleList())) {
                    return vo.getRuleList();
                }
            }`,
`            if (CollUtils.isNotEmpty(fullDiscount.getRuleList())) {
                return fullDiscount.getRuleList();
            }`)

fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 5 处 instanceof 处理')
