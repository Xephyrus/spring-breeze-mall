package cn.breeze.modules.order.order.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.message.entity.dos.MemberMessage;
import cn.breeze.modules.message.entity.enums.MessageStatusEnum;
import cn.breeze.modules.message.serviceimpl.MemberMessageServiceImpl;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderComplaint;
import cn.breeze.modules.order.order.entity.dos.OrderPackage;
import cn.breeze.modules.order.order.entity.dto.OrderComplaintDTO;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.entity.vo.OrderInfoVO;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.WithdrawalSetting;
import cn.breeze.modules.system.entity.dto.payment.WechatPaymentSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.wallet.entity.dos.MemberWithdrawApply;
import cn.breeze.modules.wallet.entity.vo.WechatTransferInfoVO;
import cn.breeze.modules.wallet.serviceimpl.MemberWithdrawApplyServiceImpl;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.google.gson.Gson;
import java.util.Collections;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 买家与商家业务服务层越权防护单元测试，覆盖包裹物流、站内信、交易投诉及提现转账参数的底层归属校验。
 *
 * @author Bulbasaur
 * @since 2026-11-11
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里的 unchecked 告警无法在不改变语义前提下消除。
@SuppressWarnings("unchecked")
class BuyerServiceIdorSecurityTest {

    private cn.breeze.modules.order.order.repository.OrderComplaintRepository orderComplaintRepository;

    private static final String BUYER_ID = "buyer-1";
    private static final String OTHER_BUYER_ID = "buyer-2";
    private static final String ORDER_SN = "SN-1001";
    private static final String MESSAGE_ID = "msg-1001";
    private static final String WITHDRAW_APPLY_ID = "apply-1001";
    private static final String CURRENT_STORE_ID = "store-1";
    private static final String OTHER_STORE_ID = "store-2";

    private OrderPackageServiceImpl orderPackageService;
    private OrderMapper orderMapper;

    private MemberMessageServiceImpl memberMessageService;
    private cn.breeze.modules.message.repository.MemberMessageRepository memberMessageRepository;

    private OrderComplaintServiceImpl orderComplaintService;
    private OrderService orderService;
    private OrderItemService orderItemService;

    private MemberWithdrawApplyServiceImpl memberWithdrawApplyService;
    private SettingService settingService;

