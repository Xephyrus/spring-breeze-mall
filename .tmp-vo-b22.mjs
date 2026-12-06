import fs from 'node:fs'

function writeVo(dir, pkg, name, doc, fields) {
  fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(`${dir}/${name}.java`, `package ${pkg};

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ${doc}
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class ${name} implements Serializable {

    private static final long serialVersionUID = 1L;

${fields}
}
`, 'utf8')
  console.log('  ✓ ' + name)
}

writeVo('backend/framework/src/main/java/cn/lili/modules/procurement/entity/vos', 'cn.lili.modules.procurement.entity.vos', 'StockReasonVO', '库存原因', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "分类")
    private String category;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/store/entity/vos', 'cn.lili.modules.store.entity.vos', 'StoreFlowVO', '商家流水', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "流水编号")
    private String sn;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "订单子项编号")
    private String orderItemSn;

    @Schema(description = "退款编号")
    private String refundSn;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品图片")
    private String image;

    @Schema(description = "分类ID")
    private String categoryId;

    @Schema(description = "规格")
    private String specs;

    @Schema(description = "流水类型")
    private String flowType;

    @Schema(description = "订单促销类型")
    private String orderPromotionType;

    @Schema(description = "积分结算价")
    private Double pointSettlementPrice;

    @Schema(description = "砍价结算价")
    private Double bargainSettlementPrice;

    @Schema(description = "平台优惠券金额")
    private Double siteCouponPrice;

    @Schema(description = "平台优惠券积分")
    private Double siteCouponPoint;

    @Schema(description = "平台优惠券佣金")
    private Double siteCouponCommission;

    @Schema(description = "礼品卡补贴")
    private Double giftCardSubsidyPrice;

    @Schema(description = "付费会员补贴")
    private Double paidMemberSubsidyPrice;

    @Schema(description = "分销返利")
    private Double distributionRebate;

    @Schema(description = "佣金")
    private Double commissionPrice;

    @Schema(description = "最终金额")
    private Double finalPrice;

    @Schema(description = "结算基数")
    private Double settlementBasePrice;

    @Schema(description = "账单金额")
    private Double billPrice;

    @Schema(description = "交易单号")
    private String transactionId;

    @Schema(description = "支付方式")
    private String paymentName;

    @Schema(description = "数量")
    private Integer num;

    @Schema(description = "账单时间")
    private Date billTime;

    @Schema(description = "是否全额退款")
    private Boolean fullRefund;

    @Schema(description = "分账状态")
    private String profitSharingStatus;

    @Schema(description = "分账信息")
    private String profitSharing;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/system/entity/vo', 'cn.lili.modules.system.entity.vo', 'StoreLogisticsDetailVO', '店铺物流公司设置（不含密码）', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "物流公司ID")
    private String logisticsId;

    @Schema(description = "电子面单客户名称")
    private String customerName;

    @Schema(description = "月结编码")
    private String monthCode;

    @Schema(description = "发货站点")
    private String sendSite;

    @Schema(description = "发货人")
    private String sendStaff;

    @Schema(description = "是否使用电子面单")
    private boolean faceSheetFlag;

    @Schema(description = "支付方式")
    private String payType;

    @Schema(description = "快递类型")
    private String expType;

    @Schema(description = "合作方名称")
    private String partnerName;`)
