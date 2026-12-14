package cn.breeze.controller.order;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.GlobalControllerExceptionHandler;
import cn.breeze.modules.file.service.FileUrlService;
import cn.breeze.modules.order.cart.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 真实控制器上的参数校验：`num` 上有 `@Min(1)`、类上有 `@Validated`，
 * 所以 num=0 / num=-3 必须在进入业务之前就被拦成 400，而不是走 service 再报错。
 *
 * <p>用 `@WebMvcTest` 而不是 standalone MockMvc：standalone 不走 AOP 代理，
 * 方法级校验根本不会触发（实测 num=0 会直接返回 200）。
 *
 * @author Bulishi
 */
@WebMvcTest(controllers = CartController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({GlobalControllerExceptionHandler.class, CartValidationTestConfig.class})
class CartControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    /** 切片会带上全局 ResponseBodyAdvice，它依赖这个 service */
    @MockitoBean
    private FileUrlService fileUrlService;

    /** ResponseBodyAdvice 默认会返回 null，把响应体吞掉；这里按原样透传 */
    @BeforeEach
    void setUp() {
        when(fileUrlService.rewriteResponse(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("数量为 0：HTTP 400 + 参数异常，不进业务")
    void rejectsZeroQuantity() throws Exception {
        mockMvc.perform(post("/buyer/trade/carts").param("skuId", "sku-1").param("num", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(ResultCode.PARAMS_ERROR.code()));
    }

    @Test
    @DisplayName("数量为负：HTTP 400")
    void rejectsNegativeQuantity() throws Exception {
        mockMvc.perform(post("/buyer/trade/carts").param("skuId", "sku-1").param("num", "-3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ResultCode.PARAMS_ERROR.code()));
    }
}

/** 切片里没有任何缓存自动配置，补一个内存实现避免上下文起不来 */
@TestConfiguration
class CartValidationTestConfig {

    @Bean
    CacheManager cacheManager() {
        return new ConcurrentMapCacheManager();
    }
}
