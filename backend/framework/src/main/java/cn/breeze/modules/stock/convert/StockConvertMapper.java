package cn.breeze.modules.stock.convert;

import cn.breeze.modules.stock.entity.dos.StockFlow;
import cn.breeze.modules.stock.entity.dos.StockOutbound;
import cn.breeze.modules.stock.entity.vos.StockFlowVO;
import cn.breeze.modules.stock.entity.vos.StockOutboundVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 库存域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StockConvertMapper {

    /** 静态实例 */
    StockConvertMapper INSTANCE = Mappers.getMapper(StockConvertMapper.class);

    /**
     * 出库单 → 出库单视图。
     *
     * @param outbound 出库单
     * @param target   目标视图
     */
    void copyStockOutbound(StockOutbound outbound, @MappingTarget StockOutboundVO target);
    /**
     * 出库单实体 → 视图。
     *
     * @param outbound 出库单
     * @return 视图
     */
    StockOutboundVO toStockOutboundVO(StockOutbound outbound);
    /**
     * 库存流水 → 视图。
     *
     * @param flow 流水
     * @return 视图
     */
    StockFlowVO toStockFlowVO(StockFlow flow);
}
