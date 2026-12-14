package cn.breeze.modules.order.trade.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单日志
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class OrderLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人类型")
    private String operatorType;

    @Schema(description = "操作人名称")
    private String operatorName;

    @Schema(description = "日志内容")
    private String message;
}
