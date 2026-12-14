package cn.breeze.modules.procurement.repository;

import cn.breeze.modules.procurement.entity.dos.StockReason;
import cn.breeze.modules.procurement.mapper.StockReasonMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 库存变动原因字典数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class StockReasonRepository {

    private final StockReasonMapper stockReasonMapper;

    /**
     * 原因字典分页，创建时间倒序；两个条件都可为空。
     *
     * @param page     分页参数
     * @param reason   原因模糊条件，可为空
     * @param category 分类，可为空
     * @return 分页结果
     */
    /**
     * 新增原因。
     *
     * @param stockReason 原因
     * @return 是否成功
     */
    public boolean insert(StockReason stockReason) {
        return stockReasonMapper.insert(stockReason) > 0;
    }

    /**
     * 按主键更新。
     *
     * @param stockReason 原因
     * @return 是否成功
     */
    public boolean updateById(StockReason stockReason) {
        return stockReasonMapper.updateById(stockReason) > 0;
    }

    /**
     * 按主键删除。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return stockReasonMapper.deleteById(id) > 0;
    }

    public IPage<StockReason> pageByCondition(IPage<StockReason> page, String reason, String category) {
        return stockReasonMapper.selectPage(
                page,
                new LambdaQueryWrapper<StockReason>()
                        .like(reason != null && !reason.isEmpty(), StockReason::getReason, reason)
                        .eq(category != null && !category.isEmpty(), StockReason::getCategory, category)
                        .orderByDesc(StockReason::getCreateTime));
    }
}
