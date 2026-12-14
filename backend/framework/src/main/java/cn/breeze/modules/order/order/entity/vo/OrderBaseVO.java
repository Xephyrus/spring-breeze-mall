package cn.breeze.modules.order.order.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 订单基础视图字段（订单列表/详情共用）。
 *
 * <p>**不是实体**：`OrderVO`/`OrderInfoVO` 曾经 `extends Order`，把订单实体的所有字段
 * （含收件人姓名、手机、详细地址）无条件带进接口响应。这里显式列出允许对外的字段，
 * 实体新增字段不会自动出现在响应里。
 *
 * @author Bulishi
 */
@Data
public abstract class OrderBaseVO implements Serializable, cn.breeze.modules.order.order.entity.OrderSnapshot {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "订单编号")
    private String sn;

    @Schema(description = "交易编号")
    private String tradeSn;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "付款状态")
    private String payStatus;

    @Schema(description = "发货状态")
    private String deliverStatus;

    @Schema(description = "收款单号")
    private String receivableNo;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "支付时间")
    private Date paymentTime;

    @Schema(description = "收件人姓名")
    private String consigneeName;

    @Schema(description = "收件人手机")
    private String consigneeMobile;

    @Schema(description = "配送方式")
    private String deliveryMethod;

    @Schema(description = "收件地址")
    private String consigneeAddressPath;

    @Schema(description = "收件地址ID")
    private String consigneeAddressIdPath;

    @Schema(description = "详细地址")
    private String consigneeDetail;

    @Schema(description = "订单金额")
    private Double flowPrice;

    @Schema(description = "商品金额")
    private Double goodsPrice;

    @Schema(description = "运费")
    private Double freightPrice;

    @Schema(description = "优惠金额")
    private Double discountPrice;

    @Schema(description = "改价金额")
    private Double updatePrice;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "物流公司编码")
    private String logisticsCode;

    @Schema(description = "物流公司名称")
    private String logisticsName;

    @Schema(description = "重量")
    private Double weight;

    @Schema(description = "商品数量")
    private Integer goodsNum;

    @Schema(description = "订单备注")
    private String remark;

    @Schema(description = "商家备注")
    private String sellerRemark;

    @Schema(description = "取消原因")
    private String cancelReason;

    @Schema(description = "完成时间")
    private Date completeTime;

    @Schema(description = "物流发货时间")
    private Date logisticsTime;

    @Schema(description = "支付订单号")
    private String payOrderNo;

    @Schema(description = "客户端类型")
    private String clientType;

    @Schema(description = "是否需要发票")
    private Boolean needReceipt;

    @Schema(description = "父订单编号")
    private String parentOrderSn = "";

    @Schema(description = "促销活动ID")
    private String promotionId;

    @Schema(description = "订单类型")
    private String orderType;

    @Schema(description = "订单促销类型")
    private String orderPromotionType;

    @Schema(description = "价格详情")
    private String priceDetail;

    @Schema(description = "是否可退货")
    private Boolean canReturn;

    @Schema(description = "核销码")
    private String verificationCode;

    @Schema(description = "分销ID")
    private String distributionId;

    @Schema(description = "使用的店铺优惠券")
    private String useStoreMemberCouponIds;

    @Schema(description = "使用的平台优惠券")
    private String usePlatformMemberCouponId;

    @Schema(description = "二维码")
    private String qrCode;

    @Schema(description = "自提点地址")
    private String storeAddressPath;

    @Schema(description = "自提点电话")
    private String storeAddressMobile;

    @Schema(description = "自提点经纬度")
    private String storeAddressCenter;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    /**
     * 解析价格详情 JSON（与原 `Order.getPriceDetailDTO()` 行为一致，解析失败返回 null）。
     *
     * @return 价格详情
     */
    public cn.breeze.modules.order.order.entity.dto.PriceDetailDTO getPriceDetailDTO() {
        try {
            return cn.breeze.common.utils.JsonUtil.parseObject(
                    priceDetail, cn.breeze.modules.order.order.entity.dto.PriceDetailDTO.class);
        } catch (Exception e) {
            // 调用方需按 null 处理（历史数据缺字段），此处不改金额与状态
            return null;
        }
    }
}
