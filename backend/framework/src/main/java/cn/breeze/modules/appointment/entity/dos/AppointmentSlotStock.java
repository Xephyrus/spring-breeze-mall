package cn.breeze.modules.appointment.entity.dos;

import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 预约时段日历库存，对应 {@code breeze_appointment_slot_stock}
 *
 * @author Bulbasaur
 * @since 2026-09-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@TableName("breeze_appointment_slot_stock")
@Schema(description = "预约时段库存")
public class AppointmentSlotStock extends BaseEntity {

    private String goodsId;
    private String skuId;
    private String storeId;
    private Date slotDate;
    private String slotStartTime;
    private String slotEndTime;
    private Integer capacity;
    private Integer availableQty;

    @Version
    private Integer version;
}
