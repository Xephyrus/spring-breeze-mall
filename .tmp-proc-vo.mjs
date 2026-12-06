import fs from 'node:fs'
const base = 'backend/framework/src/main/java/cn/lili/modules/procurement/entity/vos'

function write(name, doc, fields) {
  const body = `package cn.lili.modules.procurement.entity.vos;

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
@Schema(description = "${doc}")
public class ${name} implements Serializable {

    private static final long serialVersionUID = 1L;

${fields}
}
`
  fs.writeFileSync(`${base}/${name}.java`, body, 'utf8')
  console.log('  ✓ ' + name)
}

write('ProcurementInboundVO', '采购入库单', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "入库单号")
    private String inboundSn;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "采购单ID")
    private String procurementOrderId;

    @Schema(description = "预计数量")
    private Integer expectedQuantity;

    @Schema(description = "确认数量")
    private Integer confirmedQuantity;

    @Schema(description = "待入库数量")
    private Integer pendingQuantity;

    @Schema(description = "总成本")
    private Double totalCost;

    @Schema(description = "零售总额")
    private Double totalRetailAmount;

    @Schema(description = "入库时间")
    private Date inboundTime;

    @Schema(description = "凭证图片")
    private String certificateImages;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人")
    private String operatorName;`)

write('ProcurementInboundItemVO', '采购入库单明细', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "入库单ID")
    private String inboundId;

    @Schema(description = "采购单明细ID")
    private String procurementOrderItemId;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "预计数量")
    private Integer expectedQuantity;

    @Schema(description = "入库数量")
    private Integer inboundQuantity;`)

write('InventoryCountVO', '盘点单', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "盘点单号")
    private String sn;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "制单人ID")
    private String makerId;

    @Schema(description = "制单人")
    private String makerName;

    @Schema(description = "明细总数")
    private Integer itemTotal;

    @Schema(description = "盘点时间")
    private Date countTime;`)

write('InventoryCountItemVO', '盘点单明细', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "盘点单ID")
    private String countId;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "SKU名称")
    private String skuName;

    @Schema(description = "上架状态")
    private String marketEnable;

    @Schema(description = "数量")
    private Integer quantity;`)
