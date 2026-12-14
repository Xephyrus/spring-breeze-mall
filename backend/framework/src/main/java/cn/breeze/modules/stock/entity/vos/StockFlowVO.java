package cn.breeze.modules.stock.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 库存流水
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class StockFlowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "规格")
    private String specs;

    @Schema(description = "流水类型")
    private String flowType;

    @Schema(description = "出入库方向")
    private String direction;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "变动前库存")
    private Integer beforeStock;

    @Schema(description = "变动后库存")
    private Integer afterStock;

    @Schema(description = "业务单号")
    private String bizSn;

    @Schema(description = "操作人")
    private String operator;

    @Schema(description = "备注")
    private String remark;
}
