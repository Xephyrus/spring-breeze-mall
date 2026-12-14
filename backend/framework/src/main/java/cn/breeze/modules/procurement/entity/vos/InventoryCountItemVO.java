package cn.breeze.modules.procurement.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 盘点单明细
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
@Schema(description = "盘点单明细")
public class InventoryCountItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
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
    private Integer quantity;
}
