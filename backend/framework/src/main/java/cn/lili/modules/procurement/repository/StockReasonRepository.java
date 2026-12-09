package cn.lili.modules.procurement.repository;

import cn.lili.modules.procurement.entity.dos.StockReason;
import cn.lili.modules.procurement.mapper.StockReasonMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 库存变动原因字典数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
    public IPage<StockReason> pageByCondition(IPage<StockReason> page, String reason, String category) {
        return stockReasonMapper.selectPage(
                page,
                new LambdaQueryWrapper<StockReason>()
                        .like(reason != null && !reason.isEmpty(), StockReason::getReason, reason)
                        .eq(category != null && !category.isEmpty(), StockReason::getCategory, category)
                        .orderByDesc(StockReason::getCreateTime));
    }
}
