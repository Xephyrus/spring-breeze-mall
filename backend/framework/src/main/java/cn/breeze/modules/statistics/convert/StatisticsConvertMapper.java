package cn.breeze.modules.statistics.convert;

import cn.breeze.modules.search.entity.dto.HotWordsSearchParams;
import cn.breeze.modules.statistics.entity.dos.PlatformViewData;
import cn.breeze.modules.statistics.entity.dto.StatisticsQueryParam;
import cn.breeze.modules.statistics.entity.vo.PlatformViewVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 统计域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝；
 * 视图/DTO 由业务补充的字段不参与映射，故用 {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StatisticsConvertMapper {

    /** 静态实例 */
    StatisticsConvertMapper INSTANCE = Mappers.getMapper(StatisticsConvertMapper.class);

    /**
     * 热搜查询参数 → 统计查询参数。
     *
     * @param source 热搜查询参数
     * @param target 目标查询参数
     */
    void applyStatisticsQueryParam(HotWordsSearchParams source, @MappingTarget StatisticsQueryParam target);
    /**
     * 平台访问数据 → 访问数据视图。
     *
     * @param data   访问数据
     * @param target 目标视图
     */
    void copyPlatformView(PlatformViewData data, @MappingTarget PlatformViewVO target);
}
