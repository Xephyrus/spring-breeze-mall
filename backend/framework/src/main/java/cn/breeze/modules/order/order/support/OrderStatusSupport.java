package cn.breeze.modules.order.order.support;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.event.TransactionCommitSendMQEvent;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.message.MessageSendCallbackBuilder;
import cn.breeze.modules.goods.entity.dto.GoodsCompleteMessage;
import cn.breeze.modules.member.entity.dto.MemberAddressDTO;
import cn.breeze.modules.order.cart.entity.enums.DeliveryMethodEnum;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dos.Receipt;
import cn.breeze.modules.order.order.entity.dto.OrderMessage;
import cn.breeze.modules.order.order.entity.enums.*;
import cn.breeze.modules.order.order.event.OrderCancelledEvent;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.repository.OrderItemRepository;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.ReceiptService;
import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import cn.breeze.modules.order.trade.service.OrderLogService;
import cn.breeze.modules.promotion.service.PickupCardOrderService;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.OrderSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.rocketmq.tags.GoodsTagsEnum;
import cn.breeze.rocketmq.tags.OrderTagsEnum;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 订单状态流转与生命周期支撑组件
 * <p>
 * 负责订单买家与系统取消、订单确认、完成收尾与商品销量上报、备注与地址修改以及状态变更消息广播。
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Slf4j
@Component
public class OrderStatusSupport {

    private static final String ORDER_SN_COLUMN = "order_sn";

    private final OrderMapper orderMapper;

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final OrderItemService orderItemService;

    private final OrderLogService orderLogService;

    private final PickupCardOrderService pickupCardOrderService;

    private final SettingService settingService;

    private final BreezeMessageTemplate breezeMessageTemplate;

    private final RocketmqCustomProperties rocketmqCustomProperties;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final ReceiptService receiptService;

    private final OrderPaymentSupport orderPaymentSupport;

