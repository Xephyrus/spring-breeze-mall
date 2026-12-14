package cn.breeze.modules.procurement.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 报损单明细视图。
 *
 * @author Bulbasaur
 * @since 2025-12-18
 */
@Data
@NoArgsConstructor
@Schema(description = "报损单明细")
public class DamageReportItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "报损单ID")
    private String reportId;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "单价")
    private Double unitPrice;

    @Schema(description = "金额")
    private Double amount;
}
