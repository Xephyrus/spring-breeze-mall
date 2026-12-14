package cn.breeze.modules.system.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 物流公司
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
@Schema(description = "物流公司")
public class LogisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "物流公司名称")
    private String name;

    @Schema(description = "物流公司code")
    private String code;

    @Schema(description = "是否禁用")
    private String disabled;

    @Schema(description = "表单模板")
    private String formItems;

    @Schema(description = "备用字段")
    private String standBy;
}
