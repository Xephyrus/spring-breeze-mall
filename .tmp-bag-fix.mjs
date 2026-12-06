import fs from 'node:fs'
// 1) DTO 补 BasePromotions 字段
const d = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/dto/BargainActivityGoodsDTO.java'
let t = fs.readFileSync(d, 'utf8')
if (!t.includes('startTime')) {
  t = t.replace(`    @Schema(description = "商品ID")`,
`    @Schema(description = "活动名称")
    private String promotionName;

    @Schema(description = "活动开始时间")
    private Date startTime;

    @Schema(description = "活动结束时间")
    private Date endTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "范围类型")
    private String scopeType;

    @Schema(description = "范围ID")
    private String scopeId;

    @Schema(description = "商品ID")`)
  fs.writeFileSync(d, t, 'utf8')
  console.log('  ✓ DTO 补字段')
}

// 2) service: updateGoodsIndex 传实体
const s = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/BargainActivityGoodsServiceImpl.java'
let st = fs.readFileSync(s, 'utf8')
st = st.replace('        this.updateGoodsIndex(bargainActivityGoodsDTO);',
  '        this.updateGoodsIndex(PromotionConvertMapper.INSTANCE.toBargainActivityGoods(bargainActivityGoodsDTO));')
fs.writeFileSync(s, st, 'utf8')
console.log('  ✓ updateGoodsIndex 传实体')
