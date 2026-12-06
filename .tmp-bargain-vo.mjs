import fs from 'node:fs'

// BargainActivityVO 扁平化（BargainActivity 字段 + help/launch/pass）
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/promotion/entity/vos/bargain/BargainActivityVO.java', `package cn.lili.modules.promotion.entity.vos.bargain;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 砍价活动视图。
 *
 * <p>不继承 {@code BargainActivity} 实体。
 *
 * @author qiuqiu
 * @date 2020-7-1
 */
@Data
@NoArgsConstructor
@Schema(description = "砍价活动VO")
public class BargainActivityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "砍价商品ID")
    private String bargainActivityGoodsId;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "剩余金额")
    private Double surplusPrice;

    @Schema(description = "购买价格")
    private Double purchasePrice;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "是否可以砍价")
    private Boolean help;

    @Schema(description = "是否已发起砍价")
    private Boolean launch;

    @Schema(description = "是否可购买")
    private Boolean pass;
}
`, 'utf8')
console.log('  ✓ BargainActivityVO 扁平化')

// BargainActivityDTO 扁平化（BargainActivityLog 字段 + bargainActivityGoodsId）
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/promotion/entity/dto/BargainActivityDTO.java', `package cn.lili.modules.promotion.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 砍价参与记录入参 DTO。
 *
 * <p>不继承 {@code BargainActivityLog} 实体：字段显式列出，额外携带砍价商品 ID。
 *
 * @author qiuqiu
 * @date 2020-7-1
 */
@Data
@NoArgsConstructor
@Schema(description = "砍价活动参与记录对象")
public class BargainActivityDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "砍价活动ID")
    private String bargainActivityId;

    @Schema(description = "砍价会员ID")
    private String bargainMemberId;

    @Schema(description = "砍价会员名称")
    private String bargainMemberName;

    @Schema(description = "砍价会员头像")
    private String bargainMemberFace;

    @Schema(description = "本次砍价金额")
    private Double bargainPrice;

    @Schema(description = "剩余金额")
    private Double surplusPrice;

    @Schema(description = "砍价商品Id")
    private String bargainActivityGoodsId;
}
`, 'utf8')
console.log('  ✓ BargainActivityDTO 扁平化')
