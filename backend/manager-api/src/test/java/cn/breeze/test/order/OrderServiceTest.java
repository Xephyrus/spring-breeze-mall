package cn.breeze.test.order;

import cn.breeze.modules.order.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * @author paulG
 * @since 2020/12/1
 **/
@ExtendWith(SpringExtension.class)
// 集成测试：断言的是某个环境里已存在的数据，默认跳过；需要时 BREEZE_TEST_IT=true 并指好 BREEZE_TEST_DB_URL
@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_IT", matches = "(?i)true")
@SpringBootTest
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    /**
     * 保留订单分页查询示例，当前方法体中的查询代码已注释。
     */
    @Test
    void QueryParam() {
        //       OrderSearchParams orderSearchParams = new OrderSearchParams();
        //       orderSearchParams.setPageSize(0);
        //       orderSearchParams.setPageNumber(10);
        //       IPage<OrderSimpleVO> orderVOIPage = orderService.queryByParams(orderSearchParams);
        //       Assertions.assertNotNull(orderVOIPage);
        //       orderVOIPage.getRecords().forEach(System.out::println);
    }
}
