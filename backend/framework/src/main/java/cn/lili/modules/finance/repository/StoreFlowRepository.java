package cn.lili.modules.finance.repository;

import cn.lili.modules.order.order.entity.dos.StoreFlow;
import cn.lili.modules.order.order.mapper.StoreFlowMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 店铺流水读取（导出专用）。
 *
 * <p>导出分两步：先 `countExport` 判行数上限，再 `pageExport` 分批取。
 * 两步用同一组条件，所以条件构造是私有方法——**不让 `Wrapper` 穿过方法边界**，
 * 调用方只能拿到「条件 + 分页」的结果。
 *
 * <p>**只提供导出用的条件读**：`StoreFlowMapper` 本身有接受 `Wrapper` 的统计方法（报表参数），
 * 那些属于固定的结构性例外，不搬到这里。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class StoreFlowRepository {

    private final StoreFlowMapper storeFlowMapper;

    /**
     * 导出前的总行数（用于行数上限校验）。
     *
     * @param storeId   店铺主键，可为空
     * @param flowType  流水类型，可为空
     * @param startTime 起始时间（Date），可为空
     * @param endTime   结束时间（Date），可为空
     * @param startDate 起始日期（字符串），可为空
     * @param endDate   结束日期（字符串），可为空
     * @return 总行数
     */
    public long countExport(
            String storeId, String flowType, Date startTime, Date endTime, String startDate, String endDate) {
        return storeFlowMapper.selectCount(condition(storeId, flowType, startTime, endTime, startDate, endDate));
    }

    /**
     * 导出的分页查询。
     *
     * @param page      分页参数
     * @param storeId   店铺主键，可为空
     * @param flowType  流水类型，可为空
     * @param startTime 起始时间（Date），可为空
     * @param endTime   结束时间（Date），可为空
     * @param startDate 起始日期（字符串），可为空
     * @param endDate   结束日期（字符串），可为空
     * @return 分页结果
     */
    public IPage<StoreFlow> pageExport(
            IPage<StoreFlow> page,
            String storeId,
            String flowType,
            Date startTime,
            Date endTime,
            String startDate,
            String endDate) {
        return storeFlowMapper.selectPage(page, condition(storeId, flowType, startTime, endTime, startDate, endDate));
    }

    /**
     * 条件构造：`startTime/endTime`（Date）优先，都为空才退回 `startDate/endDate`（字符串）。
     *
     * <p>只有起止都有才加 between，单边不生效——导出场景单边边界容易导致全表扫描。
     */
    private LambdaQueryWrapper<StoreFlow> condition(
            String storeId, String flowType, Date startTime, Date endTime, String startDate, String endDate) {
        LambdaQueryWrapper<StoreFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(storeId != null && !storeId.isEmpty(), StoreFlow::getStoreId, storeId);
        wrapper.eq(flowType != null && !flowType.isEmpty(), StoreFlow::getFlowType, flowType);
        if (startTime != null && endTime != null) {
            wrapper.between(StoreFlow::getCreateTime, startTime, endTime);
        } else if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
            wrapper.between(StoreFlow::getCreateTime, startDate, endDate);
        }
        wrapper.orderByDesc(StoreFlow::getCreateTime);
        return wrapper;
    }
}
