package cn.lili.modules.distribution.serviceimpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.modules.distribution.entity.dos.DistributionOrder;
import cn.lili.modules.distribution.entity.enums.DistributionOrderStatusEnum;
import cn.lili.modules.distribution.service.DistributionGradeService;
import cn.lili.modules.distribution.support.DistributionOrderPersistSupport;
import cn.lili.modules.distribution.support.DistributionRewardContextSupport;
import cn.lili.modules.distribution.support.DistributionRewardWalletSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 分销佣金结算的重复执行保护。
 *
 * <p>订单完成消息可能重复投递：原来「读状态 → 结算 → updateById」会让第二次执行
 * 再算一遍佣金增量（等级指标虚高）。现在先用条件更新抢占结算权。
 *
 * @author Bulishi
 */
@SuppressWarnings("unchecked")
class DistributionRewardSettlementCasTest {

    private DistributionRewardServiceImpl rewardService;
    private DistributionOrderPersistSupport persistSupport;
    private DistributionRewardWalletSupport walletSupport;

    @BeforeEach
    void setUp() {
        rewardService = new DistributionRewardServiceImpl(null, null, null, null, null, null, null, null);
        persistSupport = mock(DistributionOrderPersistSupport.class);
        walletSupport = mock(DistributionRewardWalletSupport.class);
        ReflectionTestUtils.setField(rewardService, "persistSupport", persistSupport);
        ReflectionTestUtils.setField(rewardService, "walletSupport", walletSupport);
        ReflectionTestUtils.setField(rewardService, "contextSupport", mock(DistributionRewardContextSupport.class));
        ReflectionTestUtils.setField(rewardService, "distributionGradeService", mock(DistributionGradeService.class));
    }

    private DistributionOrder order(String status) {
        DistributionOrder order = new DistributionOrder();
        order.setId("DO-1");
        order.setOrderItemSn("OI-1");
        order.setDistributionId("D-1");
        order.setDistributionOrderStatus(status);
        order.setDirectCommission(10.0);
        return order;
    }

    @Test
    @DisplayName("并发结算抢不到条件更新时不再调用钱包，也不累计等级指标")
    void skipsWhenClaimLoses() {
        when(persistSupport.getDistributionOrderByItemSn("OI-1"))
                .thenReturn(order(DistributionOrderStatusEnum.NO_COMPLETED.name()));
        when(persistSupport.claimSettlement("OI-1")).thenReturn(false);

        rewardService.settleRewardsByOrderItem("OI-1");

        verify(walletSupport, never()).settleCommissions(any(), anyMap(), anySet());
    }

    @Test
    @DisplayName("抢占成功才结算一次")
    void settlesOnceWhenClaimWins() {
        when(persistSupport.getDistributionOrderByItemSn("OI-1"))
                .thenReturn(order(DistributionOrderStatusEnum.NO_COMPLETED.name()));
        when(persistSupport.claimSettlement("OI-1")).thenReturn(true);

        rewardService.settleRewardsByOrderItem("OI-1");

        verify(walletSupport).settleCommissions(any(), anyMap(), anySet());
        verify(persistSupport, never()).updateDistributionOrderById(any());
    }

    @Test
    @DisplayName("已是完成/退款状态时不结算")
    void skipsForNonPendingStatus() {
        when(persistSupport.getDistributionOrderByItemSn("OI-1"))
                .thenReturn(order(DistributionOrderStatusEnum.COMPLETE.name()));

        rewardService.settleRewardsByOrderItem("OI-1");

        verify(walletSupport, never()).settleCommissions(any(), anyMap(), anySet());
        verify(persistSupport, never()).claimSettlement(any());
    }
}
