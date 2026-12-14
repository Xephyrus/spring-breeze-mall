package cn.breeze.modules.order.order.entity.vo;

import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.OrderComplaint;
import cn.breeze.modules.order.order.entity.dos.OrderComplaintCommunication;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 交易投诉视图（含沟通记录与图片数组）。
 *
 * <p>**不继承实体**：字段显式列出，实体新增字段不会自动进入接口响应。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class OrderComplaintVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "投诉主题")
    private String complainTopic;

    @Schema(description = "投诉内容")
    private String content;

    @Schema(description = "投诉图片")
    private String images;

    @Schema(description = "投诉状态")
    private String complainStatus;

    @Schema(description = "申诉内容")
    private String appealContent;

    @Schema(description = "申诉时间")
    private Date appealTime;

    @Schema(description = "申诉图片")
    private String appealImages;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "下单时间")
    private Date orderTime;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品价格")
    private Double goodsPrice;

    @Schema(description = "商品图片")
    private String goodsImage;

    @Schema(description = "数量")
    private Integer num;

    @Schema(description = "运费")
    private Double freightPrice;

    @Schema(description = "订单金额")
    private Double orderPrice;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "收件人姓名")
    private String consigneeName;

    @Schema(description = "收件地址")
    private String consigneeAddressPath;

    @Schema(description = "收件人手机")
    private String consigneeMobile;

    @Schema(description = "仲裁结果")
    private String arbitrationResult;

    @Schema(description = "投诉沟通记录")
    private List<OrderComplaintCommunication> orderComplaintCommunications;

    @Schema(description = "投诉图片数组")
    private String[] orderComplaintImages;

    @Schema(description = "申诉图片数组")
    private String[] appealImagesList;

    public OrderComplaintVO(OrderComplaint orderComplaint) {
        OrderConvertMapper.INSTANCE.copyComplaint(orderComplaint, this);
    }
}
