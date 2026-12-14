package cn.breeze.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销订单
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class DistributionOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "分销订单状态")
    private String distributionOrderStatus;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "分销员ID")
    private String distributionId;

    @Schema(description = "分销员名称")
    private String distributionName;

    @Schema(description = "邀请人ID")
    private String inviteDistributionId;

    @Schema(description = "邀请人名称")
    private String inviteDistributionName;

    @Schema(description = "业绩归属分销员ID")
    private String performanceDistributorId;

    @Schema(description = "是否自购")
    private Boolean selfPurchase;

    @Schema(description = "支付时间")
    private Date paymentTime;

    @Schema(description = "佣金池")
    private BigDecimal commissionPool;

    @Schema(description = "结算周期")
    private Date settleCycle;

    @Schema(description = "结算时间")
    private Date settleTime;

    @Schema(description = "直推佣金")
    private Double directCommission;

    @Schema(description = "邀请佣金")
    private Double inviteCommission;

    @Schema(description = "销售返利")
    private Double sellBackRebate;

    @Schema(description = "邀请销售返利")
    private Double inviteSellBackRebate;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "订单子项编号")
    private String orderItemSn;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "规格")
    private String specs;

    @Schema(description = "图片")
    private String image;

    @Schema(description = "数量")
    private Integer num;

    @Schema(description = "退款数量")
    private Integer refundNum;
}
