package cn.breeze.modules.appointment.entity.dos;

import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 预约店铺配置，对应 {@code breeze_appointment_store_config}
 *
 * @author Bulbasaur
 * @since 2026-09-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@TableName("breeze_appointment_store_config")
@Schema(description = "预约店铺配置")
public class AppointmentStoreConfig extends BaseEntity {

    private String storeId;
    private String serviceMode;
    private Boolean workOrderVisible;
    private Boolean acceptOrderEnabled;
    private String configJson;
}
