package cn.breeze.modules.appointment.convert;

import cn.breeze.modules.appointment.entity.dos.AppointmentGoodsExt;
import cn.breeze.modules.appointment.entity.dos.AppointmentServiceStaff;
import cn.breeze.modules.appointment.entity.dos.AppointmentSlotStock;
import cn.breeze.modules.appointment.entity.dos.AppointmentSlotTemplate;
import cn.breeze.modules.appointment.entity.dos.AppointmentStoreConfig;
import cn.breeze.modules.appointment.entity.dos.AppointmentSystemForm;
import cn.breeze.modules.appointment.entity.dos.AppointmentVerificationCode;
import cn.breeze.modules.appointment.entity.dos.AppointmentWorkOrder;
import cn.breeze.modules.appointment.entity.dto.AppointmentGoodsExtSaveDTO;
import cn.breeze.modules.appointment.entity.dto.AppointmentServiceStaffDTO;
import cn.breeze.modules.appointment.entity.dto.AppointmentSlotTemplateDTO;
import cn.breeze.modules.appointment.entity.dto.AppointmentStoreConfigDTO;
import cn.breeze.modules.appointment.entity.vo.AppointmentGoodsExtVO;
import cn.breeze.modules.appointment.entity.vo.AppointmentServiceStaffVO;
import cn.breeze.modules.appointment.entity.vo.AppointmentSlotStockVO;
import cn.breeze.modules.appointment.entity.vo.AppointmentStoreConfigVO;
import cn.breeze.modules.appointment.entity.vo.AppointmentSystemFormVO;
import cn.breeze.modules.appointment.entity.vo.AppointmentVerificationCodeVO;
import cn.breeze.modules.appointment.entity.vo.AppointmentWorkOrderVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

/**
 * 预约商品相关的 DTO → 实体转换。
 *
 * <p>用 MapStruct 在编译期生成实现，替代原来的 {@code BeanUtil.copyProperties}：
 * 字段改名/类型不匹配会在编译期暴露，而不是运行期静默丢字段。
 *
 * @author Bulishi
 */
@Mapper
public interface AppointmentConvertMapper {

    /** 静态实例：调用方不需要 Spring 注入，保持原调用点结构 */
    AppointmentConvertMapper INSTANCE = Mappers.getMapper(AppointmentConvertMapper.class);

    /**
     * 保存参数 → 商品扩展实体。
     *
     * @param dto 保存参数
     * @return 实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    AppointmentGoodsExt toExt(AppointmentGoodsExtSaveDTO dto);

    /**
     * 把保存参数覆盖到已有实体上（id/goodsId/storeId 不允许被覆盖）。
     *
     * @param dto 保存参数
     * @param ext 目标实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "goodsId", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    void updateExt(AppointmentGoodsExtSaveDTO dto, @MappingTarget AppointmentGoodsExt ext);

    /**
     * 时段模板 DTO → 实体。
     *
     * @param dto 模板 DTO
     * @return 实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    @Mapping(target = "goodsId", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    AppointmentSlotTemplate toTemplate(AppointmentSlotTemplateDTO dto);

    /**
     * 商品扩展实体 → 视图。
     *
     * @param ext 实体
     * @return 视图
     */
    @Mapping(target = "slotTemplates", ignore = true)
    @Mapping(target = "serviceAreaRequired", ignore = true)
    AppointmentGoodsExtVO toGoodsExtVO(AppointmentGoodsExt ext);

    /**
     * 门店配置 DTO → 实体。
     *
     * @param dto 配置参数
     * @return 实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    AppointmentStoreConfig toConfig(AppointmentStoreConfigDTO dto);

    /**
     * 覆盖已有门店配置（id/storeId/serviceMode 不允许被覆盖）。
     *
     * @param dto    配置参数
     * @param config 目标实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    @Mapping(target = "serviceMode", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    void updateConfig(AppointmentStoreConfigDTO dto, @MappingTarget AppointmentStoreConfig config);

    /**
     * 时段库存实体 → 视图。
     *
     * @param stock 库存实体
     * @return 视图
     */
    @Mapping(target = "showRemainingQty", ignore = true)
    AppointmentSlotStockVO toSlotStockVO(AppointmentSlotStock stock);

    /**
     * 技师 DTO → 实体。
     *
     * @param dto 技师参数
     * @return 实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    AppointmentServiceStaff toStaff(AppointmentServiceStaffDTO dto);

    /**
     * 覆盖技师信息（保留 id/storeId）。
     *
     * @param dto   技师参数
     * @param staff 目标实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    void updateStaff(AppointmentServiceStaffDTO dto, @MappingTarget AppointmentServiceStaff staff);

    /**
     * 覆盖已软删技师的绑定信息（保留 id/storeId/clerkUserId）。
     *
     * @param dto    技师参数
     * @param target 目标实体
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    @Mapping(target = "clerkUserId", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleteFlag", ignore = true)
    void updateStaffKeepingClerk(AppointmentServiceStaffDTO dto, @MappingTarget AppointmentServiceStaff target);

    /**
     * 核销码实体 → 视图。
     *
     * @param code 核销码
     * @return 视图
     */
    @Mapping(target = "staffName", ignore = true)
    AppointmentVerificationCodeVO toVerificationCodeVO(AppointmentVerificationCode code);

    /**
     * 工单记录 → 视图。
     *
     * @param record 工单
     * @return 视图
     */
    @Mapping(target = "storeName", ignore = true)
    @Mapping(target = "staffName", ignore = true)
    AppointmentWorkOrderVO toWorkOrderVO(AppointmentWorkOrder record);
    /**
     * 预约系统表单 → 视图。
     *
     * @param form 表单
     * @return 表单视图
     */
    AppointmentSystemFormVO toAppointmentSystemFormVO(AppointmentSystemForm form);
    /**
     * 服务人员 → 视图。
     *
     * @param staff 服务人员
     * @return 视图
     */
    AppointmentServiceStaffVO toServiceStaffVO(AppointmentServiceStaff staff);
    /**
     * 店铺预约配置 → 视图。
     *
     * @param config 配置
     * @return 视图
     */
    AppointmentStoreConfigVO toStoreConfigVO(AppointmentStoreConfig config);
}
