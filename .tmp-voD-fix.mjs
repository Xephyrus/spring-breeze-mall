import fs from 'node:fs'
// 1) PromotionGoodsDTO 构造器改用 DTO 目标的映射
const d = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/dto/PromotionGoodsDTO.java'
let dt = fs.readFileSync(d, 'utf8')
dt = dt.replace('PromotionConvertMapper.INSTANCE.applySku(sku, this);', 'PromotionConvertMapper.INSTANCE.applySkuToDto(sku, this);')
fs.writeFileSync(d, dt, 'utf8')
console.log('  ✓ PromotionGoodsDTO')

// 2) mapper 增加 applySkuToDto
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('applySkuToDto')) {
  mt = mt.replace('    void applySku(GoodsSku sku, @MappingTarget PromotionGoods target);',
`    void applySku(GoodsSku sku, @MappingTarget PromotionGoods target);

    /**
     * 商品 SKU → 促销商品 DTO。
     *
     * @param sku    SKU
     * @param target 目标 DTO
     */
    void applySkuToDto(GoodsSku sku, @MappingTarget cn.lili.modules.promotion.entity.dto.PromotionGoodsDTO target);`)
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ PromotionConvertMapper.applySkuToDto')
}

// 3) CouponActivityServiceImpl 列表类型改实体
const s = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/CouponActivityServiceImpl.java'
let st = fs.readFileSync(s, 'utf8')
st = st.replace('List<CouponActivityItemVO> couponActivityItemVOS = new ArrayList<>();', 'List<CouponActivityItem> couponActivityItemVOS = new ArrayList<>();')
if (!st.includes('import cn.lili.modules.promotion.entity.dos.CouponActivityItem;')) {
  st = st.replace(/^import /m, 'import cn.lili.modules.promotion.entity.dos.CouponActivityItem;\nimport ')
}
fs.writeFileSync(s, st, 'utf8')
console.log('  ✓ CouponActivityServiceImpl')