    public OrderStatusSupport(
            OrderMapper orderMapper,
            OrderItemService orderItemService,
            OrderLogService orderLogService,
            PickupCardOrderService pickupCardOrderService,
            SettingService settingService,
            BreezeMessageTemplate breezeMessageTemplate,
            RocketmqCustomProperties rocketmqCustomProperties,
            ApplicationEventPublisher applicationEventPublisher,
            ReceiptService receiptService,
            OrderPaymentSupport orderPaymentSupport,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository) {
        this.orderMapper = orderMapper;
        this.orderItemService = orderItemService;
        this.orderLogService = orderLogService;
        this.pickupCardOrderService = pickupCardOrderService;
        this.settingService = settingService;
        this.breezeMessageTemplate = breezeMessageTemplate;
        this.rocketmqCustomProperties = rocketmqCustomProperties;
        this.applicationEventPublisher = applicationEventPublisher;
        this.receiptService = receiptService;
        this.orderPaymentSupport = orderPaymentSupport;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    private OrderPaymentSupport getOrderPaymentSupport() {
        return orderPaymentSupport;
    }

    /**
     * 买家或商户主动取消订单
     * <p>
     * 关键业务规则：
     * <ul>
     *     <li>未成团的拼团订单若处于待成团阶段，禁止主动取消。</li>
     *     <li>仅允许未发货、未支付、自提待提货等可取消状态进行取消。</li>
     *     <li>已支付订单触发礼品卡原路回退与渠道退款分摊，并发布 OrderCancelledEvent 事件驱动流水冲回。</li>
     * </ul>
     *
     * @param orderSn      订单编号
     * @param reason       取消原因
     * @param orderService 订单服务接口
     * @return 取消后的订单实体
     */
    public Order cancel(String orderSn, String reason, OrderService orderService) {
        Order order =
                OperationalJudgment.judgment(orderService.getBySn(orderSn), o -> o.getMemberId(), o -> o.getStoreId());
        if (OrderPromotionTypeEnum.GROUP_BUY.name().equals(order.getOrderPromotionType())
                && !Strings.equalsAny(
                        order.getOrderStatus(),
                        OrderStatusEnum.TAKE.name(),
                        OrderStatusEnum.UNDELIVERED.name(),
                        OrderStatusEnum.STAY_PICKED_UP.name())) {
            throw new ServiceException(ResultCode.ORDER_CAN_NOT_CANCEL);
        }
        if (Strings.equalsAny(
                order.getOrderStatus(),
                OrderStatusEnum.UNDELIVERED.name(),
                OrderStatusEnum.UNPAID.name(),
                OrderStatusEnum.STAY_PICKED_UP.name(),
                OrderStatusEnum.PAID.name(),
                OrderStatusEnum.TAKE.name())) {

            // 已发生售后的订单不允许整单取消：剩余商品应走售后申请，
            // 否则取消会把明细 refund_price 覆盖成全额，与已发生的部分退款冲突（重复退款）。
            assertNoAfterSale(orderSn);

            // CAS 更新：只有订单状态仍是刚才读到的那个才允许取消。
            // 不加这个条件的话，并发两次取消（或取消撞上支付回调）会双双通过状态检查，
            // 结果是重复退款 + 重复还库存（OrderCancelledEvent 会被发两次）。
            boolean cancelled = orderRepository.cancelWithReason(orderSn, List.of(order.getOrderStatus()), reason) > 0;
            if (!cancelled) {
                log.warn("订单[{}]取消失败：状态已被并发修改，当前读取状态={}", orderSn, order.getOrderStatus());
                throw new ServiceException(ResultCode.ORDER_CAN_NOT_CANCEL);
            }
            order.setOrderStatus(OrderStatusEnum.CANCELLED.name());
            order.setCancelReason(reason);

            boolean isPaid = PayStatusEnum.PAID.name().equals(order.getPayStatus());
            boolean isPickupOrder = pickupCardOrderService.isPickupOrder(order.getSn());
            boolean needMarkRefund = isPaid && !isPickupOrder;
            orderItemRepository.closeItemsOnCancel(
                    orderSn,
                    needMarkRefund,
                    RefundStatusEnum.ALL_REFUND.name(),
                    OrderItemAfterSaleStatusEnum.EXPIRED.name(),
                    OrderComplaintStatusEnum.EXPIRED.name());

            getOrderPaymentSupport().refundCanceledOrderBySplit(order, reason);
            if (isPaid || isPickupOrder) {
                applicationEventPublisher.publishEvent(new OrderCancelledEvent(this, order, reason));
            }
            orderStatusMessage(order, orderService);
            return order;
        } else {
            throw new ServiceException(ResultCode.ORDER_CAN_NOT_CANCEL);
        }
    }

    /**
     * 系统自动取消订单（超时关单、拼团失败自动关单等）
     *
     * @param orderSn      订单编号
     * @param reason       取消原因
     * @param refundMoney  是否退款
     */
    public void systemCancel(String orderSn, String reason, Boolean refundMoney) {
        Order order = orderRepository.findBySn(orderSn).orElse(null);
        if (order == null) {
            log.warn("系统自动关单失败，订单[{}]不存在", orderSn);
            return;
        }
        if (OrderStatusEnum.CANCELLED.name().equals(order.getOrderStatus())) {
            log.info("系统自动关单[{}]已处于取消状态，跳过", orderSn);
            return;
        }

        if (Boolean.FALSE.equals(refundMoney)) {
            if (!OrderStatusEnum.UNPAID.name().equals(order.getOrderStatus())) {
                log.warn("系统自动关单拒绝：订单[{}]非待支付状态，拒绝执行不退款关单，当前状态：{}", orderSn, order.getOrderStatus());
                return;
            }
            int updated = orderRepository.cancelWithReason(orderSn, List.of(OrderStatusEnum.UNPAID.name()), reason);
            if (updated == 0) {
                log.warn("系统自动关单冲突：订单[{}]状态已被改变，取消终止", orderSn);
                return;
            }
        } else {
            if (OrderStatusEnum.COMPLETED.name().equals(order.getOrderStatus())) {
                log.warn("系统自动关单拒绝：订单[{}]已完成，禁止系统取消", orderSn);
                return;
            }
            if (hasAfterSale(orderSn)) {
                log.warn("系统自动关单拒绝：订单[{}]已发生售后，禁止整单取消（剩余商品应走售后）", orderSn);
                return;
            }
            int updated = orderRepository.cancelWithReason(
                    orderSn,
                    Arrays.asList(
                            OrderStatusEnum.UNPAID.name(),
                            OrderStatusEnum.PAID.name(),
                            OrderStatusEnum.UNDELIVERED.name(),
                            OrderStatusEnum.STAY_PICKED_UP.name()),
                    reason);
            if (updated == 0) {
                log.warn("系统自动关单冲突：订单[{}]状态已被改变，取消终止", orderSn);
                return;
            }
        }

        order.setOrderStatus(OrderStatusEnum.CANCELLED.name());
        order.setCancelReason(reason);
        boolean isPaid = PayStatusEnum.PAID.name().equals(order.getPayStatus());
        boolean isPickupOrder = pickupCardOrderService.isPickupOrder(order.getSn());
        boolean needMarkRefund = isPaid && !isPickupOrder;
        orderItemRepository.closeItemsOnCancel(
                orderSn,
                needMarkRefund,
                RefundStatusEnum.ALL_REFUND.name(),
                OrderItemAfterSaleStatusEnum.EXPIRED.name(),
                OrderComplaintStatusEnum.EXPIRED.name());

        if (Boolean.TRUE.equals(refundMoney)
                || !PayStatusEnum.PAID.name().equals(order.getPayStatus())
                || pickupCardOrderService.isPickupOrder(order.getSn())) {
            getOrderPaymentSupport().refundCanceledOrderBySplit(order, reason);
        }
        if (PayStatusEnum.PAID.name().equals(order.getPayStatus())
                || pickupCardOrderService.isPickupOrder(order.getSn())) {
            applicationEventPublisher.publishEvent(new OrderCancelledEvent(this, order, reason));
        }
        OrderMessage message = new OrderMessage();
        message.setOrderSn(orderSn);
        message.setNewStatus(OrderStatusEnum.CANCELLED);
        sendUpdateStatusMessage(message);
    }

    /**
     * 普通实物订单确认
     *
     * @param orderSn      订单编号
     * @param orderService 订单服务接口
     */
    /**
     * 断言订单尚未发生售后。
     *
     * <p>「整单取消」与「售后」是互斥的两条路：订单一旦有售后（申请中、部分退款、已退完），
     * 取消会把明细的已退金额覆盖成全额（见 {@code closeItemsOnCancel}），
     * 与已经打出去的部分退款叠加就是重复退款。剩余商品应再次发起售后，而不是取消整单。
     *
     * @param orderSn 订单编号
     */
    private void assertNoAfterSale(String orderSn) {
        if (hasAfterSale(orderSn)) {
            throw new ServiceException(ResultCode.ORDER_AFTER_SALE_CANNOT_CANCEL);
        }
    }

    /**
     * 订单是否发生过售后。
     *
     * <p>判定口径：已占位退货件数、退款状态非「未退款」、售后状态非「未申请/已过期」三者任一成立。
     *
     * @param orderSn 订单编号
     * @return 是否发生过售后
     */
    private boolean hasAfterSale(String orderSn) {
        List<OrderItem> items = orderItemRepository.listByOrderSn(orderSn);
        if (items == null || items.isEmpty()) {
            return false;
        }
        for (OrderItem item : items) {
            if (item.getReturnGoodsNumber() != null && item.getReturnGoodsNumber() > 0) {
                return true;
            }
            if (item.getIsRefund() != null && !RefundStatusEnum.NO_REFUND.name().equals(item.getIsRefund())) {
                return true;
            }
            String afterSaleStatus = item.getAfterSaleStatus();
            if (afterSaleStatus != null
                    && !OrderItemAfterSaleStatusEnum.NOT_APPLIED.name().equals(afterSaleStatus)
                    && !OrderItemAfterSaleStatusEnum.EXPIRED.name().equals(afterSaleStatus)) {
                return true;
            }
        }
        return false;
    }

    public void normalOrderConfirm(String orderSn, OrderService orderService) {
        OrderStatusEnum orderStatusEnum = null;
        Order order = orderService.getBySn(orderSn);
        if (order == null) {
            log.warn("订单[{}]确认失败：订单不存在", orderSn);
            return;
        }
        if (DeliveryMethodEnum.SELF_PICK_UP.name().equals(order.getDeliveryMethod())) {
            orderStatusEnum = OrderStatusEnum.STAY_PICKED_UP;
        } else if (DeliveryMethodEnum.LOGISTICS.name().equals(order.getDeliveryMethod())) {
            orderStatusEnum = OrderStatusEnum.UNDELIVERED;
        }
        if (orderStatusEnum == null) {
            log.warn("订单[{}]确认失败：未知配送方式 {}", orderSn, order.getDeliveryMethod());
            return;
        }
        // 只允许 PAID → 待发货/待自提：拼团成团可能被多个支付回调同时触发，
        // 没有条件更新会把订单从后续状态（已发货/已取消）改回未发货，并重复发状态消息
        boolean updated =
                orderRepository.transitionStatus(orderSn, List.of(OrderStatusEnum.PAID.name()), orderStatusEnum.name())
                        > 0;
        if (!updated) {
            log.info("订单[{}]确认跳过：当前状态不是已支付，状态={}", orderSn, order.getOrderStatus());
            return;
        }
        OrderMessage orderMessage = new OrderMessage();
        orderMessage.setNewStatus(orderStatusEnum);
        orderMessage.setOrderSn(orderSn);
        orderService.sendUpdateStatusMessage(orderMessage);
    }

    /**
     * 虚拟商品订单确认
     *
     * @param orderSn      订单编号
     * @param orderService 订单服务接口
     */
    public void virtualOrderConfirm(String orderSn, OrderService orderService) {
        Order order = orderService.getBySn(orderSn);
        if (order == null || !OrderTypeEnum.VIRTUAL.name().equals(order.getOrderType())) {
            return;
        }
        boolean updated = orderRepository.transitionStatusIfType(
                        orderSn,
                        OrderTypeEnum.VIRTUAL.name(),
                        List.of(OrderStatusEnum.PAID.name()),
                        OrderStatusEnum.TAKE.name())
                > 0;
        if (!updated) {
            return;
        }
        OrderMessage orderMessage = new OrderMessage();
        orderMessage.setNewStatus(OrderStatusEnum.TAKE);
        orderMessage.setOrderSn(orderSn);
        orderService.sendUpdateStatusMessage(orderMessage);
    }

    /**
     * 订单完成收尾与销量上报
     *
     * @param order        订单实体
     * @param orderSn      订单编号
     */
    public void complete(Order order, String orderSn) {
        // 状态守卫：只允许「已发货 / 待核验 / 待自提」三种完成前的状态。
        // 原来的 notIn(CANCELLED, COMPLETED) 太松——UNPAID 订单也能被改成 COMPLETED，
        // 只要上游校验漏一次（定时任务、外部补单、已删除的核销重载）就会写出一张没付钱却已完成的订单。
        // 影响行数为 0 说明状态已被并发改写或本来就不合法：保持幂等（不抛错），但日志要能看出原因。
        int completed = orderRepository.complete(
                orderSn,
                List.of(
                        OrderStatusEnum.DELIVERED.name(),
                        OrderStatusEnum.TAKE.name(),
                        OrderStatusEnum.STAY_PICKED_UP.name()),
                new Date());
        if (completed == 0) {
            log.warn("订单[{}]完成跳过：当前状态不是已发货/待核验/待自提，状态={}", orderSn, order.getOrderStatus());
            return;
        }
        orderItemRepository.updateCommentStatusByOrderSn(orderSn, CommentStatusEnum.UNFINISHED.name());

        updateOrderComplainStatus(orderSn);

        OrderMessage orderMessage = new OrderMessage();
        orderMessage.setNewStatus(OrderStatusEnum.COMPLETED);
        orderMessage.setOrderSn(order.getSn());
        sendUpdateStatusMessage(orderMessage);

        List<OrderItem> orderItems = orderItemService.getByOrderSn(orderSn);
        List<GoodsCompleteMessage> goodsCompleteMessageList = new ArrayList<>();
        for (OrderItem orderItem : orderItems) {
            GoodsCompleteMessage goodsCompleteMessage = new GoodsCompleteMessage();
            goodsCompleteMessage.setGoodsId(orderItem.getGoodsId());
            goodsCompleteMessage.setSkuId(orderItem.getSkuId());
            goodsCompleteMessage.setBuyNum(orderItem.getNum());
            goodsCompleteMessage.setMemberId(order.getMemberId());
            goodsCompleteMessageList.add(goodsCompleteMessage);
        }
        if (!goodsCompleteMessageList.isEmpty()) {
            String destination =
                    rocketmqCustomProperties.getGoodsTopic() + ":" + GoodsTagsEnum.BUY_GOODS_COMPLETE.name();
            breezeMessageTemplate.asyncSend(
                    destination,
                    JsonUtil.toJson(goodsCompleteMessageList),
                    MessageSendCallbackBuilder.commonCallback());
        }
    }

    /**
     * 发送订单状态变更 MQ 广播消息
     *
     * @param order        订单实体
     * @param orderService 订单服务接口
     */
    public void orderStatusMessage(Order order, OrderService orderService) {
        OrderMessage orderMessage = new OrderMessage();
        orderMessage.setOrderSn(order.getSn());
        orderMessage.setNewStatus(OrderStatusEnum.valueOf(order.getOrderStatus()));
        orderService.sendUpdateStatusMessage(orderMessage);
    }

    /**
     * 发送事务提交后订单状态变更 MQ 消息
     *
     * @param orderMessage 订单变更消息
     */
    public void sendUpdateStatusMessage(OrderMessage orderMessage) {
        applicationEventPublisher.publishEvent(new TransactionCommitSendMQEvent(
                "发送订单状态变更MQ消息",
                rocketmqCustomProperties.getOrderTopic(),
                OrderTagsEnum.STATUS_CHANGE.name(),
                JsonUtil.toJson(orderMessage)));
    }

    /**
     * 逻辑删除订单及其关联订单项
     *
     * @param sn           订单编号
     * @param orderService 订单服务接口
     */
    public void deleteOrder(String sn, OrderService orderService) {
        Order order = orderService.getBySn(sn);
        if (order == null) {
            log.error("编号为" + sn + "的订单不存在！");
            throw new ServiceException();
        }
        orderRepository.markDeletedBySn(sn);
        orderItemRepository.markDeletedByOrderSn(sn);
    }

    /**
     * 开具发票
     *
     * @param sn 订单编号
     * @return 是否成功
     */
    public Boolean invoice(String sn) {
        Receipt receipt = receiptService.getByOrderSn(sn);
        if (receipt != null) {
            receipt.setReceiptStatus(1);
            return receiptService.updateById(receipt);
        }
        throw new ServiceException(ResultCode.USER_RECEIPT_NOT_EXIST);
    }

    /**
     * 更新商家备注
     *
     * @param orderSn      订单编号
     * @param sellerRemark 商家备注
     * @param orderService 订单服务接口
     * @return 更新后的订单实体
     */
    public Order updateSellerRemark(String orderSn, String sellerRemark, OrderService orderService) {
        Order order =
                OperationalJudgment.judgment(orderService.getBySn(orderSn), o -> o.getMemberId(), o -> o.getStoreId());
        order.setSellerRemark(sellerRemark);
        orderService.updateById(order);
        return order;
    }

    /**
     * 修改订单收货人信息
     *
     * @param orderSn          订单编号
     * @param memberAddressDTO 收货地址传输对象
     * @param orderService     订单服务接口
     * @return 更新后的订单实体
     */
    public Order updateConsignee(String orderSn, MemberAddressDTO memberAddressDTO, OrderService orderService) {
        Order order =
                OperationalJudgment.judgment(orderService.getBySn(orderSn), o -> o.getMemberId(), o -> o.getStoreId());
        String message = "订单[" + orderSn + "]收货地址修改，由[" + order.getConsigneeDetail() + "]修改为["
                + memberAddressDTO.getConsigneeDetail() + "]";
        OrderConvertMapper.INSTANCE.applyMemberAddress(memberAddressDTO, order);
        orderService.updateById(order);

        OrderLog orderLog = new OrderLog(
                orderSn,
                UserContext.getCurrentUser().getId(),
                UserContext.getCurrentUser().getRole().getRole(),
                UserContext.getCurrentUser().getUsername(),
                message);
        orderLogService.save(orderLog);
        return order;
    }

    /**
     * 根据系统配置判定是否自动关闭投诉状态
     *
     * @param orderSn 订单编号
     */
    public void updateOrderComplainStatus(String orderSn) {
        Setting setting = settingService.get(SettingEnum.ORDER_SETTING.name());
        if (setting == null || Strings.isBlank(setting.getSettingValue())) {
            return;
        }
        OrderSetting orderSetting = JsonUtil.parseObject(setting.getSettingValue(), OrderSetting.class);
        if (orderSetting == null || orderSetting.getCloseComplaint() > 0) {
            return;
        }
        orderItemRepository.updateComplainStatusByOrderSn(orderSn, OrderComplaintStatusEnum.EXPIRED.name());
    }
}
