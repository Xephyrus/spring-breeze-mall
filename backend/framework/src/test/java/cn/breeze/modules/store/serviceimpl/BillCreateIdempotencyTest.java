package cn.breeze.modules.store.serviceimpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.store.entity.dos.Bill;
import cn.breeze.modules.store.entity.vos.StoreDetailVO;
import cn.breeze.modules.store.mapper.BillMapper;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 结算单生成的幂等性。
 *
 * <p>定时任务和运营手工触发可能落在同一天；进程在「建单」与「推进结算日」之间崩溃后也会重跑。
 * 没有幂等检查就会给同一店铺同一周期生成两张结算单，等于结算两次。
 *
 * @author Bulishi
 */
@SuppressWarnings("unchecked")
class BillCreateIdempotencyTest {

    private BillServiceImpl billService;
    private BillMapper billMapper;
    private StoreDetailService storeDetailService;

    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Bill.class);
    }

    @BeforeEach
    void setUp() {
        billMapper = mock(BillMapper.class);
        storeDetailService = mock(StoreDetailService.class);
        // 数据访问收口到 BillRepository：用同一个 billMapper mock 构造，原 stub 与断言不变
        billService = new BillServiceImpl(
                storeDetailService,
                mock(cn.breeze.modules.order.order.service.StoreFlowService.class),
                mock(cn.breeze.modules.finance.service.FinanceExportService.class),
                mock(cn.breeze.modules.store.support.BillQuerySupport.class),
                new cn.breeze.modules.store.repository.BillRepository(billMapper));
    }

    private StoreDetailVO store() {
        StoreDetailVO store = new StoreDetailVO();
        store.setStoreName("测试店铺");
        return store;
    }

    @Test
    @DisplayName("同店铺同周期已有结算单时直接跳过，不再读店铺/金额")
    void skipsWhenBillAlreadyExists() {
        when(billMapper.selectCount(any(Wrapper.class))).thenReturn(1L);

        billService.createBill("S-1", new Date(1000L), new DateTime(2000L));

        verify(storeDetailService, never()).getStoreDetailVO(anyString());
        verify(billMapper, never()).insert(any(Bill.class));
    }

    @Test
    @DisplayName("首次生成：读店铺并落库一张结算单")
    void createsWhenNoBillExists() {
        when(billMapper.selectCount(any(Wrapper.class))).thenReturn(0L);
        when(storeDetailService.getStoreDetailVO("S-1")).thenReturn(store());
        when(billMapper.insert(any(Bill.class))).thenReturn(1);

        billService.createBill("S-1", new Date(1000L), new DateTime(2000L));

        verify(storeDetailService).getStoreDetailVO("S-1");
        verify(billMapper).insert(any(Bill.class));
    }
}
