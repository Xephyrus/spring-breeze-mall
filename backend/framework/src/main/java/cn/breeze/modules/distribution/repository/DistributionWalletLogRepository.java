package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionWalletLog;
import cn.breeze.modules.distribution.mapper.DistributionWalletLogMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销钱包流水数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class DistributionWalletLogRepository {

    private final DistributionWalletLogMapper distributionWalletLogMapper;

    /**
     * 流水分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<DistributionWalletLog> pageMatching(
            IPage<DistributionWalletLog> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<DistributionWalletLog> wrapper) {
        return distributionWalletLogMapper.selectPage(page, wrapper);
    }
}
