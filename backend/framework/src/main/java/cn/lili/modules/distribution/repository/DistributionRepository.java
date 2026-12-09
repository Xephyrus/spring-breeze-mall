package cn.lili.modules.distribution.repository;

import cn.lili.modules.distribution.entity.dos.Distribution;
import cn.lili.modules.distribution.mapper.DistributionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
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
}
