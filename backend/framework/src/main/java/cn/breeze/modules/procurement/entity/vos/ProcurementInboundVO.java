package cn.breeze.modules.procurement.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 采购入库单
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
@Schema(description = "采购入库单")
public class ProcurementInboundVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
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
    private String operatorName;
}
