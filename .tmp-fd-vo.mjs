import fs from 'node:fs'

// 1) 实体加临时字段
const e = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/dos/FullDiscount.java'
let t = fs.readFileSync(e, 'utf8')
if (!t.includes('promotionGoodsList')) {
  const idx = t.lastIndexOf('}')
  t = t.slice(0, idx) + `
    /**
     * 请求携带的促销商品列表（不落库）。
     *
     * <p>替代原"传入 FullDiscountVO 靠 instanceof 读取"的写法。
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<PromotionGoods> promotionGoodsList;

    /**
     * 请求携带的阶梯规则列表（不落库，落库形式是 rulesJson）。
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<cn.lili.modules.promotion.entity.dto.FullDiscountRuleDTO> ruleList;
` + t.slice(idx)
  fs.writeFileSync(e, t, 'utf8')
  console.log('  ✓ FullDiscount 临时字段')
}

// 2) VO 扁平化：替换 extends 并插入字段
const v = 'backend/framework/src/main/java/cn/lili/modules/order/cart/entity/vo/FullDiscountVO.java'
let vt = fs.readFileSync(v, 'utf8')
vt = vt.replace('public class FullDiscountVO extends FullDiscount {', 'public class FullDiscountVO implements java.io.Serializable {')
const braceIdx = vt.indexOf('{', vt.indexOf('public class FullDiscountVO'))
const fields = `
    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "活动名称")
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

    @Schema(description = "活动子类型")
    private String activityType;

    @Schema(description = "阶梯规则JSON")
    private String rulesJson;

    @Schema(description = "满减门槛")
    private Double fullMoney;

    @Schema(description = "满减标志")
    private Boolean fullMinusFlag;

    @Schema(description = "满减金额")
    private Double fullMinus;

    @Schema(description = "满折标志")
    private Boolean fullRateFlag;

    @Schema(description = "折扣")
    private Double fullRate;

    @Schema(description = "赠积分标志")
    private Boolean pointFlag;

    @Schema(description = "赠送积分")
    private Integer point;

    @Schema(description = "免运费标志")
    private Boolean freeFreightFlag;

    @Schema(description = "赠品标志")
    private Boolean giftFlag;

    @Schema(description = "赠品ID")
    private String giftId;

    @Schema(description = "赠券标志")
    private Boolean couponFlag;

    @Schema(description = "赠券ID")
    private String couponId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "描述")
    private String description;
`
vt = vt.slice(0, braceIdx + 1) + fields + vt.slice(braceIdx + 1)
if (!vt.includes('import java.util.Date;')) vt = vt.replace('import java.util.List;', 'import java.util.Date;\nimport java.util.List;')
fs.writeFileSync(v, vt, 'utf8')
console.log('  ✓ FullDiscountVO 扁平化')
