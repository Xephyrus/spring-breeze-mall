package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionShareEvent;
import cn.breeze.modules.distribution.mapper.DistributionShareEventMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销分享事件数据访问。
 *
 * <p>条件全部可选（商品/时间），所以参数为空即不过滤；方法内部用条件开关而不是让调用方拼 Wrapper。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class DistributionShareEventRepository {

    private final DistributionShareEventMapper distributionShareEventMapper;

    /**
     * 按商品与时间区间查分享事件（两个条件都可为空）。
     *
     * @param goodsId 商品 ID，null 不限制
     * @param start   起始时间，null 不限制
     * @param end     结束时间，null 不限制
     * @return 分享事件列表
     */
    public List<DistributionShareEvent> listByGoodsAndTimeRange(String goodsId, Date start, Date end) {
        return distributionShareEventMapper.selectList(new LambdaQueryWrapper<DistributionShareEvent>()
                .eq(goodsId != null, DistributionShareEvent::getGoodsId, goodsId)
                .between(start != null && end != null, DistributionShareEvent::getShareTime, start, end));
    }

    /**
     * 统计某分销员的分享次数。
     *
     * @param distributionId 分销员主键
     * @return 分享次数
     */
    public long countByDistributionId(String distributionId) {
        return distributionShareEventMapper.selectCount(new LambdaQueryWrapper<DistributionShareEvent>()
                .eq(DistributionShareEvent::getDistributionId, distributionId));
    }

    /**
     * 新增分享事件。
     *
     * @param event 事件
     * @return 是否成功
     */
    public boolean insert(DistributionShareEvent event) {
        return distributionShareEventMapper.insert(event) > 0;
    }

    /**
     * 判断事件是否已记录（幂等去重）。
     *
     * @param eventId 事件 ID
     * @return 是否已存在
     */
    public boolean existsByEventId(String eventId) {
        return distributionShareEventMapper.selectCount(
                        com.baomidou.mybatisplus.core.toolkit.Wrappers.<DistributionShareEvent>lambdaQuery()
                                .eq(DistributionShareEvent::getEventId, eventId))
                > 0;
    }
}
