package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionVisitEvent;
import cn.breeze.modules.distribution.mapper.DistributionVisitEventMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销访问事件数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionVisitEventRepository {

    private final DistributionVisitEventMapper distributionVisitEventMapper;

    /**
     * 全部访问事件数（累计访问人次）。
     *
     * @return 数量
     */
    public long countAll() {
        return distributionVisitEventMapper.selectCount(new LambdaQueryWrapper<>());
    }

    /**
     * 统计某分销员带来的访问人次。
     *
     * @param distributionId 分销员主键
     * @return 访问人次
     */
    public long countByDistributionId(String distributionId) {
        return distributionVisitEventMapper.selectCount(new LambdaQueryWrapper<DistributionVisitEvent>()
                .eq(DistributionVisitEvent::getDistributionId, distributionId));
    }

    /**
     * 统计某商品被访问的人次。
     *
     * @param goodsId 商品 ID
     * @return 访问人次
     */
    public long countByGoodsId(String goodsId) {
        return distributionVisitEventMapper.selectCount(
                new LambdaQueryWrapper<DistributionVisitEvent>().eq(DistributionVisitEvent::getGoodsId, goodsId));
    }
}
