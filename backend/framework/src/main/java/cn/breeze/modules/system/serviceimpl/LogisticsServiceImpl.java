package cn.breeze.modules.system.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.utils.SettingValues;
import cn.breeze.modules.logistics.LogisticsPluginFactory;
import cn.breeze.modules.logistics.entity.dto.LabelOrderDTO;
import cn.breeze.modules.logistics.entity.enums.LogisticsEnum;
import cn.breeze.modules.member.service.StoreLogisticsService;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.DeliverStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.store.entity.dos.StoreLogistics;
import cn.breeze.modules.store.entity.dto.StoreDeliverGoodsAddressDTO;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.breeze.modules.system.entity.dos.Logistics;
import cn.breeze.modules.system.entity.dto.LogisticsSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.entity.vo.Traces;
import cn.breeze.modules.system.repository.SystemSettingRepository;
import cn.breeze.modules.system.service.LogisticsService;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.system.support.LogisticsGatewaySupport;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 物流公司业务层实现
 * 轨迹与寄件调用复用独立网关，订单履约不反向依赖本服务，发货协作保持正常服务注入。
 *
 * @author Chopper
 * @since 2020/11/17 8:02 下午
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogisticsServiceImpl implements LogisticsService {
    private final LogisticsPluginFactory logisticsPluginFactory;
    private final OrderService orderService;

    private final LogisticsGatewaySupport logisticsGateway;
    private final OrderItemService orderItemService;
    private final StoreLogisticsService storeLogisticsService;
    private final StoreDetailService storeDetailService;

    private final SettingService settingService;

    private final SystemSettingRepository systemSettingRepository;

    @Override
    public boolean save(Logistics logistics) {
        return systemSettingRepository.insertLogistics(logistics);
    }

    @Override
    public Logistics getById(String id) {
        return systemSettingRepository.findLogisticsById(id).orElse(null);
    }

    @Override
    public boolean updateById(Logistics logistics) {
        return systemSettingRepository.updateLogistics(logistics);
    }

    @Override
    public boolean removeById(String id) {
        return systemSettingRepository.deleteLogisticsById(id);
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Logistics> page(
            com.baomidou.mybatisplus.core.metadata.IPage<Logistics> page) {
        return systemSettingRepository.pageLogistics(page);
    }

    @Override
    public Traces getLogisticTrack(String logisticsId, String logisticsNo, String phone) {
        return logisticsGateway.getLogisticTrack(logisticsId, logisticsNo, phone);
    }

    @Override
    public Traces getLogisticMapTrack(String logisticsId, String logisticsNo, String phone, String from, String to) {
        return logisticsGateway.getLogisticMapTrack(logisticsId, logisticsNo, phone, from, to);
    }

    @Override
    public Map<String, Object> labelOrder(String orderSn, String logisticsId) {
        // 获取设置
        LogisticsSetting logisticsSetting = this.getLogisticsSetting();
        // 获取订单及子订单
        Order order = null;
        if (orderService != null) {
            order = OperationalJudgment.judgment(
                    orderService.getBySn(orderSn), o -> o.getMemberId(), o -> o.getStoreId());
        }
        if (order == null) {
            throw new ServiceException(ResultCode.ORDER_NOT_EXIST);
        }
        if ((LogisticsEnum.SHUNFENG.name().equals(logisticsSetting.getType())
                        && order.getDeliverStatus().equals(DeliverStatusEnum.DELIVERED.name())
                        && order.getOrderStatus().equals(OrderStatusEnum.DELIVERED.name()))
                || (order.getDeliverStatus().equals(DeliverStatusEnum.UNDELIVERED.name())
                        && order.getOrderStatus().equals(OrderStatusEnum.UNDELIVERED.name()))) {
            // 订单货物
            List<OrderItem> orderItems = orderItemService.getByOrderSn(orderSn);
            // 获取对应物流
            Logistics logistics;

            if (LogisticsEnum.SHUNFENG.name().equals(logisticsSetting.getType())) {
                logistics = systemSettingRepository.findLogisticsByCode("SF").orElse(null);
            } else {
                logistics = getById(logisticsId);
            }
            // 店铺-物流公司设置
            StoreLogistics storeLogistics = systemSettingRepository
                    .findStoreLogistics(logistics.getId(), order.getStoreId())
                    .orElse(null);
            // 获取店家信息
            StoreDeliverGoodsAddressDTO storeDeliverGoodsAddressDTO =
                    storeDetailService.getStoreDeliverGoodsAddressDto(order.getStoreId());

            LabelOrderDTO labelOrderDTO = new LabelOrderDTO();
            labelOrderDTO.setOrder(order);
            labelOrderDTO.setOrderItems(orderItems);
            labelOrderDTO.setLogistics(logistics);
            labelOrderDTO.setStoreLogistics(storeLogistics);
            labelOrderDTO.setStoreDeliverGoodsAddressDTO(storeDeliverGoodsAddressDTO);
            // 触发电子面单
            Map<String, Object> result = logisticsPluginFactory.filePlugin().labelOrder(labelOrderDTO);
            if (result != null && result.get("logisticCode") != null && orderService != null) {
                orderService.delivery(orderSn, result.get("logisticCode").toString(), logistics.getId());
            }
            return result;
        } else {
            throw new ServiceException(ResultCode.ORDER_LABEL_ORDER_ERROR);
        }
    }

    @Override
    public String sfCreateOrder(OrderDetailVO orderDetailVO) {
        return logisticsGateway.sfCreateOrder(orderDetailVO);
    }

    @Override
    public List<Logistics> getOpenLogistics() {
        return systemSettingRepository.listEnabledLogistics(SwitchEnum.OPEN.name());
    }

    @Override
    public LogisticsSetting getLogisticsSetting() {
        return SettingValues.require(settingService, SettingEnum.LOGISTICS_SETTING, LogisticsSetting.class);
    }
}
