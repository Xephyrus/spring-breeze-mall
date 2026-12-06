package cn.lili.modules.system.convert;

import cn.lili.modules.system.entity.dos.Region;
import cn.lili.modules.system.entity.vo.RegionVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 系统域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SystemConvertMapper {

    /** 静态实例 */
    SystemConvertMapper INSTANCE = Mappers.getMapper(SystemConvertMapper.class);

    /**
     * 地区 → 地区视图。
     *
     * @param region 地区
     * @param target 目标视图
     */
    void copyRegion(Region region, @MappingTarget RegionVO target);
    /**
     * 地区实体 → 地区视图。
     *
     * @param region 地区实体
     * @return 地区视图
     */
    RegionVO toRegionVO(Region region);
}
