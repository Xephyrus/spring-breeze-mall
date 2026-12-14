package cn.breeze.modules.distribution.support;

import cn.breeze.modules.distribution.entity.dos.Distribution;
import cn.breeze.modules.distribution.entity.dos.DistributionOrder;
import cn.breeze.modules.distribution.entity.enums.DistributionOrderStatusEnum;
import cn.breeze.modules.distribution.mapper.DistributionOrderMapper;
import cn.breeze.modules.distribution.repository.DistributionOrderRepository;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.service.OrderService;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

/**
 * 分销订单持久化支持类，通过订单服务查询主订单，统一使用Mapper操作分销订单。
 * 不依赖分销订单服务，避免其回调奖励服务形成循环依赖；写入参与调用方奖励事务。
 * 负责分销订单的幂等写入（基于 orderItemSn 唯一键防并发重入）、批量查询加载以及状态更新。
 *
 * @author Bulbasaur
 * @since 2026-11-13
 */
@Slf4j
@Component
public class DistributionOrderPersistSupport {

    private final OrderService orderService;
    private final DistributionOrderMapper distributionOrderMapper;
    private final DistributionOrderRepository distributionOrderRepository;

    /**
     * 注入必需的主订单查询服务和分销订单存储，缺少依赖时由Spring阻止启动。
     *
     * @param orderService 主订单查询服务
     * @param distributionOrderMapper 分销订单Mapper
     * @param distributionOrderRepository 分销订单数据访问
     */
    public DistributionOrderPersistSupport(
            OrderService orderService,
            DistributionOrderMapper distributionOrderMapper,
            DistributionOrderRepository distributionOrderRepository) {
        this.orderService = orderService;
        this.distributionOrderMapper = distributionOrderMapper;
        this.distributionOrderRepository = distributionOrderRepository;
    }

    /**
     * 按订单编号查询主订单。
     *
     * @param orderSn 订单编号
     * @return 订单实体
     */
    public Order getOrderBySn(String orderSn) {
        return orderService.getBySn(orderSn);
    }

    /**
     * 按订单明细编号查询分销订单。
     *
     * @param orderItemSn 订单明细编号
     * @return 分销订单，不存在或参数为空时返回 null
     */
    public DistributionOrder getDistributionOrderByItemSn(String orderItemSn) {
        if (orderItemSn == null || orderItemSn.isBlank()) {
            return null;
        }
        return distributionOrderRepository.findByItemSn(orderItemSn).orElse(null);
    }

    /**
     * 加载订单下已存在的分销订单明细编号集合。
     *
     * @param orderSn 主订单编号
     * @return 已写入的分销订单明细编号集合
     */
    public Set<String> loadExistingDistributionOrderItemSns(String orderSn) {
        return distributionOrderRepository.listItemSnsByOrderSn(orderSn).stream()
                .map(DistributionOrder::getOrderItemSn)
                .filter(sn -> sn != null && !sn.isBlank())
                .collect(Collectors.toSet());
    }

    /**
     * 加载订单下全部分销订单，按订单明细编号索引。
     *
     * @param orderSn 主订单编号
     * @return 订单明细编号到分销订单的映射
     */
    public Map<String, DistributionOrder> loadDistributionOrdersByOrderSn(String orderSn) {
        return distributionOrderRepository.listByOrderSn(orderSn).stream()
                .filter(order -> order.getOrderItemSn() != null
                        && !order.getOrderItemSn().isBlank())
                .collect(Collectors.toMap(DistributionOrder::getOrderItemSn, order -> order, (left, right) -> left));
    }

    /**
     * 查主订单下「未完成结算」的分销订单（退款/取消红包时召回）。
     *
     * @param orderSn 主订单编号
     * @return 分销订单列表
     */
    public List<DistributionOrder> listUncompletedByOrderSn(String orderSn) {
        return distributionOrderRepository.listByOrderSnAndStatus(
                orderSn, DistributionOrderStatusEnum.NO_COMPLETED.name());
    }

    /**
     * 判断主订单是否已产生过分销订单（不按结算状态过滤）。
     *
     * @param orderSn 主订单编号
     * @return 是否存在
     */
    public boolean existsByOrderSn(String orderSn) {
        return distributionOrderRepository.existsByOrderSn(orderSn);
    }

