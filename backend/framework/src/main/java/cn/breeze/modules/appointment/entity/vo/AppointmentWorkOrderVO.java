package cn.breeze.modules.appointment.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预约工单视图（含店铺与技师名称）。
 *
 * <p>**不继承实体**：字段显式列出，实体新增字段不会自动进入接口响应。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class AppointmentWorkOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "工单号")
    private String workOrderSn;

    @Schema(description = "订单号")
    private String orderSn;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "服务模式")
    private String serviceMode;

    @Schema(description = "服务状态")
    private String serviceStatus;

    @Schema(description = "预约时间")
    private Date appointmentTime;

    @Schema(description = "预约人姓名")
    private String bookerName;

    @Schema(description = "预约人电话（脱敏）")
    @cn.breeze.common.security.sensitive.Sensitive(
            strategy = cn.breeze.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String bookerPhone;

    @Schema(description = "预约地址")
    private String appointmentAddress;

    @Schema(description = "技师ID")
    private String staffId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "技师名称")
    private String staffName;
}
