package cn.breeze.modules.order.order.serviceimpl;

import cn.breeze.modules.order.order.entity.dos.OrderPackageItem;
import cn.breeze.modules.order.order.service.OrderPackageItemService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单包裹业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 7:38 下午
 */
@Service
@Transactional(rollbackFor = Exception.class)
@lombok.RequiredArgsConstructor
public class OrderPackageItemServiceImpl implements OrderPackageItemService {

    private final cn.breeze.modules.order.order.repository.OrderPackageItemRepository orderPackageItemRepository;

    @Override
    public boolean save(OrderPackageItem orderPackageItem) {
        return orderPackageItemRepository.insert(orderPackageItem);
    }

    /**
     * 根据订单编号获取订单包裹列表
     * @param orderSn 订单编号
     * @return 子订单包裹列表
     */
    @Override
    public List<OrderPackageItem> getOrderPackageItemListByOrderSn(String orderSn) {
        return orderPackageItemRepository.listByOrderSn(orderSn);
    }

    /**
     * 根据包裹编号获取子包裹列表
     * @param packageNo 包裹编号
     * @return 子包裹列表
     */
    @Override
    public List<OrderPackageItem> getOrderPackageItemListByPno(String packageNo) {
        return orderPackageItemRepository.listByPackageNo(packageNo);
    }
}
