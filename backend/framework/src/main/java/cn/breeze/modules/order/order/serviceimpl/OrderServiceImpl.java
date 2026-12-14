package cn.breeze.modules.order.order.serviceimpl;

import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.modules.appointment.support.AppointmentCheckoutSupport;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.goods.support.CardKeyTradeSupport;
import cn.breeze.modules.live.entity.vos.LiveRoomVO;
import cn.breeze.modules.member.entity.dto.MemberAddressDTO;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.order.aop.OrderLogPoint;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.*;
import cn.breeze.modules.order.order.entity.vo.*;
import cn.breeze.modules.order.order.mapper.TradeMapper;
import cn.breeze.modules.order.order.repository.OrderItemRepository;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.*;
import cn.breeze.modules.order.order.support.*;
import cn.breeze.modules.order.trade.service.OrderLogService;
import cn.breeze.modules.promotion.service.GiftCardCashService;
import cn.breeze.modules.promotion.service.PickupCardOrderService;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.breeze.modules.system.aspect.annotation.SystemLogPoint;
import cn.breeze.modules.system.entity.vo.Traces;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.trigger.interfaces.TimeTrigger;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

/**
 * 子订单业务实现
 * <p>
 * 提供兼容的订单业务入口，内部委托履约编排服务及各职责组件：
 * <ul>
 *     <li>{@link OrderCreateSupport}：购物车交易单落库、实物赠品随单关联与结算暂存</li>
 *     <li>{@link OrderQuerySupport}：买家/管理端订单查询、统计、详情装配与 Excel 导出</li>
 *     <li>{@link OrderDeliverySupport}：整单/拆包发货、物流跟踪与批量发货导入导出</li>
 *     <li>{@link OrderVerificationSupport}：自提与虚拟商品核销、预览与台账分页</li>
 *     <li>{@link OrderGroupBuySupport}：拼团聚合判定、模拟成团调度与成团/失败流转</li>
 *     <li>{@link OrderStatusSupport}：通用订单状态流转及状态 MQ 广播</li>
 *     <li>{@link OrderPaymentSupport}：支付记账与关单退款分摊</li>
 *     <li>{@link OrderLifecycleSupport}：通用订单完成、系统关单及对应操作日志</li>
 *     <li>{@link AppointmentCheckoutSupport}：预约支付后履约，避免依赖完整预约服务</li>
 *     <li>{@link ECouponFulfillmentService}：普通购买、满赠与拼团电子卡券的履约编排</li>
 *     <li>{@link ECouponOrderLifecycleSupport}：电子卡券完成、取消及收尾，统一记录对应操作日志</li>
 * </ul>
 *
 * @author Chopper
 * @since 2020/11/17 7:38 下午
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final ECouponFulfillmentService eCouponFulfillmentService;

    private final ECouponOrderLifecycleSupport eCouponOrderLifecycleSupport;

    private final OrderLifecycleSupport orderLifecycleSupport;

    private final AppointmentCheckoutSupport appointmentCheckoutSupport;

    private final PickupCardOrderService pickupCardOrderService;

    private final TimeTrigger timeTrigger;

    private final ReceiptService receiptService;

    private final OrderItemService orderItemService;

    private final OrderLogService orderLogService;

    private final BreezeMessageTemplate breezeMessageTemplate;

    private final RocketmqCustomProperties rocketmqCustomProperties;

    private final TradeMapper tradeMapper;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final StoreDetailService storeDetailService;

    private final OrderPackageService orderPackageService;

    private final OrderPackageItemService orderPackageItemService;

    private final SettingService settingService;

    private final GiftCardCashService giftCardCashService;

    private final GoodsSkuService goodsSkuService;

    private final OrderCreateSupport orderCreateSupport;

    private final OrderQuerySupport orderQuerySupport;

    private final OrderDeliverySupport orderDeliverySupport;

    private final OrderVerificationSupport orderVerificationSupport;

    private final OrderGroupBuySupport orderGroupBuySupport;

    private final OrderStatusSupport orderStatusSupport;

    private final OrderPaymentSupport orderPaymentSupport;

    private final OrderRepository orderRepository;

    /**
     * 仅转发给订单状态/查询支撑类做自定义 SQL，业务代码不直接拼 SQL。
     */
    private final cn.breeze.modules.order.order.mapper.OrderMapper orderMapper;

    @Override
    public java.util.List<Order> list(com.baomidou.mybatisplus.core.conditions.Wrapper<Order> wrapper) {
        return orderRepository.listMatching(wrapper);
    }

    @Override
    public boolean save(Order order) {
        return orderRepository.insert(order);
    }

    @Override
    public boolean updateById(Order order) {
        return orderRepository.updateById(order);
    }

    @Override
    public boolean saveBatch(java.util.List<Order> orders) {
        return orderRepository.saveBatch(orders);
    }

    @Override
    public int renameStore(String storeId, String storeName) {
        return orderRepository.renameStore(storeId, storeName);
    }

    @Override
    public int updateVerificationCode(String orderSn, String code) {
        return orderRepository.updateVerificationCode(orderSn, code);
    }

    @Override
    public boolean existsVerificationCode(String storeId, String code) {
        return orderRepository.existsVerificationCode(storeId, code);
    }

    private final OrderItemRepository orderItemRepository;

    public OrderPaymentSupport getOrderPaymentSupport() {
        // TODO(注入改造): 测试改成显式装配后删除这个回退
        return orderPaymentSupport != null
                ? orderPaymentSupport
                : new OrderPaymentSupport(
                        pickupCardOrderService,
                        giftCardCashService,
                        orderLogService,
                        applicationEventPublisher,
                        orderRepository);
    }

    public OrderCreateSupport getOrderCreateSupport() {
        // TODO(注入改造): 测试改成显式装配后删除这个回退
        return orderCreateSupport != null
                ? orderCreateSupport
                : new OrderCreateSupport(
                        goodsSkuService,
                        giftCardCashService,
                        orderItemService,
                        orderLogService,
                        applicationEventPublisher);
    }

    public OrderQuerySupport getOrderQuerySupport() {
        // TODO(注入改造): 测试改成显式装配后删除这个回退
        return orderQuerySupport != null
                ? orderQuerySupport
                : new OrderQuerySupport(
                        pickupCardOrderService, orderItemService, orderLogService, receiptService, tradeMapper);
    }

    /**
     * 返回必需的订单履约组件，物流依赖由组件自身正常注入，不在运行时手动装配。
     *
     * @return Spring装配的订单履约组件
     */
    public OrderDeliverySupport getOrderDeliverySupport() {
        return orderDeliverySupport;
    }

    public OrderVerificationSupport getOrderVerificationSupport() {
        return orderVerificationSupport;
    }

    /**
     * 返回必需的Spring拼团支持组件，不在业务入口手动创建实例。
     *
     * @return 拼团订单支持组件
     */
    public OrderGroupBuySupport getOrderGroupBuySupport() {
        return orderGroupBuySupport;
    }

    public OrderStatusSupport getOrderStatusSupport() {
        // TODO(注入改造): 测试改成显式装配后删除这个回退
        return orderStatusSupport != null
                ? orderStatusSupport
                : new OrderStatusSupport(
                        orderMapper,
                        orderItemService,
                        orderLogService,
                        pickupCardOrderService,
                        settingService,
                        breezeMessageTemplate,
                        rocketmqCustomProperties,
                        applicationEventPublisher,
                        receiptService,
                        getOrderPaymentSupport(),
                        orderRepository,
                        orderItemRepository);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void intoDB(TradeDTO tradeDTO) {
        getOrderCreateSupport().intoDB(tradeDTO, this);
    }

    private void appendPhysicalGiftOrderItems(List<Order> orders, TradeDTO tradeDTO, List<OrderItem> orderItems) {
        getOrderCreateSupport().appendPhysicalGiftOrderItems(orders, tradeDTO, orderItems);
    }

    @Override
    public IPage<OrderSimpleVO> queryBuyerByParams(OrderSearchParams orderSearchParams) {
        return getOrderQuerySupport().queryBuyerByParams(orderSearchParams, orderMapper);
    }

    @Override
    public IPage<OrderSimpleVO> queryManageByParams(OrderSearchParams orderSearchParams) {
        return getOrderQuerySupport().queryManageByParams(orderSearchParams, orderMapper);
    }

    @Override
    public OrderNumVO getOrderNumVO(OrderSearchParams orderSearchParams) {
        return getOrderQuerySupport().getOrderNumVO(orderSearchParams, orderMapper);
    }

    @Override
    public List<Order> queryListByParams(OrderSearchParams orderSearchParams) {
        return getOrderQuerySupport().queryListByParams(orderSearchParams, orderMapper);
    }

    @Override
    public List<Order> queryListByPromotion(
            String orderPromotionType, String payStatus, String parentOrderSn, String orderSn) {
        return getOrderQuerySupport()
                .queryListByPromotion(orderPromotionType, payStatus, parentOrderSn, orderSn, orderMapper);
    }

    @Override
    public long queryCountByPromotion(
            String orderPromotionType, String payStatus, String parentOrderSn, String orderSn) {
        return getOrderQuerySupport()
                .queryCountByPromotion(orderPromotionType, payStatus, parentOrderSn, orderSn, orderMapper);
    }

    @Override
    public List<Order> queryListByPromotion(String groupBuyId) {
        return getOrderQuerySupport().queryListByPromotion(groupBuyId, orderMapper);
    }

    @Override
    public void queryExportOrder(HttpServletResponse response, OrderSearchParams orderSearchParams) {
        getOrderQuerySupport().queryExportOrder(response, orderSearchParams, orderMapper);
    }

    @Override
    public OrderDetailVO queryDetail(String orderSn) {
        return getOrderQuerySupport().queryDetail(orderSn, this);
    }

    @Override
    @OrderLogPoint(description = "'订单['+#orderSn+']取消，原因为：'+#reason", orderSn = "#orderSn")
    @Transactional(rollbackFor = Exception.class)
    public Order cancel(String orderSn, String reason) {
        return getOrderStatusSupport().cancel(orderSn, reason, this);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void systemCancel(String orderSn, String reason, Boolean refundMoney) {
        orderLifecycleSupport.systemCancel(orderSn, reason, refundMoney);
    }

    private BigDecimal toMoney(Double value) {
        return getOrderPaymentSupport().toMoney(value);
    }

    @Override
    public Order getBySn(String orderSn) {
        return orderRepository.findBySn(orderSn).orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(String orderSn, String paymentMethod, String receivableNo) {
        this.payOrder(orderSn, paymentMethod, receivableNo, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(String orderSn, String paymentMethod, String receivableNo, Double price) {
        getOrderPaymentSupport().payOrder(orderSn, paymentMethod, receivableNo, price, this);
    }

    @Override
    public void refundDuplicatePayment(Order order, String paymentMethod, String receivableNo) {
        getOrderPaymentSupport().refundDuplicatePayment(order, paymentMethod, receivableNo);
    }

    @Override
    @OrderLogPoint(description = "'订单确认'", orderSn = "#orderSn")
    @Transactional(rollbackFor = Exception.class)
    public void afterOrderConfirm(String orderSn) {
        Order order = this.getBySn(orderSn);
        if (order == null) {
            return;
        }
        if (cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum.GROUP_BUY
                .name()
                .equals(order.getOrderPromotionType())) {
            String parentOrderSn = Strings.isEmpty(order.getParentOrderSn()) ? orderSn : order.getParentOrderSn();
            if (cn.breeze.modules.order.order.entity.enums.OrderTypeEnum.E_COUPON
                            .name()
                            .equals(order.getOrderType())
                    && CardKeyTradeSupport.isECouponFulfillmentEligible(order)) {
                eCouponFulfillmentService.reserveByOrder(orderSn);
            }
            this.checkGroupBuyOrder(order.getPromotionId(), parentOrderSn);
            return;
        }
        if (cn.breeze.modules.order.order.entity.enums.OrderTypeEnum.E_COUPON
                .name()
                .equals(order.getOrderType())) {
            if (CardKeyTradeSupport.isECouponFulfillmentEligible(order)) {
                eCouponFulfillmentService.fulfillAfterPayment(orderSn);
            }
            return;
        }
        if (cn.breeze.modules.order.order.entity.enums.OrderTypeEnum.APPOINTMENT
                .name()
                .equals(order.getOrderType())) {
            appointmentCheckoutSupport.fulfillAfterPayment(orderSn);
            return;
        }
        if (cn.breeze.modules.order.order.entity.enums.OrderTypeEnum.NORMAL
                .name()
                .equals(order.getOrderType())) {
            this.normalOrderConfirm(orderSn);
        } else if (cn.breeze.modules.order.order.entity.enums.OrderTypeEnum.VIRTUAL
                .name()
                .equals(order.getOrderType())) {
            this.virtualOrderConfirm(orderSn);
        }
    }

    @Override
    @SystemLogPoint(
            description = "修改订单",
            customerLog = "'订单[' + #orderSn + ']收货信息修改，修改为'+#memberAddressDTO.consigneeDetail")
    @Transactional(rollbackFor = Exception.class)
    public Order updateConsignee(String orderSn, MemberAddressDTO memberAddressDTO) {
        return getOrderStatusSupport().updateConsignee(orderSn, memberAddressDTO, this);
    }

    @Override
    @OrderLogPoint(description = "'订单['+#orderSn+']发货，发货单号['+#logisticsNo+']'", orderSn = "#orderSn")
    @Transactional(rollbackFor = Exception.class)
    public Order delivery(String orderSn, String logisticsNo, String logisticsId) {
        return getOrderDeliverySupport().delivery(orderSn, logisticsNo, logisticsId, this, orderMapper);
    }

    @Override
    @OrderLogPoint(description = "'订单['+#params.orderSn+']统一发货'", orderSn = "#params.orderSn")
    @Transactional(rollbackFor = Exception.class)
    public Order fulfillOrder(OrderFulfillParamsDTO params) {
        return getOrderDeliverySupport().fulfillOrder(params, this, orderMapper);
    }

    @Override
    public Order shunFengDelivery(String orderSn) {
        return getOrderDeliverySupport().shunFengDelivery(orderSn, this, orderMapper);
    }

    @Override
    public Traces getTraces(String orderSn) {
        return getOrderDeliverySupport().getTraces(orderSn, this);
    }

    @Override
    public Traces getMapTraces(String orderSn) {
        return getOrderDeliverySupport().getMapTraces(orderSn, this);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order take(String orderSn, String verificationCode) {
        return getOrderVerificationSupport().take(orderSn, verificationCode, this);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String confirmVerification(String code) {
        return getOrderVerificationSupport().confirmVerification(code, this);
    }

    @Override
    public OrderVerificationPreviewVO previewVerification(String code) {
        return getOrderVerificationSupport().previewVerification(code, this);
    }

    @Override
    public IPage<OrderVerificationRecordVO> verificationRecordPage(OrderVerificationRecordSearchParams params) {
        return getOrderVerificationSupport().verificationRecordPage(params, orderMapper);
    }

    @Override
    public Order getOrderByVerificationCode(String verificationCode) {
        return getOrderVerificationSupport().getOrderByVerificationCode(verificationCode, this);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(String orderSn) {
        orderLifecycleSupport.complete(orderSn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void systemComplete(String orderSn) {
        orderLifecycleSupport.systemComplete(orderSn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean systemCompleteECoupon(String orderSn) {
        return eCouponOrderLifecycleSupport.complete(orderSn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean systemCancelECoupon(String orderSn, String reason, Boolean refundMoney) {
        return eCouponOrderLifecycleSupport.cancel(orderSn, reason, refundMoney);
    }

    @Transactional(rollbackFor = Exception.class)
    public void complete(Order order, String orderSn) {
        getOrderStatusSupport().complete(order, orderSn);
    }

    @Override
    public List<Order> getByTradeSn(String tradeSn) {
        return getOrderQuerySupport().getByTradeSn(tradeSn, orderMapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendUpdateStatusMessage(OrderMessage orderMessage) {
        getOrderStatusSupport().sendUpdateStatusMessage(orderMessage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(String sn) {
        getOrderStatusSupport().deleteOrder(sn, this);
    }

    @Override
    public Boolean invoice(String sn) {
        return getOrderStatusSupport().invoice(sn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void agglomerateGroupBuyOrder(String groupBuyId, String parentOrderSn) {
        getOrderGroupBuySupport().agglomerateGroupBuyOrder(groupBuyId, parentOrderSn, this);
    }

    @Override
    public void getBatchDeliverList(HttpServletResponse response, List<String> logisticsName) {
        getOrderDeliverySupport().getBatchDeliverList(response, logisticsName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeliver(MultipartFile files) {
        getOrderDeliverySupport().batchDeliver(files, this, orderMapper);
    }

    @Override
    public Double getPaymentTotal(String orderSn) {
        return getOrderQuerySupport().getPaymentTotal(orderSn, this);
    }

    @Override
    public IPage<PaymentLog> queryPaymentLogs(IPage<PaymentLog> page, Wrapper<PaymentLog> queryWrapper) {
        return getOrderQuerySupport().queryPaymentLogs(page, queryWrapper, orderMapper);
    }

    @Override
    public IPage<PaymentLog> queryPaymentLogs(Order order, SearchVO searchVO, PageVO pageVO) {
        return getOrderQuerySupport().queryPaymentLogs(order, searchVO, pageVO, orderMapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkFictitiousOrder(String groupBuyId, Integer requiredNum, Boolean fictitious) {
        return getOrderGroupBuySupport().checkFictitiousOrder(groupBuyId, requiredNum, fictitious, this);
    }

    @Override
    public Order partDelivery(PartDeliveryParamsDTO partDeliveryParamsDTO) {
        return getOrderDeliverySupport().partDelivery(partDeliveryParamsDTO, this, orderMapper);
    }

    @Override
    public Order updateSellerRemark(String orderSn, String sellerRemark) {
        return getOrderStatusSupport().updateSellerRemark(orderSn, sellerRemark, this);
    }

    @Override
    public void countLiveOrderData(@RequestBody LiveRoomVO liveRoomVO) {
        getOrderQuerySupport().countLiveOrderData(liveRoomVO, this);
    }

    public void fictitiousGroupBuy(Map.Entry<String, List<Order>> entry, Integer requiredNum) {
        getOrderGroupBuySupport().fictitiousGroupBuy(entry, requiredNum, this);
    }

    public void orderStatusMessage(Order order) {
        getOrderStatusSupport().orderStatusMessage(order, this);
    }

    public void checkGroupBuyOrder(String groupBuyId, String parentOrderSn) {
        getOrderGroupBuySupport().checkGroupBuyOrder(groupBuyId, parentOrderSn, this);
    }

    @Transactional(rollbackFor = Exception.class)
    public void groupBuyOrderSuccess(List<Order> orderList) {
        getOrderGroupBuySupport().groupBuyOrderSuccess(orderList, this);
    }

    @Transactional(rollbackFor = Exception.class)
    public void normalOrderConfirm(String orderSn) {
        getOrderStatusSupport().normalOrderConfirm(orderSn, this);
    }

    @Transactional(rollbackFor = Exception.class)
    public void virtualOrderConfirm(String orderSn) {
        getOrderStatusSupport().virtualOrderConfirm(orderSn, this);
    }
}
