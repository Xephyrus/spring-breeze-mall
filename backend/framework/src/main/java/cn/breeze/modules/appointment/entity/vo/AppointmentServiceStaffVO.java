package cn.breeze.modules.appointment.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预约服务人员
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class AppointmentServiceStaffVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店员用户ID")
    private String clerkUserId;

    @Schema(description = "姓名")
    private String staffName;

    @Schema(description = "证件照URL")
    private String idPhotoUrl;

    @Schema(description = "联系电话（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String contactPhone;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态")
    private String status;
}
