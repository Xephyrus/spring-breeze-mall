package cn.breeze.modules.order.order.service;

import cn.breeze.modules.order.order.entity.dos.OrderPackageItem;
import java.util.List;

/**
 * 子订单业务层
 *
 * @author Chopper
 * @since 2020/11/17 7:36 下午
 */
public interface OrderPackageItemService {

    /**
     * 新增包裹明细。
     *
     * @param orderPackageItem 明细
     * @return 是否成功
     */
    boolean save(OrderPackageItem orderPackageItem);

    /**
     * 根据订单编号获取订单包裹列表
     * @param orderSn 订单编号
     * @return 子订单包裹列表
     */
    List<OrderPackageItem> getOrderPackageItemListByOrderSn(String orderSn);

    /**
     * 根据包裹编号获取子包裹列表
     * @param packageNo 包裹编号
     * @return 子包裹列表
     */
    List<OrderPackageItem> getOrderPackageItemListByPno(String packageNo);
}
