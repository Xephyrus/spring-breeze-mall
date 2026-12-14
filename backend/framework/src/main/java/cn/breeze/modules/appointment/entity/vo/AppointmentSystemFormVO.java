package cn.breeze.modules.appointment.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预约系统表单
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class AppointmentSystemFormVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "表单名称")
    private String formName;

    @Schema(description = "表单结构")
    private String formSchema;

    @Schema(description = "状态")
    private String status;
}
