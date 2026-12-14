package cn.breeze.modules.order.order.entity.dos;

import cn.breeze.modules.order.order.entity.enums.FlowTypeEnum;
import cn.breeze.modules.order.order.entity.enums.ProfitSharingStatusEnum;
import cn.breeze.modules.payment.entity.enums.PaymentMethodEnum;
import cn.breeze.mybatis.BaseIdEntity;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 商家订单流水
 *
 * @author Chopper
 * @since 2020/11/17 7:31 下午
 */
@Data
@TableName("breeze_store_flow")
@Schema(description = "商家订单流水")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class StoreFlow extends BaseIdEntity {

    private static final long serialVersionUID = -5998757398902747939L;

    @Schema(description = "流水编号")
    private String sn;

    @Schema(description = "订单sn")
    private String orderSn;

    @Schema(description = "子订单sn")
    private String orderItemSn;

    @Schema(description = "售后SN")
    private String refundSn;

    @Schema(description = "店铺id")
    private String storeId;

    @Schema(description = "店铺名称 ")
    private String storeName;

    @Schema(description = "客户id")
    private String memberId;

    @Schema(description = "客户名称")
    private String memberName;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "货品ID")
    private String skuId;

    @Schema(description = "图片")
    private String image;

    @Schema(description = "分类ID")
    private String categoryId;

    @Schema(description = "规格json")
    private String specs;

    /**
     * @see FlowTypeEnum
     */
    @Schema(description = "流水类型：PAY/REFUND 支付/退款", allowableValues = "PAY,REFUND")
    private String flowType;

    /**
     * @see cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum
     */
    @Schema(description = "订单促销类型")
    private String orderPromotionType;

    @Schema(description = "积分活动商品结算价格")
    private Double pointSettlementPrice;

    @Schema(description = "砍价活动商品结算价格")
    private Double bargainSettlementPrice;

    @Schema(description = "平台优惠券 使用金额")
    private Double siteCouponPrice;

    @Schema(description = "站点优惠券补贴比例")
    private Double siteCouponPoint;

    @Schema(description = "站点优惠券补贴金额")
    private Double siteCouponCommission;

    @Schema(description = "礼品卡平台补贴金额（抵扣金额，由平台承担）")
    private Double giftCardSubsidyPrice;

    @Schema(description = "平台承担的付费会员优惠金额，退款流水记录冲回金额")
    private Double paidMemberSubsidyPrice;

    public Double getPaidMemberSubsidyPrice() {
        return paidMemberSubsidyPrice == null ? 0D : paidMemberSubsidyPrice;
    }

    @Schema(description = "单品分销返现支出")
    private Double distributionRebate;

    @Schema(description = "平台收取交易佣金")
    private Double commissionPrice;

    @Schema(description = "流水金额（用户实际支付现金，已扣礼品卡）")
    private Double finalPrice;

    @Schema(description = "商家结算计费基数（有礼品卡时=finalPrice+giftCardSubsidyPrice）")
    private Double settlementBasePrice;

    @Schema(description = "最终结算金额（商家入账）")
    private Double billPrice;

    @Schema(description = "第三方交易流水号")
    private String transactionId;

    /**
     * @see PaymentMethodEnum
     */
    @Schema(description = "支付方式名称")
    private String paymentName;

    @Schema(description = "销售量")
    private Integer num;

    @CreatedDate
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间", hidden = true)
    private Date createTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "结算时间", hidden = true)
    private Date billTime;

    @Schema(description = "是否全部退款，true为全部退款")
    private Boolean fullRefund;

    /**
     * @see ProfitSharingStatusEnum
     */
    @Schema(description = "分账状态")
    private String profitSharingStatus;

    @Schema(description = "实际分账金额DTO", hidden = true)
    private String profitSharing;
}
