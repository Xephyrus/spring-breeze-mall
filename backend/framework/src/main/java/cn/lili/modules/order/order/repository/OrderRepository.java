package cn.lili.modules.order.order.repository;

import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 订单主表数据访问。
 *
 * <p>先收「按单号查」这一组高频意图：以前同一个「按单号查订单」在 20 多个地方各写一遍，
 * 有的带店铺/会员范围、有的不带，语义漂移没人发现。</p>
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}：方法名描述意图，
 * 不对外暴露 Wrapper；读返回实体/分页，写返回 void 或影响行数。</p>
 *
 * <p>本批只收 appointment 跨域需要的 4 个方法；订单域自身的状态流转查询
 * （条件更新、加锁查、归属字段子集等）留在后续批次，避免一次性改动过多构造器、
 * 牵连十几处测试装配。</p>
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class OrderRepository {

    private final OrderMapper orderMapper;

    /**
     * 按单号查订单（不过滤删除标记，与历史实现一致）。
     *
     * @param sn 订单号
     * @return 订单（不存在时为空）
     */
    public Optional<Order> findBySn(String sn) {
        return Optional.ofNullable(orderMapper.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getSn, sn)));
    }

    /**
     * 按单号 + 店铺查订单，用于店铺维度的越权校验。
     *
     * @param sn      订单号
     * @param storeId 店铺 ID
     * @return 订单（不存在时为空）
     */
    public Optional<Order> findBySnAndStore(String sn, String storeId) {
        return Optional.ofNullable(orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getSn, sn).eq(Order::getStoreId, storeId)));
    }

    /**
     * 按单号 + 会员查订单，用于买家维度的越权校验。
     *
     * @param sn       订单号
     * @param memberId 会员 ID
     * @return 订单（不存在时为空）
     */
    public Optional<Order> findBySnAndMember(String sn, String memberId) {
        return Optional.ofNullable(orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getSn, sn).eq(Order::getMemberId, memberId)));
    }

    /**
     * 按单号批量查订单。
     *
     * @param sns 订单号集合
     * @return 订单列表
     */
    public List<Order> listBySns(Collection<String> sns) {
        if (sns == null || sns.isEmpty()) {
            return List.of();
        }
        return orderMapper.selectList(new LambdaQueryWrapper<Order>().in(Order::getSn, sns));
    }
}
