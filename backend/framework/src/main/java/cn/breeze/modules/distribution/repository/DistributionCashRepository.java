package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionCash;
import cn.breeze.modules.distribution.mapper.DistributionCashMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销提现申请数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class DistributionCashRepository {

    private final DistributionCashMapper distributionCashMapper;

    /**
     * 提现申请分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<DistributionCash> pageMatching(
            IPage<DistributionCash> page, com.baomidou.mybatisplus.core.conditions.Wrapper<DistributionCash> wrapper) {
        return distributionCashMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件查询提现申请（导出用）。
     *
     * @param wrapper 查询条件
     * @return 申请列表
     */
    public List<DistributionCash> listMatching(
            com.baomidou.mybatisplus.core.conditions.Wrapper<DistributionCash> wrapper) {
        return distributionCashMapper.selectList(wrapper);
    }

    /**
     * 按主键查询提现申请。
     *
     * @param id 主键
     * @return 申请（不存在时为空）
     */
    public Optional<DistributionCash> findById(String id) {
        return Optional.ofNullable(distributionCashMapper.selectById(id));
    }

    /**
     * 新增提现申请。
     *
     * @param cash 申请
     * @return 是否成功
     */
    public boolean insert(DistributionCash cash) {
        return distributionCashMapper.insert(cash) > 0;
    }

    /**
     * 按主键更新提现申请。
     *
     * @param cash 申请
     * @return 是否成功
     */
    public boolean updateById(DistributionCash cash) {
        return distributionCashMapper.updateById(cash) > 0;
    }
}