    /**
     * 确保分销订单存在：优先读缓存/库，不存在则新建并幂等持久化。
     *
     * @param order                          主订单
     * @param orderItem                      订单明细
     * @param ctx                            订单级佣金上下文
     * @param payload                        明细写入载荷
     * @param contextSupport                 上下文支持类（用于读缓存分销员）
     * @param distributionCache              分销员缓存
     * @param existingDistributionOrderItems 已存在的明细编号集合
     * @param distributionOrderByItem        内存中的分销订单映射
     * @return 分销订单，无直推受益人时返回 null
     */
    public DistributionOrder ensureDistributionOrder(
            Order order,
            OrderItem orderItem,
            DistributionRewardContextSupport.CommissionContext ctx,
            WritePayload payload,
            DistributionRewardContextSupport contextSupport,
            Map<String, Distribution> distributionCache,
            Set<String> existingDistributionOrderItems,
            Map<String, DistributionOrder> distributionOrderByItem) {
        if (payload == null || payload.distributionId == null) {
            return null;
        }
        String distributionId = payload.distributionId;
        String orderItemSn = orderItem.getSn();
        DistributionOrder existing = distributionOrderByItem.get(orderItemSn);
        if (existing != null) {
            return existing;
        }
        if (existingDistributionOrderItems.contains(orderItemSn)) {
            return getDistributionOrderByItemSn(orderItemSn);
        }

        Distribution distribution = contextSupport.getCachedDistribution(distributionId, distributionCache);
        boolean rowSelfPurchase =
                ctx != null && ctx.buyerDistributionId != null && ctx.buyerDistributionId.equals(distributionId);
        Date paymentTime = order.getPaymentTime() != null ? order.getPaymentTime() : order.getCreateTime();
        DistributionOrder distributionOrder = new DistributionOrder();
        distributionOrder.setDistributionOrderStatus(DistributionOrderStatusEnum.NO_COMPLETED.name());
        distributionOrder.setMemberId(order.getMemberId());
        distributionOrder.setMemberName(order.getMemberName());
        distributionOrder.setDistributionId(distributionId);
        distributionOrder.setDistributionName(distribution == null ? null : distribution.getMemberName());
        distributionOrder.setInviteDistributionId(payload.inviteDistributionId);
        distributionOrder.setInviteDistributionName(payload.inviteDistributionName);
        distributionOrder.setPerformanceDistributorId(distributionId);
        distributionOrder.setSelfPurchase(rowSelfPurchase);
        distributionOrder.setPaymentTime(paymentTime);
        distributionOrder.setCommissionPool(payload.commissionPool);
        distributionOrder.setDirectCommission(
                payload.directCommission == null ? 0D : payload.directCommission.doubleValue());
        distributionOrder.setInviteCommission(
                payload.inviteCommission == null || payload.inviteCommission.compareTo(BigDecimal.ZERO) <= 0
                        ? null
                        : payload.inviteCommission.doubleValue());
        distributionOrder.setSellBackRebate(0D);
        distributionOrder.setInviteSellBackRebate(0D);
        distributionOrder.setStoreId(order.getStoreId());
        distributionOrder.setStoreName(order.getStoreName());
        distributionOrder.setOrderSn(order.getSn());
        distributionOrder.setOrderItemSn(orderItemSn);
        distributionOrder.setGoodsId(orderItem.getGoodsId());
        distributionOrder.setGoodsName(orderItem.getGoodsName());
        distributionOrder.setSkuId(orderItem.getSkuId());
        distributionOrder.setSpecs(orderItem.getSpecs());
        distributionOrder.setImage(orderItem.getImage());
        distributionOrder.setNum(orderItem.getNum());
        distributionOrder.setRefundNum(0);
        try {
            saveDistributionOrder(distributionOrder);
            existingDistributionOrderItems.add(orderItemSn);
            distributionOrderByItem.put(orderItemSn, distributionOrder);
            return distributionOrder;
        } catch (DuplicateKeyException ex) {
            log.warn("分销订单已存在，跳过重复写入 orderItemSn={}", orderItemSn);
            existingDistributionOrderItems.add(orderItemSn);
            return getDistributionOrderByItemSn(orderItemSn);
        }
    }

    /**
     * 插入分销订单，唯一键冲突向上传递，由幂等创建入口读取已有记录。
     *
     * @param order 待保存分销订单
     */
    public void saveDistributionOrder(DistributionOrder order) {
        distributionOrderMapper.insert(order);
    }

    /**
     * 在调用方事务内按主键更新分销订单的结算或退款状态。
     *
     * @param order 待更新分销订单
     */
    public void updateDistributionOrderById(DistributionOrder order) {
        distributionOrderMapper.updateById(order);
    }

    /**
     * 抢占结算：把「未完成」条件更新为「已完成」。
     *
     * <p>抢到（返回 true）的调用方才去结算钱包。订单完成消息可能重复投递，
     * 没有这个条件更新的话，第二次执行会重复结算并重复累计等级指标（佣金增量被算两次）。
     *
     * @param orderItemSn 订单明细编号
     * @return true 表示本次抢占成功
     */
    public boolean claimSettlement(String orderItemSn) {
        return distributionOrderRepository.claimSettlement(
                orderItemSn,
                DistributionOrderStatusEnum.NO_COMPLETED.name(),
                DistributionOrderStatusEnum.COMPLETE.name(),
                new Date());
    }

    /**
     * 单条明细写入载荷，避免 ensureDistributionOrder 参数膨胀。
     *
     * @author Bulbasaur
     * @since 2026-11-13
     */
    public static final class WritePayload {
        @Schema(description = "直推受益分销员ID，对应breeze_distribution.id")
        public String distributionId;

        @Schema(description = "邀请受益分销员ID，对应breeze_distribution.id，无邀请奖励时为空")
        public String inviteDistributionId;

        @Schema(description = "邀请受益分销员名称快照")
        public String inviteDistributionName;

        @Schema(description = "本订单明细直推佣金快照，单位元")
        public BigDecimal directCommission;

        @Schema(description = "本订单明细邀请佣金快照，单位元")
        public BigDecimal inviteCommission;

        @Schema(description = "商品佣金乘购买数量计算的明细佣金池快照，单位元")
        public BigDecimal commissionPool;
    }
}
