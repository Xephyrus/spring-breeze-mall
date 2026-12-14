package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionRecruitApplication;
import cn.breeze.modules.distribution.mapper.DistributionRecruitApplicationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销招募申请数据访问。
 *
 * <p>「同一会员可多次申请，只有最新一条有意义」——所以按会员查一律带
 * `orderByDesc(createTime) limit 1`，方法名用 `findLatest` / `findPending` 表明这一点。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionRecruitApplicationRepository {

    private final DistributionRecruitApplicationMapper distributionRecruitApplicationMapper;

    /**
     * 查会员最近一次申请（不论状态）。
     *
     * @param memberId 会员主键
     * @return 申请（不存在时为空）
     */
    public Optional<DistributionRecruitApplication> findLatestByMemberId(String memberId) {
        return Optional.ofNullable(
                distributionRecruitApplicationMapper.selectOne(new LambdaQueryWrapper<DistributionRecruitApplication>()
                        .eq(DistributionRecruitApplication::getMemberId, memberId)
                        .orderByDesc(DistributionRecruitApplication::getCreateTime)
                        .last("limit 1")));
    }

    /**
     * 查会员最近一次「待审核」申请。
     *
     * @param memberId 会员主键
     * @return 申请（不存在时为空）
     */
    public Optional<DistributionRecruitApplication> findPendingByMemberId(String memberId) {
        return Optional.ofNullable(
                distributionRecruitApplicationMapper.selectOne(new LambdaQueryWrapper<DistributionRecruitApplication>()
                        .eq(DistributionRecruitApplication::getMemberId, memberId)
                        .eq(DistributionRecruitApplication::getApplicationStatus, "PENDING")
                        .orderByDesc(DistributionRecruitApplication::getCreateTime)
                        .last("limit 1")));
    }

    /**
     * 查全部待审核申请（定时补建分销员用）。
     *
     * @return 申请列表，按创建时间倒序
     */
    public List<DistributionRecruitApplication> listPending() {
        return distributionRecruitApplicationMapper.selectList(new LambdaQueryWrapper<DistributionRecruitApplication>()
                .eq(DistributionRecruitApplication::getApplicationStatus, "PENDING")
                .orderByDesc(DistributionRecruitApplication::getCreateTime));
    }
}
