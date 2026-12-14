package cn.breeze.buyer.test.cart;

import cn.breeze.timetask.handler.impl.statistics.MemberStatisticsExecute;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
// 集成测试：断言的是某个环境里已存在的数据，默认跳过；需要时 BREEZE_TEST_IT=true 并指好 BREEZE_TEST_DB_URL
@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_IT", matches = "(?i)true")
@SpringBootTest
class MemberStatisticsTest {

    @Autowired
    private MemberStatisticsExecute memberStatisticsExecute;

    /**
     * 执行会员统计任务。
     */
    @Test
    void customSetting() {
        memberStatisticsExecute.execute();
    }
}
