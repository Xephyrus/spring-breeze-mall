package cn.breeze.modules.order.order.service;

import cn.breeze.modules.order.order.entity.dos.OrderPackage;
import cn.breeze.modules.order.order.entity.vo.OrderPackageVO;
import java.util.List;

/**
 * 子订单业务层
 *
 * @author Chopper
 * @since 2020/11/17 7:36 下午
 */
public interface OrderPackageService {

    /**
     * 新增订单包裹。
     *
     * @param orderPackage 包裹
     * @return 是否成功
     */
    boolean save(OrderPackage orderPackage);

    /**
     * 根据订单编号获取订单包裹列表
     * @param orderSn
     * @return
     */
    List<OrderPackage> orderPackageList(String orderSn);

    /**
     * 获取指定订单编号的所有包裹
     * @param orderSn
     * @return
     */
    List<OrderPackageVO> getOrderPackageVOList(String orderSn);
}
