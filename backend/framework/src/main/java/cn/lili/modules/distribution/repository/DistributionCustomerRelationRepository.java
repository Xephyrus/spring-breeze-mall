package cn.lili.modules.distribution.repository;

import cn.lili.modules.distribution.entity.dos.DistributionCustomerRelation;
import cn.lili.modules.distribution.mapper.DistributionCustomerRelationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * DistributionCustomerRelation 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionCustomerRelationRepository {

    private final DistributionCustomerRelationMapper distributionCustomerRelationMapper;

    /**
     * 查会员当前的客户关系（一个会员同时只有一条关系记录）。
     *
     * <p>这是全域最高频的查询：扫码绑定、支付转永久、后台换绑/解绑、读当前归属都要先用它。
     * 因为「一个会员一条关系」是这张表的不变量，方法名用单数 `find` 而不是 `list`。
     *
     * @param memberId 会员主键
     * @return 关系记录（不存在时为空）
     */
    public Optional<DistributionCustomerRelation> findByMemberId(String memberId) {
        return Optional.ofNullable(
                distributionCustomerRelationMapper.selectOne(new LambdaQueryWrapper<DistributionCustomerRelation>()
                        .eq(DistributionCustomerRelation::getMemberId, memberId)));
    }

    /**
     * 查「待支付转永久」但已超期的关系（定时任务清理用）。
     *
     * @param now 当前时间
     * @return 关系记录
     */
    public List<DistributionCustomerRelation> listExpiredPending(Date now) {
        return distributionCustomerRelationMapper.selectList(new LambdaQueryWrapper<DistributionCustomerRelation>()
                .eq(DistributionCustomerRelation::getRelationStatus, "PENDING")
                .lt(DistributionCustomerRelation::getPendingPermanentDeadline, now));
    }

    /**
     * 查短期绑定已到期的关系（定时任务清理用）。
     *
     * @param now 当前时间
     * @return 关系记录
     */
    public List<DistributionCustomerRelation> listExpiredTemporary(Date now) {
        return distributionCustomerRelationMapper.selectList(new LambdaQueryWrapper<DistributionCustomerRelation>()
                .eq(DistributionCustomerRelation::getRelationStatus, "TEMPORARY")
                .lt(DistributionCustomerRelation::getExpireAt, now));
    }
    /**
     * 统计某分销员名下的客户关系数（实时统计，不读冗余字段）。
     *
     * @param distributionId 分销员主键
     * @return 客户数
     */
    public long countByDistributionId(String distributionId) {
        return distributionCustomerRelationMapper.selectCount(new LambdaQueryWrapper<DistributionCustomerRelation>()
                .eq(DistributionCustomerRelation::getDistributionId, distributionId));
    }
}
