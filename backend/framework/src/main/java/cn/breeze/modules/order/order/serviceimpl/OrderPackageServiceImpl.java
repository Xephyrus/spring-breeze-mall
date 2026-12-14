package cn.breeze.modules.order.order.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderPackage;
import cn.breeze.modules.order.order.entity.dos.OrderPackageItem;
import cn.breeze.modules.order.order.entity.vo.OrderPackageVO;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.OrderPackageItemService;
import cn.breeze.modules.order.order.service.OrderPackageService;
import cn.breeze.modules.system.entity.vo.Traces;
import cn.breeze.modules.system.support.LogisticsGatewaySupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单包裹业务层实现
 * 包裹轨迹通过独立物流网关读取，不依赖会回调订单发货的完整物流服务，避免订单装配循环。
 *
 * @author Chopper
 * @since 2020/11/17 7:38 下午
 */
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class OrderPackageServiceImpl implements OrderPackageService {

    private final cn.breeze.modules.order.order.repository.OrderPackageRepository orderPackageRepository;

    @Override
    public boolean save(OrderPackage orderPackage) {
        return orderPackageRepository.insert(orderPackage);
    }

    private final OrderPackageItemService orderpackageItemService;

    private final LogisticsGatewaySupport logisticsGateway;

    private final OrderMapper orderMapper;

    private final OrderRepository orderRepository;

    @Override
    public List<OrderPackage> orderPackageList(String orderSn) {
        return orderPackageRepository.listByOrderSn(orderSn);
    }

    @Override
    public List<OrderPackageVO> getOrderPackageVOList(String orderSn) {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser != null) {
            Order order = orderRepository.findOwnerBySn(orderSn).orElse(null);
            if (order != null) {
                if (UserEnums.MEMBER.equals(currentUser.getRole())
                        && !currentUser.getId().equals(order.getMemberId())) {
                    throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
                }
                if (UserEnums.STORE.equals(currentUser.getRole())
                        && !currentUser.getStoreId().equals(order.getStoreId())) {
                    throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
                }
            }
        }
        List<OrderPackage> orderPackages = this.orderPackageList(orderSn);
        if (orderPackages == null || orderPackages.isEmpty()) {
            return Collections.emptyList();
        }
        List<OrderPackageVO> orderPackageVOS = new ArrayList<>();
        orderPackages.forEach(orderPackage -> {
            OrderPackageVO orderPackageVO = new OrderPackageVO(orderPackage);
            List<OrderPackageItem> orderPackageItemList =
                    orderpackageItemService.getOrderPackageItemListByPno(orderPackage.getPackageNo());
            orderPackageVO.setOrderPackageItemList(orderPackageItemList);
            if (Boolean.TRUE.equals(orderPackageVO.getLogisticsRequired())
                    && Strings.isNotBlank(orderPackage.getLogisticsCode())
                    && Strings.isNotBlank(orderPackage.getLogisticsNo())
                    && Strings.isNotBlank(orderPackage.getConsigneeMobile())) {
                String mobile = orderPackage.getConsigneeMobile();
                String suffix = mobile.length() >= 4 ? mobile.substring(mobile.length() - 4) : mobile;
                Traces traces = logisticsGateway.getLogisticTrack(
                        orderPackage.getLogisticsCode(), orderPackage.getLogisticsNo(), suffix);
                orderPackageVO.setTraces(traces);
            }
            orderPackageVOS.add(orderPackageVO);
        });

        return orderPackageVOS;
    }
}
