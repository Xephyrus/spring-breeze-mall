package cn.breeze.modules.order.order.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单发票展示对象（含订单状态快照）。
 *
 * <p>**不继承实体**：字段显式列出，实体新增字段不会自动进入接口响应。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class OrderReceiptDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "发票抬头")
    private String receiptTitle;

    @Schema(description = "个人姓名")
    private String personalName;

    @Schema(description = "公司名称")
    private String companyName;

    @Schema(description = "发票地址")
    private String invoiceAddress;

    @Schema(description = "发票类型")
    private String receiptType;

    @Schema(description = "纳税人识别号")
    private String taxpayerId;

    @Schema(description = "发票电话")
    private String receiptPhone;

    @Schema(description = "发票邮箱")
    private String receiptEmail;

    @Schema(description = "公司地址")
    private String companyAddress;

    @Schema(description = "公司电话")
    private String companyPhone;

    @Schema(description = "开户行")
    private String bankName;

    @Schema(description = "银行账号")
    private String bankAccount;

    @Schema(description = "发票内容")
    private String receiptContent;

    @Schema(description = "发票金额")
    private Double receiptPrice;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "发票状态")
    private Integer receiptStatus;

    @Schema(description = "发票明细")
    private String receiptDetail;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "订单状态")
    private String orderStatus;
}
