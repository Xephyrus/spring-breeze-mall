import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/order/cart/entity/vo/FullDiscountVO.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('@EqualsAndHashCode(callSuper = true)', '@EqualsAndHashCode(callSuper = false)')
// 补 getPromotionStatus（notice() 与业务可能用）
if (!t.includes('getPromotionStatus')) {
  t = t.replace(`    public FullDiscountVO(FullDiscount fullDiscount) {`,
`    /**
     * 促销状态（由起止时间推导，与 BasePromotions 保持一致）。
     *
     * @return 状态名
     */
    public String getPromotionStatus() {
        if (endTime == null) {
            return startTime != null
                    ? cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.START.name()
                    : cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.CLOSE.name();
        }
        java.util.Date now = new java.util.Date();
        if (now.before(startTime)) {
            return cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.NEW.name();
        } else if (endTime.before(now)) {
            return cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.END.name();
        } else if (now.before(endTime)) {
            return cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.START.name();
        }
        return cn.lili.modules.promotion.entity.enums.PromotionsStatusEnum.CLOSE.name();
    }

    public FullDiscountVO(FullDiscount fullDiscount) {`)
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ VO getPromotionStatus + equals')

// mapper: VO → 实体
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toFullDiscount(')) {
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last),
    '    /**',
    '     * 满额活动视图 → 实体（入参场景，含促销商品与阶梯规则 payload）。',
    '     *',
    '     * @param vo 满额活动视图',
    '     * @return 实体',
    '     */',
    '    FullDiscount toFullDiscount(FullDiscountVO vo);',
    ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.promotion.entity.dos.FullDiscount', 'cn.lili.modules.order.cart.entity.vo.FullDiscountVO']) {
    if (!mt.includes('import ' + imp + ';')) mt = mt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper.toFullDiscount')
}
