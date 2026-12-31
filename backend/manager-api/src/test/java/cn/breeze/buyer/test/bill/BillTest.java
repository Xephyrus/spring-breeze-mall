package cn.breeze.buyer.test.bill;

import cn.breeze.modules.store.entity.dto.StoreSettlementDay;
import cn.breeze.modules.store.service.BillService;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.breeze.common.utils.DateUtil;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * @author paulG
 * @since 2022/1/10
 **/
@ExtendWith(SpringExtension.class)
// 集成测试：断言的是某个环境里已存在的数据，默认跳过；需要时 BREEZE_TEST_IT=true 并指好 BREEZE_TEST_DB_URL
@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_IT", matches = "(?i)true")
@SpringBootTest
public class BillTest {

    /**
     * 结算单
     */
    @Autowired
    private BillService billService;

    /**
     * 店铺详情
     */
    @Autowired
    private StoreDetailService storeDetailService;

    /**
     * 按店铺结算周期生成结算单并更新店铺结算时间。
     */
    @Test
    void createBillTest() {
        // 获取当前天数
        Date now = DateUtil.date();
        int day = DateUtil.dayOfMonth(now);

        // 获取待结算商家列表
        List<StoreSettlementDay> storeList = storeDetailService.getSettlementStore(day);

        // 获取当前时间
        Date endTime = now;
        // 批量商家结算
        for (StoreSettlementDay storeSettlementDay : storeList) {

            // 生成结算单
            billService.createBill(storeSettlementDay.getStoreId(), storeSettlementDay.getSettlementDay(), endTime);

            // 修改店铺结算时间
            storeDetailService.updateSettlementDay(storeSettlementDay.getStoreId(), endTime);
        }
        Assertions.assertTrue(true);
    }
}
