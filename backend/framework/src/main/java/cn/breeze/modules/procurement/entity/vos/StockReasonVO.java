package cn.breeze.modules.procurement.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 库存原因
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class StockReasonVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "分类")
    private String category;
}
