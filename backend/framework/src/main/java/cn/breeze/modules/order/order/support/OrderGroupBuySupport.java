package cn.breeze.modules.order.order.support;

import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.OrderPromotionTypeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.serviceimpl.ECouponFulfillmentService;
import cn.breeze.modules.promotion.entity.dos.GroupBuy;
import cn.breeze.modules.promotion.mapper.GroupBuyMapper;
import cn.breeze.trigger.enums.DelayTypeEnums;
import cn.breeze.trigger.interfaces.TimeTrigger;
import cn.breeze.trigger.message.GroupBuyOrderMessage;
import cn.breeze.trigger.model.TimeExecuteConstant;
import cn.breeze.trigger.model.TimeTriggerMsg;
import cn.breeze.trigger.util.DelayQueueTools;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

/**
 * 拼团订单生命周期流转支撑组件
 * <p>
 * 负责拼团成团聚合判定、模拟成团（虚拟成团补单）、开团24小时延迟任务调度、拼团成功订单状态批量流转，以及拼团超时失败退款兜底。
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Slf4j
@Component
public class OrderGroupBuySupport {

    private final GroupBuyMapper groupBuyMapper;
    private final TimeTrigger timeTrigger;
    private final RocketmqCustomProperties rocketmqCustomProperties;
    private final ECouponFulfillmentService eCouponFulfillmentService;
    private final ECouponOrderLifecycleSupport eCouponOrderLifecycleSupport;
    private final OrderStatusSupport orderStatusSupport;

    /**
     * 虚拟成团的一次性标记：活动结束的延时消息可能被重复投递，
     * 重复执行会重复补「匿名占位订单」并把订单状态再推进一次。
     */
    private final RedissonClient redisson;

    private final OrderRepository orderRepository;

    /**
     * 按主键查询拼团配置，统一通过必需的Mapper读取，避免Service与Mapper备用路径。
     *
     * @param groupBuyId 拼团活动ID
     * @return 拼团配置，不存在时为null
     */
    private GroupBuy getGroupBuyById(String groupBuyId) {
        return groupBuyMapper.selectById(groupBuyId);
    }

    /**
     * 注入必需的拼团存储、调度及订单协作组件，卡券履约不经过完整卡密服务。
     *
     * @param groupBuyMapper 拼团配置Mapper
     * @param timeTrigger 延时任务调度器
     * @param rocketmqCustomProperties 消息主题配置
     * @param eCouponFulfillmentService 电子卡券履约编排服务
     * @param eCouponOrderLifecycleSupport 电子卡券订单生命周期组件
     * @param orderStatusSupport 订单状态流转支持类
     */
    public OrderGroupBuySupport(
            GroupBuyMapper groupBuyMapper,
            TimeTrigger timeTrigger,
            RocketmqCustomProperties rocketmqCustomProperties,
            ECouponFulfillmentService eCouponFulfillmentService,
            ECouponOrderLifecycleSupport eCouponOrderLifecycleSupport,
            OrderStatusSupport orderStatusSupport,
            RedissonClient redisson,
            OrderRepository orderRepository) {
        this.groupBuyMapper = groupBuyMapper;
        this.timeTrigger = timeTrigger;
        this.rocketmqCustomProperties = rocketmqCustomProperties;
        this.eCouponFulfillmentService = eCouponFulfillmentService;
        this.eCouponOrderLifecycleSupport = eCouponOrderLifecycleSupport;
        this.orderStatusSupport = orderStatusSupport;
        this.redisson = redisson;
        this.orderRepository = orderRepository;
    }

    /**
     * 获取拼团关联的同组已支付订单列表
     *
     * @param groupBuyId     拼团活动ID
     * @param parentOrderSn 拼团父单编号
     * @param orderService  订单服务接口
     * @return 关联的已支付订单列表
     */
    public List<Order> getGroupBuyOrder(String groupBuyId, String parentOrderSn, OrderService orderService) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(Order::getPromotionId, groupBuyId)
                .eq(Order::getOrderPromotionType, OrderPromotionTypeEnum.GROUP_BUY.name())
                .eq(Order::getPayStatus, PayStatusEnum.PAID.name());
        queryWrapper.and(i -> i.eq(Order::getSn, parentOrderSn).or(j -> j.eq(Order::getParentOrderSn, parentOrderSn)));
        queryWrapper.ne(Order::getOrderStatus, OrderStatusEnum.CANCELLED.name());
        return orderService.list(queryWrapper);
    }

    /**
     * 聚合判定拼团订单状态（根据是否开启虚拟成团自动流转成功或失败）
     *
     * @param groupBuyId     拼团活动ID
     * @param parentOrderSn 拼团父单编号
     * @param orderService  订单服务接口
     */
    public void agglomerateGroupBuyOrder(String groupBuyId, String parentOrderSn, OrderService orderService) {
        GroupBuy groupBuy = getGroupBuyById(groupBuyId);
        List<Order> list = getGroupBuyOrder(groupBuyId, parentOrderSn, orderService);
        if (Boolean.TRUE.equals(groupBuy.getFictitious()) && groupBuy.getRequiredNum() > list.size()) {
            groupBuyOrderSuccess(list, orderService);
        } else if (Boolean.FALSE.equals(groupBuy.getFictitious()) && groupBuy.getRequiredNum() > list.size()) {
            groupBuyOrderFailed(parentOrderSn, orderService);
        }
    }

    /**
     * 校验开团或参团订单状态，判定是否满足成团人数或需要设定延时任务
     *
     * @param groupBuyId     拼团活动ID
     * @param parentOrderSn 拼团父单编号
     * @param orderService  订单服务接口
     */
    public void checkGroupBuyOrder(String groupBuyId, String parentOrderSn, OrderService orderService) {
        GroupBuy groupBuy = getGroupBuyById(groupBuyId);
        List<Order> list = getGroupBuyOrder(groupBuyId, parentOrderSn, orderService);
        int count = list.size();
        if (count == 1) {
            GroupBuyOrderMessage groupBuyOrderMessage = new GroupBuyOrderMessage();
            long startTime = DateUtil.offsetHour(new Date(), 24).getTime();
            if (DateUtil.compare(DateUtil.offsetHour(groupBuy.getStartTime(), 24), groupBuy.getEndTime()) > 0) {
                startTime = groupBuy.getEndTime().getTime();
            }
            groupBuyOrderMessage.setOrderSn(parentOrderSn);
            groupBuyOrderMessage.setGroupBuyId(groupBuyId);
            TimeTriggerMsg timeTriggerMsg = new TimeTriggerMsg(
                    TimeExecuteConstant.PROMOTION_EXECUTOR,
                    startTime,
                    groupBuyOrderMessage,
                    DelayQueueTools.wrapperUniqueKey(DelayTypeEnums.GROUP_BUY_ORDER, (groupBuyId + parentOrderSn)),
                    rocketmqCustomProperties.getPromotionTopic());

            this.timeTrigger.addDelay(timeTriggerMsg);
        }
        if (groupBuy.getRequiredNum() <= count) {
            groupBuyOrderSuccess(list, orderService);
        }
    }

    /**
     * 拼团成功批量流转订单状态
     *
     * @param orderList    待处理成团订单列表
     * @param orderService 订单服务接口
     */
    public void groupBuyOrderSuccess(List<Order> orderList, OrderService orderService) {
        for (Order order : orderList) {
            if (OrderTypeEnum.VIRTUAL.name().equals(order.getOrderType())) {
                orderStatusSupport.virtualOrderConfirm(order.getSn(), orderService);
            } else if (OrderTypeEnum.NORMAL.name().equals(order.getOrderType())) {
                orderStatusSupport.normalOrderConfirm(order.getSn(), orderService);
            } else if (OrderTypeEnum.E_COUPON.name().equals(order.getOrderType())) {
                eCouponFulfillmentService.confirmReservationAndComplete(order.getSn());
            }
        }
    }

    /**
     * 拼团失败超时关单与退款处理
     *
     * @param parentOrderSn 拼团父单编号
     * @param orderService  订单服务接口
     */
    public void groupBuyOrderFailed(String parentOrderSn, OrderService orderService) {
        List<Order> list = orderService.list(new LambdaQueryWrapper<Order>()
                .eq(Order::getParentOrderSn, parentOrderSn)
                .or()
                .eq(Order::getSn, parentOrderSn));
        for (Order order : list) {
            try {
                if (OrderTypeEnum.E_COUPON.name().equals(order.getOrderType())) {
                    eCouponFulfillmentService.releaseReservation(order.getSn());
                    eCouponOrderLifecycleSupport.cancel(order.getSn(), "拼团人数不足，拼团失败！", true);
                } else {
                    orderService.systemCancel(order.getSn(), "拼团人数不足，拼团失败！", true);
                }
            } catch (Exception e) {
                log.error("拼团订单取消失败", e);
            }
        }
    }

    /**
     * 检查并执行虚拟成团补单流程
     *
     * @param groupBuyId    拼团活动ID
     * @param requiredNum  成团人数
     * @param fictitious   是否开启虚拟成团
     * @param orderService 订单服务接口
     * @return 是否成功触发成团处理
     */
    public boolean checkFictitiousOrder(
            String groupBuyId, Integer requiredNum, Boolean fictitious, OrderService orderService) {
        // 活动结束的延时消息会被重复投递：没有这个一次性标记，
        // 第二次执行会再补一批「匿名占位订单」（它们带删除标记，查不出来），
        // 并把已推进的订单状态再改一遍、重复发状态消息。
        RBucket<String> finished = redisson.getBucket("groupbuy:fictitious:" + groupBuyId);
        if (!finished.setIfAbsent("1", Duration.ofDays(7))) {
            log.info("拼团活动[{}]的结束处理已执行过，跳过", groupBuyId);
            return true;
        }
        try {
            List<Order> list = orderService.queryListByPromotion(groupBuyId);
            Map<String, List<Order>> map = list.stream().collect(Collectors.groupingBy(Order::getParentOrderSn));
            for (Map.Entry<String, List<Order>> entry : map.entrySet()) {
                if (Boolean.TRUE.equals(fictitious)) {
                    fictitiousGroupBuy(entry, requiredNum, orderService);
                } else {
                    for (Order order : entry.getValue()) {
                        if (OrderTypeEnum.E_COUPON.name().equals(order.getOrderType())) {
                            eCouponFulfillmentService.releaseReservation(order.getSn());
                            eCouponOrderLifecycleSupport.cancel(order.getSn(), "拼团人数不足，拼团失败！", true);
                        } else {
                            orderService.systemCancel(order.getSn(), "拼团人数不足，拼团失败！", true);
                        }
                    }
                }
            }
            return true;
        } catch (RuntimeException e) {
            // 处理失败要允许重试
            finished.delete();
            throw e;
        }
    }

    /**
     * 执行虚拟成团补单与自动推进
     *
     * @param entry        拼团组与订单列表映射
     * @param requiredNum  所需人数
     * @param orderService 订单服务接口
     */
    public void fictitiousGroupBuy(
            Map.Entry<String, List<Order>> entry, Integer requiredNum, OrderService orderService) {
        Map<String, List<Order>> listMap =
                entry.getValue().stream().collect(Collectors.groupingBy(Order::getPayStatus));
        List<Order> unpaidOrders = listMap.get(PayStatusEnum.UNPAID.name());
        if (unpaidOrders != null && !unpaidOrders.isEmpty()) {
            for (Order unpaidOrder : unpaidOrders) {
                orderService.systemCancel(unpaidOrder.getSn(), "拼团活动结束未付款，系统自动取消！", false);
            }
        }
        List<Order> paidOrders = listMap.get(PayStatusEnum.PAID.name());
        if (paidOrders != null && !paidOrders.isEmpty()) {
            int waitNum = requiredNum - paidOrders.size();
            for (int i = 0; i < waitNum; i++) {
                Order order = new Order();
                OrderConvertMapper.INSTANCE.copyOrderOverwrite(paidOrders.get(0), order);
                order.setSn(SnowFlake.createStr("G"));
                order.setParentOrderSn(paidOrders.get(0).getParentOrderSn());
                order.setMemberId("-1");
                order.setMemberName("匿名人员");
                order.setDeleteFlag(true);
                orderService.save(order);
                paidOrders.add(order);
            }
            for (Order paidOrder : paidOrders) {
                if (!Strings.equalsAny(
                        paidOrder.getOrderStatus(),
                        OrderStatusEnum.COMPLETED.name(),
                        OrderStatusEnum.DELIVERED.name(),
                        OrderStatusEnum.TAKE.name(),
                        OrderStatusEnum.STAY_PICKED_UP.name())) {
                    // 条件更新：状态可能已被支付回调或成团判定推进过，不能再无条件覆盖
                    OrderStatusEnum target = OrderTypeEnum.NORMAL.name().equals(paidOrder.getOrderType())
                            ? OrderStatusEnum.UNDELIVERED
                            : OrderTypeEnum.VIRTUAL.name().equals(paidOrder.getOrderType())
                                    ? OrderStatusEnum.TAKE
                                    : null;
                    if (target == null) {
                        continue;
                    }
                    boolean advanced = orderRepository.transitionStatus(
                                    paidOrder.getSn(), java.util.List.of(paidOrder.getOrderStatus()), target.name())
                            > 0;
                    if (!advanced) {
                        log.info("虚拟成团跳过订单[{}]：状态已被并发修改", paidOrder.getSn());
                        continue;
                    }
                    paidOrder.setOrderStatus(target.name());
                    orderStatusSupport.orderStatusMessage(paidOrder, orderService);
                }
            }
        }
    }
}
