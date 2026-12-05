package cn.lili.modules.appointment.convert;

import cn.lili.modules.appointment.entity.dos.AppointmentGoodsExt;
import cn.lili.modules.appointment.entity.dos.AppointmentSlotTemplate;
import cn.lili.modules.appointment.entity.dto.AppointmentGoodsExtSaveDTO;
import cn.lili.modules.appointment.entity.dto.AppointmentSlotTemplateDTO;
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
}
