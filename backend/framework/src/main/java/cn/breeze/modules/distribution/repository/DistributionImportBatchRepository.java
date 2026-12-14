package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionImportBatch;
import cn.breeze.modules.distribution.mapper.DistributionImportBatchMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销会员导入批次数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 按主键查询导入批次。
     *
     * @param id 主键
     * @return 批次（不存在时为空）
     */
    public java.util.Optional<DistributionImportBatch> findById(String id) {
        return java.util.Optional.ofNullable(distributionImportBatchMapper.selectById(id));
    }

    /**
     * 新增导入批次。
     *
     * @param batch 批次
     * @return 是否成功
     */
    public boolean insert(DistributionImportBatch batch) {
        return distributionImportBatchMapper.insert(batch) > 0;
    }

    /**
     * 按主键更新导入批次。
     *
     * @param batch 批次
     * @return 是否成功
     */
    public boolean updateById(DistributionImportBatch batch) {
        return distributionImportBatchMapper.updateById(batch) > 0;
    }
}
