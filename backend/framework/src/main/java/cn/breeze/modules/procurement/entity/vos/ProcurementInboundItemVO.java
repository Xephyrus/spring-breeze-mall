package cn.breeze.modules.procurement.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 采购入库单明细
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
@Schema(description = "采购入库单明细")
public class ProcurementInboundItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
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
    private Integer inboundQuantity;
}
