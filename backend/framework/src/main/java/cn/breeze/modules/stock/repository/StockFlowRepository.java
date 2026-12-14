package cn.breeze.modules.stock.repository;

import cn.breeze.modules.stock.entity.dos.StockFlow;
import cn.breeze.modules.stock.mapper.StockFlowMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 库存流水数据访问。
 *
 * <p>流水是**只读的历史账**：这里不提供任何更新/删除方法。
 * 商品名与规格是写入时的快照，不随时间变化；缩略图另行按当前 SKU 补，不回写流水。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class StockFlowRepository {

    private final StockFlowMapper stockFlowMapper;

    /**
     * 流水分页（筛选条件全部可选），创建时间倒序。
     *
     * @param page      分页参数
     * @param storeId   店铺主键，可为空
     * @param goodsName 商品名模糊条件，可为空
     * @param skuId     SKU 主键，可为空
     * @param flowType  流水类型，可为空
     * @param direction 出入库方向，可为空
     * @param bizSn     业务单号模糊条件，可为空
     * @param startTime 起始时间，可为空
     * @param endTime   结束时间，可为空
     * @return 分页结果
     */
    /**
     * 写入一条库存流水。
     *
     * <p>流水的唯一约束由数据库兜底（重复消费会抛 DuplicateKeyException），
     * 业务层据此判断「已处理过」。
     *
     * @param flow 流水
     * @return 是否成功
     */
    public boolean insertFlow(StockFlow flow) {
        return stockFlowMapper.insert(flow) > 0;
    }

    public IPage<StockFlow> pageByCondition(
            IPage<StockFlow> page,
            String storeId,
            String goodsName,
            String skuId,
            String flowType,
            String direction,
            String bizSn,
            Date startTime,
            Date endTime) {
        return stockFlowMapper.selectPage(
                page,
                new LambdaQueryWrapper<StockFlow>()
                        .eq(storeId != null && !storeId.isEmpty(), StockFlow::getStoreId, storeId)
                        .like(goodsName != null && !goodsName.isEmpty(), StockFlow::getGoodsName, goodsName)
                        .eq(skuId != null && !skuId.isEmpty(), StockFlow::getSkuId, skuId)
                        .eq(flowType != null && !flowType.isEmpty(), StockFlow::getFlowType, flowType)
                        .eq(direction != null && !direction.isEmpty(), StockFlow::getDirection, direction)
                        .like(bizSn != null && !bizSn.isEmpty(), StockFlow::getBizSn, bizSn)
                        .ge(startTime != null, StockFlow::getCreateTime, startTime)
                        .le(endTime != null, StockFlow::getCreateTime, endTime)
                        .orderByDesc(StockFlow::getCreateTime));
    }
}
