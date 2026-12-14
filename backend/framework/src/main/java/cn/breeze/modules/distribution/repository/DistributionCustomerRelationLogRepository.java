package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionCustomerRelationLog;
import cn.breeze.modules.distribution.mapper.DistributionCustomerRelationLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * DistributionCustomerRelationLog 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionCustomerRelationLogRepository {

    private final DistributionCustomerRelationLogMapper distributionCustomerRelationLogMapper;

    /**
     * 查某条关系最近一次「失效类」变更（用于详情页展示失效时间与原因）。
     *
     * <p>只取 `EXPIRE` 与 `ADMIN_UNBIND`：其它变更类型（CREATE/REBIND 等）不代表关系失效，
     * 拿它们当失效依据会给出错误的失效时间。
     *
     * @param relationId 关系主键
     * @return 日志（不存在时为空）
     */
    public Optional<DistributionCustomerRelationLog> findLatestInvalidLog(String relationId) {
        return Optional.ofNullable(distributionCustomerRelationLogMapper.selectOne(
                new LambdaQueryWrapper<DistributionCustomerRelationLog>()
                        .eq(DistributionCustomerRelationLog::getRelationId, relationId)
                        .in(DistributionCustomerRelationLog::getChangeType, "EXPIRE", "ADMIN_UNBIND")
                        .orderByDesc(DistributionCustomerRelationLog::getCreateTime)
                        .last("limit 1")));
    }
}
