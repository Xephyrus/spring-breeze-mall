import fs from 'node:fs'

// 1) Coupon 实体加临时字段
const e = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/dos/Coupon.java'
let t = fs.readFileSync(e, 'utf8')
if (!t.includes('promotionGoodsList')) {
  const idx = t.lastIndexOf('}')
  t = t.slice(0, idx) + `
    /**
     * 请求携带的促销商品列表（不落库）。
     *
     * <p>替代原"传入 CouponVO 靠 instanceof 读取"的写法。
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<PromotionGoods> promotionGoodsList;
` + t.slice(idx)
  fs.writeFileSync(e, t, 'utf8')
  console.log('  ✓ Coupon 临时字段')
}

// 2) CouponVO 扁平化
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/promotion/entity/vos/CouponVO.java', `package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.promotion.convert.PromotionConvertMapper;
import cn.lili.modules.promotion.entity.dos.Coupon;
import cn.lili.modules.promotion.entity.dos.PromotionGoods;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 优惠券视图。
 *
 * <p>不继承 {@code Coupon} 实体：字段显式列出，避免实体字段变化自动外泄。
 *
 * @author Chopper
 * @since 2020/8/14
 */
@Data
@Schema(description = "优惠券")
@NoArgsConstructor
public class CouponVO implements Serializable {

    private static final long serialVersionUID = 8372420376262437018L;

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

    @Schema(description = "关联范围类型")
    private String scopeType;

    @Schema(description = "范围关联的id")
    private String scopeId;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "优惠券类型")
    private String couponType;

    @Schema(description = "面额")
    private Double price;

    @Schema(description = "折扣")
    private Double couponDiscount;

    @Schema(description = "获取方式")
    private String getType;

    @Schema(description = "店铺承担比例")
    private Double storeCommission;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "发行数量")
    private Integer publishNum;

    @Schema(description = "限领数量")
    private Integer couponLimitNum;

    @Schema(description = "已使用数量")
    private Integer usedNum;

    @Schema(description = "已领取数量")
    private Integer receivedNum;

    @Schema(description = "消费门槛")
    private Double consumeThreshold;

    @Schema(description = "范围日期类型")
    private String rangeDayType;

    @Schema(description = "有效天数")
    private Integer effectiveDays;

    @Schema(description = "优惠券关联商品集合")
    private List<PromotionGoods> promotionGoodsList;

    /**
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

    public CouponVO(Coupon coupon) {
        if (coupon == null) {
            return;
        }
        PromotionConvertMapper.INSTANCE.copyCoupon(coupon, this);
    }
}
`, 'utf8')
console.log('  ✓ CouponVO 扁平化')
