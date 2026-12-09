package cn.lili.modules.distribution.repository;

import cn.lili.modules.distribution.entity.dos.DistributionImportBatch;
import cn.lili.modules.distribution.mapper.DistributionImportBatchMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销会员导入批次数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionImportBatchRepository {

    private final DistributionImportBatchMapper distributionImportBatchMapper;

    /**
     * 批次分页，按创建时间倒序（最新批次在最前）。
     *
     * @param page 分页参数
     * @return 批次分页
     */
    public IPage<DistributionImportBatch> pageBatches(IPage<DistributionImportBatch> page) {
        return distributionImportBatchMapper.selectPage(
                page,
                new LambdaQueryWrapper<DistributionImportBatch>().orderByDesc(DistributionImportBatch::getCreateTime));
    }
}
