package cn.breeze.modules.procurement.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 盘点单
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
@Schema(description = "盘点单")
public class InventoryCountVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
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
    private Date countTime;
}
