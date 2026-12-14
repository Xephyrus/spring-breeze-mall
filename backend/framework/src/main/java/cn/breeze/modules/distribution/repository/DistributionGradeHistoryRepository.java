package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionGradeHistory;
import cn.breeze.modules.distribution.mapper.DistributionGradeHistoryMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销员等级变更历史数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class DistributionGradeHistoryRepository {

    private final DistributionGradeHistoryMapper distributionGradeHistoryMapper;

    /**
     * 等级变更历史分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<DistributionGradeHistory> pageMatching(
            IPage<DistributionGradeHistory> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<DistributionGradeHistory> wrapper) {
        return distributionGradeHistoryMapper.selectPage(page, wrapper);
    }
}
