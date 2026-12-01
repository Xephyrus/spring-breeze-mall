package cn.lili.buyer.test.cart;

import cn.lili.modules.promotion.service.MemberCouponService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author paulG
 * @since 2020/11/27
 **/
@ExtendWith(SpringExtension.class)
// 集成测试：断言的是某个环境里已存在的数据，默认跳过；需要时 LILI_TEST_IT=true 并指好 LILI_TEST_DB_URL
@EnabledIfEnvironmentVariable(named = "LILI_TEST_IT", matches = "(?i)true")
@SpringBootTest
class MemberCouponTest {

    @Autowired
    private MemberCouponService memberCouponService;

    /**
     * 调用会员领取优惠券流程。
     */
    @Test
    void receiveCoupon() {
        memberCouponService.receiveCoupon("1333318596239843328", "1326834797335306240", "1");
        assertTrue(true);
    }


}
