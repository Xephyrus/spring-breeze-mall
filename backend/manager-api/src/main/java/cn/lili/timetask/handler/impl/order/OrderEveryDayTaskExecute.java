package cn.lili.timetask.handler.impl.order;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.utils.DateUtil;
import cn.lili.common.utils.SettingValues;
import cn.lili.modules.member.entity.dto.MemberEvaluationDTO;
import cn.lili.modules.member.entity.enums.EvaluationGradeEnum;
import cn.lili.modules.member.service.MemberEvaluationService;
import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.entity.dos.OrderItem;
import cn.lili.modules.order.order.entity.dto.OrderItemOperationDTO;
import cn.lili.modules.order.order.entity.enums.CommentStatusEnum;
import cn.lili.modules.order.order.entity.enums.OrderComplaintStatusEnum;
import cn.lili.modules.order.order.entity.enums.OrderItemAfterSaleStatusEnum;
import cn.lili.modules.order.order.entity.enums.OrderStatusEnum;
import cn.lili.modules.order.order.service.OrderItemService;
import cn.lili.modules.order.order.service.OrderService;
import cn.lili.modules.order.order.service.StoreFlowService;
import cn.lili.modules.store.entity.dto.StoreSettlementDay;
import cn.lili.modules.store.service.BillService;
import cn.lili.modules.store.service.StoreDetailService;
import cn.lili.modules.system.entity.dto.OrderSetting;
import cn.lili.modules.system.entity.enums.SettingEnum;
import cn.lili.modules.system.service.SettingService;
import cn.lili.timetask.handler.EveryDayExecute;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 订单每日维护：自动收货、评价、售后关闭与最终购物积分结算，以及分账和账单处理。
 *
 * @author paulG
 * @since 2021/3/11
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEveryDayTaskExecute implements EveryDayExecute {

    private final OrderService orderService;
    private final OrderItemService orderItemService;
    private final SettingService settingService;
    private final MemberEvaluationService memberEvaluationService;
    private final StoreFlowService storeFlowService;
    private final BillService billService;
    private final StoreDetailService storeDetailService;

    /**
     * 执行每日任务
     */
    @Override
    public void execute() {

        // 订单设置
        OrderSetting orderSetting =
                SettingValues.optional(settingService, SettingEnum.ORDER_SETTING, OrderSetting.class);
        if (orderSetting == null) {
            throw new ServiceException(ResultCode.ORDER_SETTING_ERROR);
        }

        try {
            // 自动确认收货
            completedOrder(orderSetting);
        } catch (Exception e) {
            // 定时任务最难复现：日志里必须能看出是哪一项子任务失败
            log.error("每日任务-自动确认收货失败", e);
        }
        try {
            // 自动好评
            memberEvaluation(orderSetting);
        } catch (Exception e) {
            log.error("每日任务-自动好评失败", e);
        }
        try {
            // 关闭允许售后申请
            this.closeAfterSale(orderSetting);
        } catch (Exception e) {
            log.error("每日任务-关闭售后申请失败", e);
        }
        try {
            // 关闭允许投诉
            closeComplaint(orderSetting);
        } catch (Exception e) {
            log.error("每日任务-关闭投诉入口失败", e);
        }

        // 修改分账状态
        try {
            storeFlowService.updateProfitSharingStatus();
        } catch (Exception e) {
            log.error("每日任务-修改分账状态失败", e);
        }

        // 生成店铺结算单
        try {
            createBill();
        } catch (Exception e) {
            log.error("每日任务-生成店铺结算单失败", e);
        }
    }

    /**
     * 手动触发：自动确认收货
     */
    public void executeAutoComplete() {
        completedOrder(getOrderSetting());
    }

    /**
     * 手动触发：自动好评
     */
    public void executeAutoEvaluate() {
        memberEvaluation(getOrderSetting());
    }

    /**
     * 手动触发：关闭售后申请
     */
    public void executeCloseAfterSale() {
        closeAfterSale(getOrderSetting());
    }

    /**
     * 手动触发：关闭交易投诉
     */
    public void executeCloseComplaint() {
        closeComplaint(getOrderSetting());
    }

    /**
     * 手动触发：更新分账状态
     */
    public void executeProfitSharing() {
        storeFlowService.updateProfitSharingStatus();
    }

    /**
     * 手动触发：生成店铺结算单
     */
    public void executeCreateBill() {
        createBill();
    }

    /**
     * 读取订单系统配置，配置缺失时抛出异常。
     */
    private OrderSetting getOrderSetting() {
        OrderSetting orderSetting =
                SettingValues.optional(settingService, SettingEnum.ORDER_SETTING, OrderSetting.class);
        if (orderSetting == null) {
            throw new ServiceException(ResultCode.ORDER_SETTING_ERROR);
        }
        return orderSetting;
    }

    /**
     * 自动确认收获，订单完成
     *
     * @param orderSetting 订单设置
     */
    private void completedOrder(OrderSetting orderSetting) {

        // 订单自动收货时间 = 当前时间 - 自动收货时间天数
        Date receiveTime = DateUtil.offsetDay(DateUtil.date(), -orderSetting.getAutoReceive());
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getOrderStatus, OrderStatusEnum.DELIVERED.name());

        // 订单发货时间 >= 订单自动收货时间
        queryWrapper.le(Order::getLogisticsTime, receiveTime);
        List<Order> list = orderService.list(queryWrapper);

        try {
            // 判断是否有符合条件的订单，进行订单完成处理
            if (!list.isEmpty()) {
                List<String> receiveSnList = list.stream().map(Order::getSn).collect(Collectors.toList());
                for (String orderSn : receiveSnList) {
                    try {
                        orderService.systemComplete(orderSn);
                    } catch (RuntimeException e) {
                        // 单笔失败不中断整批：既要能定位订单，也要让其余订单照常完成。
                        // 只捕 RuntimeException：业务异常（ServiceException）本身就是运行时异常，
                        // 受检异常不该被这里静默吞掉。
                        log.error("自动确认收货失败，orderSn={}", orderSn, e);
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * 自动好评
     *
     * @param orderSetting 订单设置
     */
    private void memberEvaluation(OrderSetting orderSetting) {
        // 订单自动收货时间 = 当前时间 - 自动收货时间天数
        Date receiveTime = DateUtil.offsetDay(DateUtil.date(), -orderSetting.getAutoEvaluation());

        // 订单完成时间 <= 订单自动好评时间
        OrderItemOperationDTO orderItemOperationDTO = OrderItemOperationDTO.builder()
                .receiveTime(receiveTime)
                .commentStatus(CommentStatusEnum.UNFINISHED.name())
                .build();
        List<OrderItem> orderItems = orderItemService.waitOperationOrderItem(orderItemOperationDTO);

        // 判断是否有符合条件的订单，进行自动评价处理
        if (!orderItems.isEmpty()) {
            for (OrderItem orderItem : orderItems) {
                MemberEvaluationDTO memberEvaluationDTO = new MemberEvaluationDTO();
                memberEvaluationDTO.setOrderItemSn(orderItem.getSn());
                memberEvaluationDTO.setContent("系统默认好评");
                memberEvaluationDTO.setGoodsId(orderItem.getGoodsId());
                memberEvaluationDTO.setSkuId(orderItem.getSkuId());
                memberEvaluationDTO.setGrade(EvaluationGradeEnum.GOOD.name());
                memberEvaluationDTO.setDeliveryScore(5);
                memberEvaluationDTO.setDescriptionScore(5);
                memberEvaluationDTO.setServiceScore(5);

                try {
                    memberEvaluationService.addMemberEvaluation(memberEvaluationDTO, false);
                } catch (Exception e) {
                    // 修改订单货物评价状态为已评价避免无限调用评价异常
                    orderItemService.updateCommentStatus(orderItem.getSn(), CommentStatusEnum.FINISHED);
                    log.error("自动好评失败，orderItemSn={}", orderItem.getSn(), e);
                }
            }
        }
    }

    /**
     * 关闭到期的售后入口；积分由随后执行的交易完结处理统一赠送。
     *
     * @param orderSetting 订单设置
     */
    public void closeAfterSale(OrderSetting orderSetting) {
        // 订单关闭售后申请时间 = 当前时间 - 自动关闭售后申请天数
        Date receiveTime = DateUtil.offsetDay(DateUtil.date(), -orderSetting.getCloseAfterSale());

        // 关闭售后订单=未售后订单+小于订单关闭售后申请时间
        orderItemService.expiredAfterSaleStatus(receiveTime);
    }

    /**
     * 关闭允许交易投诉
     *
     * @param orderSetting 订单设置
     */
    private void closeComplaint(OrderSetting orderSetting) {

        // 为0则不限制
        if (orderSetting.getCloseComplaint() == null || orderSetting.getCloseComplaint() == 0) {
            return;
        }
        // 订单关闭交易投诉申请时间 = 当前时间 - 自动关闭交易投诉申请天数
        Date receiveTime = DateUtil.offsetDay(DateUtil.date(), -orderSetting.getCloseComplaint());

        // 关闭售后订单=未售后订单+小于订单关闭售后申请时间
        OrderItemOperationDTO build = OrderItemOperationDTO.builder()
                .receiveTime(receiveTime)
                .complainStatus(OrderComplaintStatusEnum.NO_APPLY.name())
                .build();
        List<OrderItem> orderItems = orderItemService.waitOperationOrderItem(build);

        // 判断是否有符合条件的订单，关闭允许售后申请处理
        if (!orderItems.isEmpty()) {

            // 获取订单货物ID
            List<String> orderItemIdList =
                    orderItems.stream().map(OrderItem::getId).collect(Collectors.toList());

            // 修改订单投诉状态
            LambdaUpdateWrapper<OrderItem> lambdaUpdateWrapper = new LambdaUpdateWrapper<OrderItem>()
                    .set(OrderItem::getComplainStatus, OrderItemAfterSaleStatusEnum.EXPIRED.name())
                    .in(OrderItem::getId, orderItemIdList);
            orderItemService.update(lambdaUpdateWrapper);
        }
    }

    /**
     * 1.查询今日待结算的商家
     * 2.查询商家上次结算日期，生成本次结算单
     * 3.记录商家结算日
     */
    private void createBill() {
        // 获取当前天数
        int day = DateUtil.dayOfMonth(DateUtil.date());

        // 获取待结算商家列表
        List<StoreSettlementDay> storeList = storeDetailService.getSettlementStore(day);

        // 获取当前时间
        Date endTime = DateUtil.date();
        // 批量商家结算
        for (StoreSettlementDay storeSettlementDay : storeList) {
            String storeId = storeSettlementDay.getStoreId();
            // 先条件推进结算日：多实例/手工触发同时跑时，只有一个实例能抢到并生成结算单
            if (!storeDetailService.claimSettlementDay(storeId, storeSettlementDay.getSettlementDay(), endTime)) {
                log.info("店铺[{}]结算日已被其他实例推进，跳过本次结算", storeId);
                continue;
            }
            try {
                // 生成结算单（内部还会按「店铺+周期起点」再幂等一次，防崩溃重跑）
                billService.createBill(storeId, storeSettlementDay.getSettlementDay(), endTime);
            } catch (RuntimeException e) {
                // 建单失败要把结算日退回去，保证下一轮还能补这张结算单
                storeDetailService.revertSettlementDay(storeId, endTime, storeSettlementDay.getSettlementDay());
                log.error("店铺[{}]结算单生成失败，已回滚结算日", storeId, e);
            }
        }
    }
}
