package cn.breeze.modules.appointment.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店铺预约配置
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class AppointmentStoreConfigVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "服务模式")
    private String serviceMode;

    @Schema(description = "工单是否可见")
    private Boolean workOrderVisible;

    @Schema(description = "是否可接单")
    private Boolean acceptOrderEnabled;

    @Schema(description = "配置JSON")
    private String configJson;
}
