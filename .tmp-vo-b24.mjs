import fs from 'node:fs'

function writeVo(name, doc, fields) {
  const dir = 'backend/framework/src/main/java/cn/lili/modules/distribution/entity/vos'
  fs.writeFileSync(`${dir}/${name}.java`, `package cn.lili.modules.distribution.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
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

writeVo('DistributionVO', '分销员', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "返利总额")
    private Double rebateTotal;

    @Schema(description = "可提现金额")
    private Double canRebate;

    @Schema(description = "冻结佣金")
    private Double commissionFrozen;

    @Schema(description = "分销订单数")
    private Integer distributionOrderCount;

    @Schema(description = "分销状态")
    private String distributionStatus;

    @Schema(description = "分销订单金额")
    private Double distributionOrderPrice;

    @Schema(description = "等级ID")
    private String gradeId;

    @Schema(description = "上级分销员ID")
    private String parentDistributionId;

    @Schema(description = "邀请码")
    private String inviteCode;

    @Schema(description = "加入时间")
    private Date joinTime;

    @Schema(description = "有效销售额")
    private BigDecimal validSalesAmount;

    @Schema(description = "有效佣金")
    private BigDecimal validCommissionAmount;

    @Schema(description = "有效客户数")
    private Integer validCustomerCount;

    @Schema(description = "邀请人数")
    private Integer inviteCount;

    @Schema(description = "提现冻结")
    private BigDecimal withdrawalFrozen;

    @Schema(description = "已提现总额")
    private BigDecimal withdrawnTotal;`)

writeVo('DistributionOrderVO', '分销订单', `    @Schema(description = "ID")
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
    private Integer refundNum;`)

writeVo('DistributionGoodsVO', '分销商品', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "规格")
    private String specs;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "佣金比例")
    private Double commission;

    @Schema(description = "价格")
    private Double price;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "审核状态")
    private String authStatus;

    @Schema(description = "审核备注")
    private String authRemark;`)
