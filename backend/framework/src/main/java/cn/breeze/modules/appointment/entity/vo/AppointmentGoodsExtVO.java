package cn.breeze.modules.appointment.entity.vo;

import cn.breeze.modules.appointment.entity.dos.AppointmentSlotTemplate;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 预约商品扩展视图
 *
 * @author Bulbasaur
 * @since 2026-09-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "预约商品扩展视图")
public class AppointmentGoodsExtVO implements Serializable {

    private String goodsId;
    private String storeId;
    private String serviceModes;
    private Boolean showRemainingQty;
    private String bookableDateMode;
    private Date customDateStart;
    private Date customDateEnd;
    private String customWeekdays;
    private Integer bookingDateRangeDays;
    private String advanceBookingMode;
    private Integer advanceBookingHours;
    private String cancelMode;
    private Integer cancelHours;
    private String formSubmitMode;
    private String systemFormId;
    private String systemFormSnapshot;
    private Integer serviceDurationMinutes;
    private String slotDivisionMode;
    private String autoStartTime;
    private String autoEndTime;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    @Schema(description = "时段模板列表")
    private List<AppointmentSlotTemplate> slotTemplates;

    @Schema(description = "上门服务已开启电子围栏，结算须地图选点")
    private Boolean serviceAreaRequired;
}
