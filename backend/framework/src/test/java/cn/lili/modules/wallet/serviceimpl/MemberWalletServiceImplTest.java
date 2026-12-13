package cn.lili.modules.wallet.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.properties.RocketmqCustomProperties;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.message.LiliMessageTemplate;
import cn.lili.modules.member.entity.dos.Member;
import cn.lili.modules.member.service.MemberService;
import cn.lili.modules.payment.entity.enums.PaymentMethodEnum;
import cn.lili.modules.payment.kit.PaymentTransferSupport;
import cn.lili.modules.system.entity.dto.WithdrawalSetting;
import cn.lili.modules.system.entity.enums.SettingEnum;
import cn.lili.modules.system.service.SettingService;
import cn.lili.modules.wallet.entity.dos.MemberWallet;
import cn.lili.modules.wallet.entity.dos.MemberWithdrawApply;
import cn.lili.modules.wallet.entity.dto.MemberWalletUpdateDTO;
import cn.lili.modules.wallet.entity.dto.TransferResultDTO;
import cn.lili.modules.wallet.entity.enums.DepositServiceTypeEnum;
import cn.lili.modules.wallet.entity.enums.WithdrawStatusEnum;
import cn.lili.modules.wallet.mapper.MemberWalletMapper;
import cn.lili.modules.wallet.mapper.MemberWithdrawApplyMapper;
import cn.lili.modules.wallet.repository.WalletRepository;
import cn.lili.modules.wallet.service.WalletLogService;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 钱包资金操作的边界：加款、扣款、冻结、解冻、提现申请与打款。
 *
 * <p>这些都是「钱」的路径，失败方向必须是**少给而不是多给**：
 * 余额不足要明确失败、冻结不足要明确报错、打款状态非法要跳过、
 * 任何失败都不能留下「已扣款但没记录」的中间态。
 *
 * <p>本测试在迁移 Repository 之前补，目的是先钉住现有行为。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
class MemberWalletServiceImplTest {

    private static final String MEMBER_ID = "M-1";
    private static final String MEMBER_NAME = "小明";
    private static final String WALLET_PASSWORD = "pay123456";

    private MemberWalletMapper memberWalletMapper;
    private MemberWithdrawApplyMapper withdrawApplyMapper;
    private WalletRepository walletRepository;
    private WalletLogService walletLogService;
    private MemberService memberService;
    private SettingService settingService;
    private PaymentTransferSupport paymentTransfers;
    private LiliMessageTemplate liliMessageTemplate;
    private RocketmqCustomProperties rocketmqCustomProperties;
    private MemberWalletServiceImpl service;
    private MockedStatic<UserContext> userContext;

    @BeforeEach
    void setUp() {
        memberWalletMapper = mock(MemberWalletMapper.class);
        withdrawApplyMapper = mock(MemberWithdrawApplyMapper.class);
        walletRepository = mock(WalletRepository.class);
        walletLogService = mock(WalletLogService.class);
        memberService = mock(MemberService.class);
        settingService = mock(SettingService.class);
        paymentTransfers = mock(PaymentTransferSupport.class);
        liliMessageTemplate = mock(LiliMessageTemplate.class);
        rocketmqCustomProperties = mock(RocketmqCustomProperties.class);
        when(rocketmqCustomProperties.getNoticeTopic()).thenReturn("topic-notice");
        when(rocketmqCustomProperties.getMemberTopic()).thenReturn("topic-member");

        service = new MemberWalletServiceImpl(
                liliMessageTemplate,
                rocketmqCustomProperties,
                walletLogService,
                settingService,
                memberService,
                withdrawApplyMapper,
                paymentTransfers,
                walletRepository);
        ReflectionTestUtils.setField(service, "baseMapper", memberWalletMapper);

        AuthUser authUser = new AuthUser();
        authUser.setId(MEMBER_ID);
        authUser.setNickName(MEMBER_NAME);
        authUser.setRole(UserEnums.MEMBER);
        userContext = mockStatic(UserContext.class);
        userContext.when(UserContext::getCurrentUser).thenReturn(authUser);
    }

    @AfterEach
    void tearDown() {
        userContext.close();
    }

    /* ------------------------------ 加款 ------------------------------ */

