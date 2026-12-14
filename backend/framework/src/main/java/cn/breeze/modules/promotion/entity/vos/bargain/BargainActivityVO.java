package cn.breeze.modules.promotion.entity.vos.bargain;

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
