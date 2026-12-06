import fs from 'node:fs'

// 1) CouponActivity 实体加两个临时字段
const e = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/dos/CouponActivity.java'
let t = fs.readFileSync(e, 'utf8')
if (!t.includes('memberDTOS')) {
  t = t.replace(`    private String activityScopeInfo;`,
`    private String activityScopeInfo;

    /**
     * 请求携带的指定会员（不落库）。
     *
     * <p>替代原"传入 CouponActivityDTO 靠 instanceof 读取"的写法。
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<cn.lili.modules.member.entity.dos.Member> memberDTOS;

    /**
     * 请求携带的优惠券活动项（不落库）。
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<CouponActivityItem> couponActivityItems;`)
  fs.writeFileSync(e, t, 'utf8')
  console.log('  ✓ CouponActivity 加临时字段')
}

// 2) 扁平化 CouponActivityDTO
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/promotion/entity/dto/CouponActivityDTO.java', `package cn.lili.modules.promotion.entity.dto;

import cn.lili.modules.member.entity.dos.Member;
import cn.lili.modules.promotion.entity.dos.CouponActivityItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 优惠券活动入参 DTO。
 *
 * <p>不继承 {@code CouponActivity}：字段显式列出，额外携带指定会员与活动项。
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class CouponActivityDTO implements Serializable {

    private static final long serialVersionUID = 1L;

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

    @Schema(description = "活动范围")
    private String scopeType;

    @Schema(description = "活动范围ID")
    private String scopeId;

    @Schema(description = "优惠券活动类型")
    private String couponActivityType;

    @Schema(description = "活动范围（会员范围）")
    private String activityScope;

    @Schema(description = "领取频率")
    private String couponFrequencyEnum;

    @Schema(description = "活动范围信息")
    private String activityScopeInfo;

    @Schema(description = "指定会员")
    private List<Member> memberDTOS;

    @Schema(description = "优惠券活动项")
    private List<CouponActivityItem> couponActivityItems;
}
`, 'utf8')
console.log('  ✓ CouponActivityDTO 扁平化')

// 3) 扁平化 CouponActivityVO（复用 DTO 字段 + 活动项视图）
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/promotion/entity/vos/CouponActivityVO.java', `package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.promotion.convert.PromotionConvertMapper;
import cn.lili.modules.promotion.entity.dos.CouponActivity;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 优惠券活动视图。
 *
 * <p>不继承 {@code CouponActivity} 实体。
 *
 * @author Bulbasaur
 * @since 2021/5/21
 */
@Data
@NoArgsConstructor
public class CouponActivityVO implements Serializable {

    private static final long serialVersionUID = 1L;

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

    @Schema(description = "活动范围")
    private String scopeType;

    @Schema(description = "活动范围ID")
    private String scopeId;

    @Schema(description = "优惠券活动类型")
    private String couponActivityType;

    @Schema(description = "会员范围")
    private String activityScope;

    @Schema(description = "领取频率")
    private String couponFrequencyEnum;

    @Schema(description = "活动范围信息")
    private String activityScopeInfo;

    @Schema(description = "优惠券活动下的优惠券列表")
    private List<CouponActivityItemVO> couponActivityItems;

    public CouponActivityVO(CouponActivity couponActivity, List<CouponActivityItemVO> couponActivityItemVOS) {
        PromotionConvertMapper.INSTANCE.copyCouponActivity(couponActivity, this);
        this.couponActivityItems = couponActivityItemVOS;
    }
}
`, 'utf8')
console.log('  ✓ CouponActivityVO 扁平化')
