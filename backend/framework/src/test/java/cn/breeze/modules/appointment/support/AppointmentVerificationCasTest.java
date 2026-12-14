package cn.breeze.modules.appointment.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.modules.appointment.entity.dos.AppointmentOrderExt;
import cn.breeze.modules.appointment.entity.dos.AppointmentVerificationCode;
import cn.breeze.modules.appointment.entity.dos.AppointmentWorkOrder;
import cn.breeze.modules.appointment.entity.enums.AppointmentServiceModeEnum;
import cn.breeze.modules.appointment.entity.enums.AppointmentVerificationCodeStatusEnum;
import cn.breeze.modules.appointment.mapper.AppointmentOrderExtMapper;
import cn.breeze.modules.appointment.mapper.AppointmentVerificationCodeMapper;
import cn.breeze.modules.appointment.mapper.AppointmentWorkOrderMapper;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.order.order.entity.enums.OrderTypeEnum;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.support.OrderLifecycleSupport;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 预约核销码消费的条件更新。
 *
 * <p>同一个核销码被两次扫码时，原来是无条件 updateById：两次都返回「核销成功」，
 * 只有最后完成订单的那次会因为订单状态不是 TAKE 而报错。现在只有第一次能把 UNUSED 改成 USED。
 *
 * @author Bulishi
 */
@SuppressWarnings("unchecked")
class AppointmentVerificationCasTest {

    private AppointmentVerificationSupport support;
    private AppointmentVerificationCodeMapper codeMapper;
    private OrderMapper orderMapper;
    private AppointmentOrderExtMapper orderExtMapper;
    private AppointmentWorkOrderMapper workOrderMapper;
    private AppointmentWorkOrderSupport workOrderSupport;
    private OrderLifecycleSupport lifecycleSupport;

    private static final String STORE = "S-1";
    private static final String ORDER_SN = "O-1";
    private static final String CODE = "12345678";

    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, AppointmentVerificationCode.class);
        TableInfoHelper.initTableInfo(assistant, AppointmentOrderExt.class);
    }

    @BeforeEach
    void setUp() {
        // 11 个构造参数按字段声明顺序；全部置 null 后用反射注入 mock / 真实 Repository
        support = new AppointmentVerificationSupport(null, null, null, null, null, null, null, null, null, null, null);
        codeMapper = mock(AppointmentVerificationCodeMapper.class);
        orderMapper = mock(OrderMapper.class);
        orderExtMapper = mock(AppointmentOrderExtMapper.class);
        workOrderMapper = mock(AppointmentWorkOrderMapper.class);
        workOrderSupport = mock(AppointmentWorkOrderSupport.class);
        lifecycleSupport = mock(OrderLifecycleSupport.class);
        ReflectionTestUtils.setField(support, "verificationCodeMapper", codeMapper);
        ReflectionTestUtils.setField(
                support,
                "verificationCodeRepository",
                new cn.breeze.modules.appointment.repository.AppointmentVerificationCodeRepository(codeMapper));
        ReflectionTestUtils.setField(
                support,
                "orderExtRepository",
                new cn.breeze.modules.appointment.repository.AppointmentOrderExtRepository(orderExtMapper));
        ReflectionTestUtils.setField(
                support,
                "workOrderRepository",
                new cn.breeze.modules.appointment.repository.AppointmentWorkOrderRepository(workOrderMapper));
        ReflectionTestUtils.setField(support, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(support, "orderExtMapper", orderExtMapper);
        ReflectionTestUtils.setField(support, "workOrderMapper", workOrderMapper);
        ReflectionTestUtils.setField(support, "appointmentWorkOrderSupport", workOrderSupport);
        ReflectionTestUtils.setField(support, "orderLifecycleSupport", lifecycleSupport);
        ReflectionTestUtils.setField(support, "appointmentStaffSupport", mock(AppointmentStaffSupport.class));
        ReflectionTestUtils.setField(
                support, "orderRepository", new cn.breeze.modules.order.order.repository.OrderRepository(orderMapper));
    }

    private AppointmentVerificationCode code(String status, int seqNo) {
        AppointmentVerificationCode verificationCode = new AppointmentVerificationCode();
        verificationCode.setId("VC-" + seqNo);
        verificationCode.setStoreId(STORE);
        verificationCode.setCode(CODE);
        verificationCode.setOrderSn(ORDER_SN);
        verificationCode.setSeqNo(seqNo);
        verificationCode.setStatus(status);
        return verificationCode;
    }

    private Order order() {
        Order order = new Order();
        order.setSn(ORDER_SN);
        order.setOrderType(OrderTypeEnum.APPOINTMENT.name());
        order.setOrderStatus(OrderStatusEnum.TAKE.name());
        order.setStoreId(STORE);
        order.setMemberId("M-1");
        return order;
    }

    private void stubOrderContext() {
        when(codeMapper.selectOne(any())).thenReturn(code(AppointmentVerificationCodeStatusEnum.UNUSED.name(), 1));
        when(orderMapper.selectForUpdateBySn(ORDER_SN)).thenReturn(order());
        when(codeMapper.selectList(any()))
                .thenReturn(List.of(
                        code(AppointmentVerificationCodeStatusEnum.USED.name(), 1),
                        code(AppointmentVerificationCodeStatusEnum.UNUSED.name(), 2)));
        AppointmentOrderExt ext = new AppointmentOrderExt();
        ext.setOrderSn(ORDER_SN);
        ext.setServiceMode(AppointmentServiceModeEnum.IN_STORE.name());
        ext.setWorkOrderVisibleSnapshot(true);
        when(orderExtMapper.selectOne(any())).thenReturn(ext);
        AppointmentWorkOrder workOrder = new AppointmentWorkOrder();
        workOrder.setId("WO-1");
        workOrder.setWorkOrderSn("WO-SN-1");
        workOrder.setServiceStatus("WAIT");
        when(workOrderSupport.loadWorkOrderByOrderSn(ORDER_SN)).thenReturn(workOrder);
    }

    @Test
    @DisplayName("同一个核销码重复扫码：第二次条件更新失败，报已核销")
    void duplicateScanRejected() {
        stubOrderContext();
        when(codeMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        ServiceException exception =
                assertThrows(ServiceException.class, () -> support.doVerifyCode(STORE, "U-1", CODE, null));

        assertEquals(ResultCode.APPOINTMENT_CODE_ALREADY_USED, exception.getResultCode());
        verify(lifecycleSupport, never()).complete(anyString());
    }

    @Test
    @DisplayName("首次扫码：条件更新成功并返回核销进度")
    void firstScanSucceeds() {
        stubOrderContext();
        when(codeMapper.update(any(), any(Wrapper.class))).thenReturn(1);

        var result = support.doVerifyCode(STORE, "U-1", CODE, null);

        assertEquals(ORDER_SN, result.getOrderSn());
        assertEquals(2, result.getTotalCount());
        assertEquals(1, result.getVerifiedCount());
        verify(codeMapper).update(any(), any(Wrapper.class));
        // 还有未核销的码，订单不完成
        verify(lifecycleSupport, never()).complete(anyString());
    }
}
