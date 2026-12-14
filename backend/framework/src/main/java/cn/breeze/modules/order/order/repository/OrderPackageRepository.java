package cn.breeze.modules.order.order.repository;

import cn.breeze.modules.order.order.entity.dos.OrderPackage;
import cn.breeze.modules.order.order.mapper.OrderPackageMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 订单包裹数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class OrderPackageRepository {

    private final OrderPackageMapper orderPackageMapper;

    /**
     * 新增订单包裹。
     *
     * @param orderPackage 包裹
     * @return 是否成功
     */
    public boolean insert(OrderPackage orderPackage) {
        return orderPackageMapper.insert(orderPackage) > 0;
    }

    /**
     * 查某订单的全部包裹。
     *
     * @param orderSn 订单号
     * @return 包裹列表
     */
    public List<OrderPackage> listByOrderSn(String orderSn) {
        return orderPackageMapper.selectList(
                Wrappers.<OrderPackage>lambdaQuery().eq(OrderPackage::getOrderSn, orderSn));
    }
}
