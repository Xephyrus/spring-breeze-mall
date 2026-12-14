package cn.breeze.modules.order.aftersale.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 售后原因
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
@Schema(description = "售后原因")
public class AfterSaleReasonVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "售后原因")
    private String reason;

    @Schema(description = "售后类型")
    private String serviceType;
}
