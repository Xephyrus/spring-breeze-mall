package cn.breeze.modules.appointment.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.appointment.entity.dos.AppointmentServiceStaff;
import cn.breeze.modules.appointment.entity.dos.AppointmentWorkOrder;
import cn.breeze.modules.appointment.entity.dto.search.AppointmentWorkOrderSearchParams;
import cn.breeze.modules.appointment.mapper.AppointmentServiceStaffMapper;
import cn.breeze.modules.appointment.mapper.AppointmentWorkOrderMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 预约工单 / 技师 Repository：查询范围与筛选条件在数据访问层收口后仍然生效。
 *
 * <p>回归背景：工单分页的「店铺范围」原来由 Support 传 boolean 控制，收进 Repository 后
 * 必须保证非管理端一定带 store_id，否则会串店看到别人的工单。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
class AppointmentRepositoryTest {

    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, AppointmentWorkOrder.class);
        TableInfoHelper.initTableInfo(assistant, AppointmentServiceStaff.class);
    }

    private AppointmentWorkOrderSearchParams params() {
        AppointmentWorkOrderSearchParams params = new AppointmentWorkOrderSearchParams();
        params.setPageNumber(1);
        params.setPageSize(10);
        params.setStoreId("s1");
        return params;
    }

    @SuppressWarnings("unchecked")
    private Wrapper<AppointmentWorkOrder> captureWorkOrderWrapper(AppointmentWorkOrderMapper mapper) {
        ArgumentCaptor<Wrapper<AppointmentWorkOrder>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectPage(any(), captor.capture());
        return captor.getValue();
    }

    @Test
    void workOrderPageScopesToStoreForStoreScope() {
        AppointmentWorkOrderMapper mapper = mock(AppointmentWorkOrderMapper.class);
        when(mapper.selectPage(any(), any())).thenReturn(null);

        new AppointmentWorkOrderRepository(mapper).page(params(), false);

        String sql = captureWorkOrderWrapper(mapper).getSqlSegment();
        assertThat(sql).contains("store_id").contains("delete_flag");
    }

    @Test
    void workOrderPageSkipsStoreScopeForManager() {
        AppointmentWorkOrderMapper mapper = mock(AppointmentWorkOrderMapper.class);
        when(mapper.selectPage(any(), any())).thenReturn(null);

        new AppointmentWorkOrderRepository(mapper).page(params(), true);

        String sql = captureWorkOrderWrapper(mapper).getSqlSegment();
        assertThat(sql).doesNotContain("store_id");
    }

    @Test
    void workOrderPageExpandsOpenStatusToUnfinishedSet() {
        AppointmentWorkOrderMapper mapper = mock(AppointmentWorkOrderMapper.class);
        when(mapper.selectPage(any(), any())).thenReturn(null);

        AppointmentWorkOrderSearchParams params = params();
        params.setServiceStatus("OPEN");
        new AppointmentWorkOrderRepository(mapper).page(params, false);

        String sql = captureWorkOrderWrapper(mapper).getSqlSegment();
        assertThat(sql).contains("service_status").contains("IN"); // 未完结状态用 in 展开
    }

    @Test
    void workOrderPageFiltersByAppointmentDate() {
        AppointmentWorkOrderMapper mapper = mock(AppointmentWorkOrderMapper.class);
        when(mapper.selectPage(any(), any())).thenReturn(null);

        AppointmentWorkOrderSearchParams params = params();
        Date day = Date.from(
                LocalDate.of(2026, 12, 8).atStartOfDay(ZoneId.systemDefault()).toInstant());
        params.setAppointmentDateStart(day);
        params.setAppointmentDateEnd(day);
        new AppointmentWorkOrderRepository(mapper).page(params, false);

        String sql = captureWorkOrderWrapper(mapper).getSqlSegment();
        assertThat(sql).contains("appointment_time").contains(">=").contains("<=");
    }

    @Test
    void staffFindByClerkReturnsEmptyWhenNothingFound() {
        AppointmentServiceStaffMapper mapper = mock(AppointmentServiceStaffMapper.class);
        when(mapper.selectList(any())).thenReturn(List.of());

        assertThat(new AppointmentStaffRepository(mapper).findByClerk("s1", "c1"))
                .isEmpty();
    }

    @Test
    void staffFindByClerkReturnsFirstMatch() {
        AppointmentServiceStaffMapper mapper = mock(AppointmentServiceStaffMapper.class);
        AppointmentServiceStaff staff = new AppointmentServiceStaff();
        staff.setId("staff-1");
        when(mapper.selectOne(any())).thenReturn(staff);

        assertThat(new AppointmentStaffRepository(mapper).findByClerk("s1", "c1"))
                .isPresent()
                .get()
                .extracting(AppointmentServiceStaff::getId)
                .isEqualTo("staff-1");
    }
}
