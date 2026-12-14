package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionImportItem;
import cn.breeze.modules.distribution.mapper.DistributionImportItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销会员导入明细数据访问。
 *
 * <p>明细按行号升序返回：导入结果的可读性依赖「行号与 Excel 一致」，
 * 排序不能交给数据库默认顺序。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionImportItemRepository {

    private final DistributionImportItemMapper distributionImportItemMapper;

    /**
     * 批次明细分页。
     *
     * @param page    分页参数
     * @param batchId 批次 ID
     * @param status  明细状态，空表示不过滤
     * @return 明细分页
     */
    public IPage<DistributionImportItem> pageByBatch(
            IPage<DistributionImportItem> page, String batchId, String status) {
        return distributionImportItemMapper.selectPage(
                page,
                new LambdaQueryWrapper<DistributionImportItem>()
                        .eq(DistributionImportItem::getBatchId, batchId)
                        .eq(status != null && !status.isBlank(), DistributionImportItem::getStatus, status)
                        .orderByAsc(DistributionImportItem::getRowNum));
    }

    /**
     * 查批次的失败明细（导出失败清单用）。
     *
     * @param batchId 批次 ID
     * @return 失败明细，按行号升序
     */
    public List<DistributionImportItem> listFailByBatch(String batchId) {
        return distributionImportItemMapper.selectList(new LambdaQueryWrapper<DistributionImportItem>()
                .eq(DistributionImportItem::getBatchId, batchId)
                .eq(DistributionImportItem::getStatus, "FAIL")
                .orderByAsc(DistributionImportItem::getRowNum));
    }
}
