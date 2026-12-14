package cn.breeze.modules.order.aftersale.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 售后流转日志
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class AfterSaleLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "售后单号")
    private String sn;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人类型")
    private String operatorType;

    @Schema(description = "操作人名称")
    private String operatorName;

    @Schema(description = "日志内容")
    private String message;
}
