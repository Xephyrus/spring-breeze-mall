package cn.breeze.modules.distribution.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.modules.distribution.entity.dos.Distribution;
import cn.breeze.modules.distribution.entity.dos.DistributionWalletLog;
import cn.breeze.modules.distribution.mapper.DistributionWalletLogMapper;
import cn.breeze.modules.distribution.service.DistributionService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 分销钱包变动的幂等与并发保护。
 *
 * <p>钱包是「读 → 改 → updateById 整行写」：同一分销员的冻结/结算/冲回并发执行会互相覆盖；
 * 幂等键检查如果放在锁外，同一订单的重复消息会双双通过检查。
 *
 * @author Bulishi
 */
class DistributionWalletAccountIdempotencyTest {

    private DistributionWalletAccountServiceImpl accountService;
    private DistributionService distributionService;
    private DistributionWalletLogMapper walletLogMapper;

    @BeforeEach
    void setUp() {
        accountService = new DistributionWalletAccountServiceImpl(null, null);
        distributionService = mock(DistributionService.class);
        walletLogMapper = mock(DistributionWalletLogMapper.class);
        ReflectionTestUtils.setField(accountService, "distributionService", distributionService);
        ReflectionTestUtils.setField(accountService, "distributionWalletLogMapper", walletLogMapper);
    }

    private Distribution distribution() {
        Distribution distribution = new Distribution();
        distribution.setId("D-1");
        distribution.setCommissionFrozen(100.0);
        distribution.setCanRebate(10.0);
        distribution.setRebateTotal(110.0);
        return distribution;
    }

    @Test
    @DisplayName("幂等键已存在时直接返回，不再改动钱包")
    void skipsWhenIdempotentKeyExists() {
        when(distributionService.getByIdForUpdate(any())).thenReturn(distribution());
        when(walletLogMapper.selectCount(any())).thenReturn(1L);

        accountService.settleCommission("D-1", new BigDecimal("10.00"), "OI-1", "reward:settle:OI-1", "结算");

        verify(distributionService, never()).updateById(any());
        verify(walletLogMapper, never()).insert(any(DistributionWalletLog.class));
    }

    @Test
    @DisplayName("首次结算：冻结转可提现并写一条流水")
    void settlesOnceAndWritesLog() {
        Distribution distribution = distribution();
        when(distributionService.getByIdForUpdate(any())).thenReturn(distribution);
        when(walletLogMapper.selectCount(any())).thenReturn(0L);
        when(distributionService.updateById(any())).thenReturn(true);

        accountService.settleCommission("D-1", new BigDecimal("10.00"), "OI-1", "reward:settle:OI-1", "结算");

        assertEquals(90.0, distribution.getCommissionFrozen());
        assertEquals(20.0, distribution.getCanRebate());
        verify(distributionService).updateById(distribution);
        ArgumentCaptor<DistributionWalletLog> captor = ArgumentCaptor.forClass(DistributionWalletLog.class);
        verify(walletLogMapper).insert(captor.capture());
        assertEquals("reward:settle:OI-1", captor.getValue().getIdempotentKey());
        assertEquals("OI-1", captor.getValue().getBizSn());
    }

    @Test
    @DisplayName("分销员不存在时抛业务异常")
    void throwsWhenDistributionMissing() {
        when(distributionService.getByIdForUpdate(any())).thenReturn(null);

        ServiceException exception = assertThrows(
                ServiceException.class,
                () -> accountService.settleCommission("D-1", new BigDecimal("10.00"), "OI-1", "k", "结算"));

        assertEquals(ResultCode.DISTRIBUTION_NOT_EXIST, exception.getResultCode());
    }

    @Test
    @DisplayName("冻结余额不足时结算失败，不写流水")
    void settleFailsWhenFrozenInsufficient() {
        when(distributionService.getByIdForUpdate(any())).thenReturn(distribution());
        when(walletLogMapper.selectCount(any())).thenReturn(0L);

        assertThrows(
                ServiceException.class,
                () -> accountService.settleCommission("D-1", new BigDecimal("999.00"), "OI-1", "k", "结算"));

        verify(distributionService, never()).updateById(any());
        verify(walletLogMapper, never()).insert(any(DistributionWalletLog.class));
    }
}