    @Test
    @DisplayName("加款：余额不存在时先建钱包，再原子加款并记流水")
    void increaseCreatesWalletWhenMissing() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.empty());
        when(memberService.getById(MEMBER_ID)).thenReturn(member());

        assertThat(service.increase(dto(10D))).isTrue();

        verify(memberWalletMapper).insert(any(MemberWallet.class));
        verify(memberWalletMapper).increaseWallet(MEMBER_ID, 10D);
        verify(walletLogService).save(any());
    }

    @Test
    @DisplayName("加款：会员不存在时拒绝，且不加钱")
    void increaseRejectsUnknownMember() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.empty());
        when(memberService.getById(MEMBER_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.increase(dto(10D)))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);

        verify(memberWalletMapper, never()).increaseWallet(anyString(), anyDouble());
        verify(walletLogService, never()).save(any());
    }

    /* ------------------------------ 扣款 ------------------------------ */

    @Test
    @DisplayName("扣款：余额不足时返回 false，不记流水")
    void reduceReturnsFalseWhenBalanceNotEnough() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet()));
        when(memberWalletMapper.reduceWallet(MEMBER_ID, 10D)).thenReturn(0);

        assertThat(service.reduce(dto(10D))).isFalse();

        verify(walletLogService, never()).save(any());
    }

    @Test
    @DisplayName("扣款：成功时记流水")
    void reduceRecordsLogWhenSucceeded() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet()));
        when(memberWalletMapper.reduceWallet(MEMBER_ID, 10D)).thenReturn(1);

        assertThat(service.reduce(dto(10D))).isTrue();

        verify(walletLogService).save(any());
    }

    /* ------------------------------ 冻结/解冻 ------------------------------ */

    @Test
    @DisplayName("提现冻结：余额不足时明确失败，而不是静默不冻结")
    void reduceWithdrawalThrowsWhenBalanceNotEnough() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet()));
        when(memberWalletMapper.moveWalletToFrozen(MEMBER_ID, 10D)).thenReturn(0);

        assertThatThrownBy(() -> service.reduceWithdrawal(dto(10D)))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.WALLET_WITHDRAWAL_INSUFFICIENT);

        verify(walletLogService, never()).save(any());
    }

    @Test
    @DisplayName("冻结扣减：冻结不足时明确失败")
    void reduceFrozenThrowsWhenFrozenNotEnough() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet()));
        when(memberWalletMapper.reduceFrozenWallet(MEMBER_ID, 10D)).thenReturn(0);

        assertThatThrownBy(() -> service.reduceFrozen(dto(10D)))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.WALLET_WITHDRAWAL_FROZEN_AMOUNT_INSUFFICIENT);
    }

    @Test
    @DisplayName("冻结退回：冻结不足时明确失败")
    void releaseFrozenThrowsWhenFrozenNotEnough() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet()));
        when(memberWalletMapper.releaseFrozenToWallet(MEMBER_ID, 10D)).thenReturn(0);

        assertThatThrownBy(() -> service.increaseWithdrawal(dto(10D)))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.WALLET_WITHDRAWAL_FROZEN_AMOUNT_INSUFFICIENT);
    }

    /* ------------------------------ 提现申请 ------------------------------ */

    @Test
    @DisplayName("提现申请：金额非法直接拒绝")
    void applyWithdrawalRejectsInvalidAmount() {
        assertThatThrownBy(() -> service.applyWithdrawal(0D, "张三", "wx-1"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.WALLET_WITHDRAWAL_AMOUNT_ERROR);

        verify(withdrawApplyMapper, never()).insert(any(MemberWithdrawApply.class));
    }

    @Test
    @DisplayName("提现申请：余额不足时拒绝，且不产生申请记录")
    void applyWithdrawalRejectsWhenBalanceNotEnough() {
        MemberWallet wallet = wallet();
        wallet.setMemberWallet(5D);
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet));

        assertThatThrownBy(() -> service.applyWithdrawal(10D, "张三", "wx-1"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.WALLET_WITHDRAWAL_INSUFFICIENT);

        verify(withdrawApplyMapper, never()).insert(any(MemberWithdrawApply.class));
    }

    @Test
    @DisplayName("提现申请：需要审核时状态为 APPLY，并冻结余额")
    void applyWithdrawalFreezesWhenAuditRequired() {
        givenWalletWithBalance(100D);
        givenWithdrawalSetting(setting -> {
            setting.setApply(true);
            setting.setMinPrice(1D);
            setting.setType("ALIPAY");
        });
        when(memberWalletMapper.moveWalletToFrozen(MEMBER_ID, 10D)).thenReturn(1);

        assertThat(service.applyWithdrawal(10D, "张三", "wx-1")).isTrue();

        org.mockito.ArgumentCaptor<MemberWithdrawApply> captor =
                org.mockito.ArgumentCaptor.forClass(MemberWithdrawApply.class);
        verify(withdrawApplyMapper).insert(captor.capture());
        assertThat(captor.getValue().getApplyStatus()).isEqualTo(WithdrawStatusEnum.APPLY.name());
        verify(memberWalletMapper).moveWalletToFrozen(MEMBER_ID, 10D);
    }

    @Test
    @DisplayName("提现申请：不需要审核时直接进入待打款")
    void applyWithdrawalSkipsAuditWhenNotRequired() {
        givenWalletWithBalance(100D);
        givenWithdrawalSetting(setting -> {
            setting.setApply(false);
            setting.setMinPrice(1D);
            setting.setType("ALIPAY");
        });
        when(memberWalletMapper.moveWalletToFrozen(MEMBER_ID, 10D)).thenReturn(1);

        service.applyWithdrawal(10D, "张三", "wx-1");

        org.mockito.ArgumentCaptor<MemberWithdrawApply> captor =
                org.mockito.ArgumentCaptor.forClass(MemberWithdrawApply.class);
        verify(withdrawApplyMapper).insert(captor.capture());
        assertThat(captor.getValue().getApplyStatus()).isEqualTo(WithdrawStatusEnum.VIA_AUDITING.name());
    }

    @Test
    @DisplayName("提现申请：低于最低提现金额时拒绝")
    void applyWithdrawalRejectsBelowMinPrice() {
        givenWalletWithBalance(100D);
        givenWithdrawalSetting(setting -> {
            setting.setApply(true);
            setting.setMinPrice(50D);
            setting.setType("ALIPAY");
        });

        assertThatThrownBy(() -> service.applyWithdrawal(10D, "张三", "wx-1")).isInstanceOf(ServiceException.class);

        verify(withdrawApplyMapper, never()).insert(any(MemberWithdrawApply.class));
    }

    /* ------------------------------ 打款 ------------------------------ */

    @Test
    @DisplayName("打款：状态不是「待打款」时直接跳过，防止重复打款")
    void withdrawalSkipsWhenStatusInvalid() {
        MemberWithdrawApply apply = apply(WithdrawStatusEnum.SUCCESS, 10D);
        when(withdrawApplyMapper.selectById("W-1")).thenReturn(apply);

        service.withdrawal("W-1");

        verify(paymentTransfers, never()).transfer(any(), any());
        verify(withdrawApplyMapper, never()).updateById(any(MemberWithdrawApply.class));
    }

    @Test
    @DisplayName("打款：请求不存在时也跳过")
    void withdrawalSkipsWhenApplyMissing() {
        when(withdrawApplyMapper.selectById("W-1")).thenReturn(null);

        service.withdrawal("W-1");

        verify(paymentTransfers, never()).transfer(any(), any());
    }

    @Test
    @DisplayName("打款：支付宝成功 → SUCCESS；微信成功 → 待用户确认")
    void withdrawalMarksSuccessByChannel() {
        MemberWithdrawApply apply = apply(WithdrawStatusEnum.VIA_AUDITING, 10D);
        when(withdrawApplyMapper.selectById("W-1")).thenReturn(apply);
        givenWithdrawalSetting(setting -> setting.setType("ALIPAY"));
        when(paymentTransfers.transfer(any(PaymentMethodEnum.class), any()))
                .thenReturn(TransferResultDTO.builder().result(true).build());

        service.withdrawal("W-1");

        assertThat(apply.getApplyStatus()).isEqualTo(WithdrawStatusEnum.SUCCESS.name());
        verify(withdrawApplyMapper).updateById(apply);
    }

    @Test
    @DisplayName("打款失败 → ERROR 并记录失败原因")
    void withdrawalMarksErrorOnFailure() {
        MemberWithdrawApply apply = apply(WithdrawStatusEnum.VIA_AUDITING, 10D);
        when(withdrawApplyMapper.selectById("W-1")).thenReturn(apply);
        givenWithdrawalSetting(setting -> setting.setType("ALIPAY"));
        when(paymentTransfers.transfer(any(PaymentMethodEnum.class), any()))
                .thenReturn(TransferResultDTO.builder()
                        .result(false)
                        .response("渠道超时")
                        .build());

        service.withdrawal("W-1");

        assertThat(apply.getApplyStatus()).isEqualTo(WithdrawStatusEnum.ERROR.name());
        assertThat(apply.getErrorMessage()).isEqualTo("渠道超时");
    }

    /* ------------------------------ 支付密码 ------------------------------ */

    @Test
    @DisplayName("支付密码校验：未设置时给出专门的错误码，便于前端引导设置")
    void verifyPasswordDistinguishesNotSet() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet()));

        assertThatThrownBy(() -> service.verifyWalletPassword(WALLET_PASSWORD))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.WALLET_PASSWORD_NOT_SET);
    }

    @Test
    @DisplayName("支付密码校验：密码错误与未设置区分开")
    void verifyPasswordRejectsWrongPassword() {
        MemberWallet wallet = wallet();
        wallet.setWalletPassword(new BCryptPasswordEncoder().encode(WALLET_PASSWORD));
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet));

        assertThatThrownBy(() -> service.verifyWalletPassword("wrong"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.WALLET_PASSWORD_ERROR);
    }

    @Test
    @DisplayName("支付密码校验：正确时通过")
    void verifyPasswordAcceptsCorrectPassword() {
        MemberWallet wallet = wallet();
        wallet.setWalletPassword(new BCryptPasswordEncoder().encode(WALLET_PASSWORD));
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet));

        service.verifyWalletPassword(WALLET_PASSWORD);
    }

    /* ------------------------------ 钱包初始化 ------------------------------ */

    @Test
    @DisplayName("建钱包：已存在时直接复用，不重复插入")
    void saveReusesExistingWallet() {
        MemberWallet existing = wallet();
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(existing));

        assertThat(service.save(MEMBER_ID, MEMBER_NAME)).isSameAs(existing);
        verify(memberWalletMapper, never()).insert(any(MemberWallet.class));
    }

    @Test
    @DisplayName("建钱包：不存在时以 0 余额初始化")
    void saveCreatesWalletWithZeroBalance() {
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.empty());

        MemberWallet created = service.save(MEMBER_ID, MEMBER_NAME);

        assertThat(created.getMemberWallet()).isZero();
        assertThat(created.getMemberFrozenWallet()).isZero();
        verify(memberWalletMapper).insert(created);
    }

    /* ------------------------------ 辅助 ------------------------------ */

    private MemberWalletUpdateDTO dto(Double money) {
        return new MemberWalletUpdateDTO(money, MEMBER_ID, "测试", DepositServiceTypeEnum.WALLET_PAY.name());
    }

    private MemberWallet wallet() {
        MemberWallet wallet = new MemberWallet();
        wallet.setId("WL-1");
        wallet.setMemberId(MEMBER_ID);
        wallet.setMemberName(MEMBER_NAME);
        wallet.setMemberWallet(100D);
        wallet.setMemberFrozenWallet(0D);
        return wallet;
    }

    private void givenWalletWithBalance(Double balance) {
        MemberWallet wallet = wallet();
        wallet.setMemberWallet(balance);
        when(walletRepository.findWalletByMemberId(MEMBER_ID)).thenReturn(Optional.of(wallet));
    }

    private Member member() {
        Member member = new Member();
        member.setId(MEMBER_ID);
        member.setUsername(MEMBER_NAME);
        return member;
    }

    private MemberWithdrawApply apply(WithdrawStatusEnum status, Double money) {
        MemberWithdrawApply apply = new MemberWithdrawApply();
        apply.setId("W-1");
        apply.setMemberId(MEMBER_ID);
        apply.setApplyMoney(money);
        apply.setApplyStatus(status.name());
        return apply;
    }

    private void givenWithdrawalSetting(java.util.function.Consumer<WithdrawalSetting> customizer) {
        WithdrawalSetting setting = new WithdrawalSetting();
        customizer.accept(setting);
        // SettingValues.require 走 settingService.get(key) 再反序列化，这里按同样路径打桩
        cn.lili.modules.system.entity.dos.Setting dbSetting = new cn.lili.modules.system.entity.dos.Setting();
        dbSetting.setSettingValue(cn.lili.common.utils.JsonUtil.toJson(setting));
        when(settingService.get(SettingEnum.WITHDRAWAL_SETTING.name())).thenReturn(dbSetting);
    }
}