    private MockedStatic<UserContext> userContextMock;

    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, OrderPackage.class);
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, MemberMessage.class);
        TableInfoHelper.initTableInfo(assistant, OrderComplaint.class);
        TableInfoHelper.initTableInfo(assistant, MemberWithdrawApply.class);
    }

    @BeforeEach
    void setUp() {
        AuthUser user = new AuthUser();
        user.setId(BUYER_ID);
        user.setUsername("testBuyer");
        user.setRole(UserEnums.MEMBER);

        userContextMock = mockStatic(UserContext.class);
        userContextMock.when(UserContext::getCurrentUser).thenReturn(user);

        orderPackageService = spy(new OrderPackageServiceImpl(null, null, null, null, null));
        orderMapper = mock(OrderMapper.class);
        ReflectionTestUtils.setField(orderPackageService, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(
                orderPackageService,
                "orderRepository",
                new cn.breeze.modules.order.order.repository.OrderRepository(orderMapper));

        // 迁移到 Repository 之后，越权校验的协作对象变成 Repository：
        // spy 业务层、mock 数据访问层，断言「不该发生的写操作没有发生」
        memberMessageRepository = mock(cn.breeze.modules.message.repository.MemberMessageRepository.class);
        memberMessageService = spy(new MemberMessageServiceImpl(memberMessageRepository));

        orderComplaintRepository = mock(cn.breeze.modules.order.order.repository.OrderComplaintRepository.class);
        orderComplaintService = spy(new OrderComplaintServiceImpl(null, null, null, null, null));
        ReflectionTestUtils.setField(orderComplaintService, "orderComplaintRepository", orderComplaintRepository);
        orderService = mock(OrderService.class);
        orderItemService = mock(OrderItemService.class);
        ReflectionTestUtils.setField(orderComplaintService, "orderService", orderService);
        ReflectionTestUtils.setField(orderComplaintService, "orderItemService", orderItemService);

        memberWithdrawApplyService = spy(new MemberWithdrawApplyServiceImpl(null, null, null, null, null));
        settingService = mock(SettingService.class);
        ReflectionTestUtils.setField(memberWithdrawApplyService, "settingService", settingService);
    }

    @AfterEach
    void tearDown() {
        if (userContextMock != null) {
            userContextMock.close();
        }
    }

    @Test
    void getOrderPackageVOListOtherBuyerThrowsAuthorityError() {
        Order otherOrder = new Order();
        otherOrder.setSn(ORDER_SN);
        otherOrder.setMemberId(OTHER_BUYER_ID);
        when(orderMapper.selectOne(any(Wrapper.class))).thenReturn(otherOrder);

        ServiceException ex =
                assertThrows(ServiceException.class, () -> orderPackageService.getOrderPackageVOList(ORDER_SN));
        assertThat(ex.getResultCode()).isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    @Test
    void getOrderPackageVOListOtherStoreThrowsAuthorityError() {
        AuthUser storeUser = new AuthUser();
        storeUser.setId("store-user-1");
        storeUser.setStoreId(CURRENT_STORE_ID);
        storeUser.setRole(UserEnums.STORE);
        userContextMock.when(UserContext::getCurrentUser).thenReturn(storeUser);

        Order otherOrder = new Order();
        otherOrder.setSn(ORDER_SN);
        otherOrder.setStoreId(OTHER_STORE_ID);
        when(orderMapper.selectOne(any(Wrapper.class))).thenReturn(otherOrder);

        ServiceException ex =
                assertThrows(ServiceException.class, () -> orderPackageService.getOrderPackageVOList(ORDER_SN));
        assertThat(ex.getResultCode()).isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    @Test
    void editStatusOtherMemberMessageThrowsAuthorityError() {
        MemberMessage otherMsg = new MemberMessage();
        otherMsg.setId(MESSAGE_ID);
        otherMsg.setMemberId(OTHER_BUYER_ID);
        doReturn(java.util.Optional.of(otherMsg)).when(memberMessageRepository).findById(MESSAGE_ID);

        ServiceException ex = assertThrows(
                ServiceException.class,
                () -> memberMessageService.editStatus(MessageStatusEnum.ALREADY_READY.name(), MESSAGE_ID));
        assertThat(ex.getResultCode()).isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
        verify(memberMessageRepository, never()).updateById(any(MemberMessage.class));
    }

    @Test
    void deleteMessageOtherMemberMessageThrowsAuthorityError() {
        MemberMessage otherMsg = new MemberMessage();
        otherMsg.setId(MESSAGE_ID);
        otherMsg.setMemberId(OTHER_BUYER_ID);
        doReturn(java.util.Optional.of(otherMsg)).when(memberMessageRepository).findById(MESSAGE_ID);

        ServiceException ex =
                assertThrows(ServiceException.class, () -> memberMessageService.deleteMessage(MESSAGE_ID));
        assertThat(ex.getResultCode()).isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
        verify(memberMessageRepository, never()).deleteById(anyString());
    }

    @Test
    void addOrderComplainOtherOrderThrowsAuthorityError() {
        Order otherOrder = new Order();
        otherOrder.setSn(ORDER_SN);
        otherOrder.setMemberId(OTHER_BUYER_ID);

        OrderDetailVO orderDetailVO = new OrderDetailVO();
        orderDetailVO.setOrder(new OrderInfoVO(otherOrder, null));
        orderDetailVO.setOrderItems(Collections.emptyList());

        when(orderService.queryDetail(ORDER_SN)).thenReturn(orderDetailVO);

        OrderComplaintDTO dto = new OrderComplaintDTO();
        dto.setOrderSn(ORDER_SN);
        dto.setSkuId("sku-1");

        ServiceException ex = assertThrows(ServiceException.class, () -> orderComplaintService.addOrderComplain(dto));
        assertThat(ex.getResultCode()).isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
        verify(orderComplaintRepository, never()).insert(any(OrderComplaint.class));
    }

    @Test
    void getWechatTransferInfoOtherMemberThrowsAuthorityError() {
        MemberWithdrawApply otherApply = new MemberWithdrawApply();
        otherApply.setId(WITHDRAW_APPLY_ID);
        otherApply.setMemberId(OTHER_BUYER_ID);
        doReturn(otherApply).when(memberWithdrawApplyService).getById(WITHDRAW_APPLY_ID);

        ServiceException ex = assertThrows(
                ServiceException.class, () -> memberWithdrawApplyService.getWechatTransferInfo(WITHDRAW_APPLY_ID));
        assertThat(ex.getResultCode()).isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    @Test
    void getWechatTransferInfoNotExistThrowsWalletApplyError() {
        doReturn(null).when(memberWithdrawApplyService).getById(WITHDRAW_APPLY_ID);

        ServiceException ex = assertThrows(
                ServiceException.class, () -> memberWithdrawApplyService.getWechatTransferInfo(WITHDRAW_APPLY_ID));
        assertThat(ex.getResultCode()).isEqualTo(ResultCode.WALLET_APPLY_ERROR);
    }

    @Test
    void getWechatTransferInfoOwnMemberSuccess() {
        MemberWithdrawApply ownApply = new MemberWithdrawApply();
        ownApply.setId(WITHDRAW_APPLY_ID);
        ownApply.setMemberId(BUYER_ID);
        ownApply.setWechatPackage("wx-package-test");
        doReturn(ownApply).when(memberWithdrawApplyService).getById(WITHDRAW_APPLY_ID);

        WithdrawalSetting withdrawalSetting = new WithdrawalSetting();
        withdrawalSetting.setWechatAppId("wx-app-123");
        Setting settingWithdrawal = new Setting();
        settingWithdrawal.setSettingValue(new Gson().toJson(withdrawalSetting));
        when(settingService.get(SettingEnum.WITHDRAWAL_SETTING.name())).thenReturn(settingWithdrawal);

        WechatPaymentSetting wechatPaymentSetting = new WechatPaymentSetting();
        wechatPaymentSetting.setMchId("mch-888");
        Setting settingPayment = new Setting();
        settingPayment.setSettingValue(JsonUtil.toJson(wechatPaymentSetting));
        when(settingService.get(SettingEnum.WECHAT_PAYMENT.name())).thenReturn(settingPayment);

        WechatTransferInfoVO vo = memberWithdrawApplyService.getWechatTransferInfo(WITHDRAW_APPLY_ID);
        assertThat(vo).isNotNull();
        assertThat(vo.getAppId()).isEqualTo("wx-app-123");
        assertThat(vo.getMchId()).isEqualTo("mch-888");
        assertThat(vo.getWechatPackage()).isEqualTo("wx-package-test");
    }
}
