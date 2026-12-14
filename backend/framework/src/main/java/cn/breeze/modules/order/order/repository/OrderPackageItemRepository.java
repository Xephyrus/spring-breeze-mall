package cn.breeze.modules.order.order.repository;

import cn.breeze.modules.order.order.entity.dos.OrderPackageItem;
import cn.breeze.modules.order.order.mapper.OrderPackageItemMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 订单包裹明细数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class OrderPackageItemRepository {

    private final OrderPackageItemMapper orderPackageItemMapper;

    /**
     * 新增包裹明细。
     *
     * @param orderPackageItem 明细
     * @return 是否成功
     */
    public boolean insert(OrderPackageItem orderPackageItem) {
        return orderPackageItemMapper.insert(orderPackageItem) > 0;
    }

    /**
     * 查某订单的包裹明细。
     *
     * @param orderSn 订单号
     * @return 明细列表
     */
    public List<OrderPackageItem> listByOrderSn(String orderSn) {
        return orderPackageItemMapper.selectList(
                Wrappers.<OrderPackageItem>lambdaQuery().eq(OrderPackageItem::getOrderSn, orderSn));
    }

    /**
     * 查某包裹的明细。
     *
     * @param packageNo 包裹号
     * @return 明细列表
     */
    public List<OrderPackageItem> listByPackageNo(String packageNo) {
        return orderPackageItemMapper.selectList(
                Wrappers.<OrderPackageItem>lambdaQuery().eq(OrderPackageItem::getPackageNo, packageNo));
    }
}
