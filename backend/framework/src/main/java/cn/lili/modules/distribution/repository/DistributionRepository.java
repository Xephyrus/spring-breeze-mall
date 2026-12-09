package cn.lili.modules.distribution.repository;

import cn.lili.modules.distribution.entity.dos.Distribution;
import cn.lili.modules.distribution.mapper.DistributionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销员数据访问。
 *
 * <p>「一个会员最多一条分销员记录」是这张表的不变量，所以按会员查用单数 `find`。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionRepository {

    private final DistributionMapper distributionMapper;

    /**
     * 按会员查分销员（一个会员最多一条）。
     *
     * @param memberId 会员主键
     * @return 分销员（不存在时为空）
     */
    public Optional<Distribution> findByMemberId(String memberId) {
        return Optional.ofNullable(distributionMapper.selectOne(new LambdaQueryWrapper<Distribution>()
                .eq(Distribution::getMemberId, memberId)
                .last("limit 1")));
    }

    /**
     * 按会员集合查分销员（按上级手机号反查上级分销员时用）。
     *
     * @param memberIds 会员主键集合
     * @return 分销员列表
     */
    public List<Distribution> listByMemberIds(Collection<String> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }
        return distributionMapper.selectList(
                new LambdaQueryWrapper<Distribution>().in(Distribution::getMemberId, memberIds));
    }
    /**
     * 统计指定状态的分销员数。
     *
     * @param distributionStatus 分销员状态
     * @return 数量
     */
    public long countByStatus(String distributionStatus) {
        return distributionMapper.selectCount(
                new LambdaQueryWrapper<Distribution>().eq(Distribution::getDistributionStatus, distributionStatus));
    }

    /**
     * 统计有上级的分销员数（下级分销员）。
     *
     * @return 数量
     */
    public long countWithParent() {
        return distributionMapper.selectCount(
                new LambdaQueryWrapper<Distribution>().isNotNull(Distribution::getParentDistributionId));
    }

    /**
     * 统计指定状态、且在时间区间内加入的分销员数（今日新增）。
     *
     * @param distributionStatus 分销员状态
     * @param start              起始时间
     * @param end                结束时间
     * @return 数量
     */
    public long countByStatusBetween(String distributionStatus, Date start, Date end) {
        return distributionMapper.selectCount(new LambdaQueryWrapper<Distribution>()
                .eq(Distribution::getDistributionStatus, distributionStatus)
                .between(Distribution::getJoinTime, start, end));
    }

    /**
     * 统计时间区间内加入、且有上级的分销员数（今日新增加盟）。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 数量
     */
    public long countWithParentBetween(Date start, Date end) {
        return distributionMapper.selectCount(new LambdaQueryWrapper<Distribution>()
                .isNotNull(Distribution::getParentDistributionId)
                .between(Distribution::getJoinTime, start, end));
    }

    /**
     * 行为数据分页：只看审核通过的分销员，可选单个分销员。
     *
     * @param page           分页参数
     * @param distributionId 分销员主键，null 表示全部
     * @param status         审核通过状态
     * @return 分页结果
     */
    public IPage<Distribution> pageByStatus(IPage<Distribution> page, String status, String distributionId) {
        return distributionMapper.selectPage(
                page,
                new LambdaQueryWrapper<Distribution>()
                        .eq(Distribution::getDistributionStatus, status)
                        .eq(distributionId != null, Distribution::getId, distributionId));
    }
}
