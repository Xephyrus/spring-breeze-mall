package cn.breeze.modules.order.aftersale.entity.vo;

import cn.breeze.common.security.sensitive.Sensitive;
import cn.breeze.common.security.sensitive.enums.SensitiveStrategy;
import cn.breeze.mybatis.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 售后单视图。
 *
 * <p>**不再继承 {@code AfterSale} 实体**：实体里的 `bankAccountNumber`/`bankAccountName`/`bankDepositName`
 * 是买家退款账户，继承会让每个返回售后的接口（买/卖/管理端、统计列表）都把它序列化出去。
 * 现在字段显式列出，退款账户只保留脱敏后的卡号，其余账户信息不出接口。
 *
 * @author Chopper
 * @since 2021/3/12 10:32 上午
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AfterSaleVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "售后服务单号")
    private String sn;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "订单子项编号")
    private String orderItemSn;

    @Schema(description = "交易编号")
    private String tradeSn;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "货品ID")
    private String skuId;

    @Schema(description = "申请数量")
    private Integer num;

    @Schema(description = "商品图片")
    private String goodsImage;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "规格json")
    private String specs;

    @Schema(description = "实际金额")
    private Double flowPrice;

    @Schema(description = "售后原因")
    private String reason;

    @Schema(description = "问题描述")
    private String problemDesc;

    @Schema(description = "售后图片")
    private String afterSaleImage;

    @Schema(description = "售后类型")
    private String serviceType;

    @Schema(description = "售后单状态")
    private String serviceStatus;

    @Schema(description = "退款方式")
    private String refundWay;

    @Schema(description = "账号类型")
    private String accountType;

    @Schema(description = "退款账户（脱敏）")
    @Sensitive(strategy = SensitiveStrategy.BANK_CARD)
    private String bankAccountNumber;

    @Schema(description = "退款账户名（脱敏）")
    @Sensitive(strategy = SensitiveStrategy.USERNAME)
    private String bankAccountName;

    @Schema(description = "开户行（脱敏）")
    @Sensitive(strategy = SensitiveStrategy.USERNAME)
    private String bankDepositName;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "支付订单号")
    private String payOrderNo;

    @Schema(description = "申请退款金额")
    private Double applyRefundPrice;

    @Schema(description = "实际退款金额")
    private Double actualRefundPrice;

    @Schema(description = "退还积分")
    private Integer refundPoint;

    @Schema(description = "退款时间")
    private Date refundTime;

    @Schema(description = "买家物流单号")
    private String mLogisticsNo;

    @Schema(description = "买家物流公司编码")
    private String mLogisticsCode;

    @Schema(description = "买家物流公司名称")
    private String mLogisticsName;

    @Schema(description = "买家发货时间")
    private Date mDeliverTime;

    /**
     * 可执行操作（前端按此渲染按钮）。
     *
     * @return 可操作类型
     */
    public AfterSaleAllowOperation getAfterSaleAllowOperationVO() {
        return new AfterSaleAllowOperation(serviceStatus);
    }
}
