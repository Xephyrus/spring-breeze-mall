import fs from 'node:fs'

// 1) 各 mapper 补出参方法
const pm = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let pt = fs.readFileSync(pm, 'utf8')
if (!pt.includes('toPromotionGoodsDTO(')) {
  pt = pt.replace('    void applySkuToDto(GoodsSku sku, @MappingTarget cn.lili.modules.promotion.entity.dto.PromotionGoodsDTO target);',
`    void applySkuToDto(GoodsSku sku, @MappingTarget cn.lili.modules.promotion.entity.dto.PromotionGoodsDTO target);

    /**
     * 促销商品实体 → DTO。
     *
     * @param goods 促销商品
     * @return DTO
     */
    cn.lili.modules.promotion.entity.dto.PromotionGoodsDTO toPromotionGoodsDTO(PromotionGoods goods);`)
  fs.writeFileSync(pm, pt, 'utf8')
  console.log('  ✓ toPromotionGoodsDTO')
}

const mm = 'backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java'
let mt = fs.readFileSync(mm, 'utf8')
if (!mt.includes('toMemberEvaluationVO(')) {
  mt = mt.replace('    void copyEvaluation(MemberEvaluation evaluation, @MappingTarget MemberEvaluationVO target);',
`    void copyEvaluation(MemberEvaluation evaluation, @MappingTarget MemberEvaluationVO target);

    /**
     * 会员评价实体 → 视图。
     *
     * @param evaluation 评价实体
     * @return 评价视图
     */
    MemberEvaluationVO toMemberEvaluationVO(MemberEvaluation evaluation);`)
  fs.writeFileSync(mm, mt, 'utf8')
  console.log('  ✓ toMemberEvaluationVO')
}
