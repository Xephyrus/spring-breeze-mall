package cn.breeze.common.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 入参错误在真实 MVC 链路上的状态码与响应体。
 *
 * <p>单元测试证明「文案对」，这里再证明「发出去的是 HTTP 400/405/415 + 同一个 ResultMessage 结构」，
 * 而不是框架默认错误页。
 *
 * @author Bulishi
 */
class GlobalControllerExceptionHandlerMvcTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProbeController())
                .setControllerAdvice(new GlobalControllerExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("正常请求不受影响：200 + 原样返回")
    void successPathUnaffected() throws Exception {
        mockMvc.perform(get("/probe/required").param("name", "ok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.result").value("ok"));
    }

    @Test
    @DisplayName("缺少必填参数：HTTP 400 + code 4002 + 中文原因")
    void missingParameterReturns400() throws Exception {
        mockMvc.perform(get("/probe/required"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(ResultCode.PARAMS_ERROR.code()))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("缺少必要参数")));
    }

    @Test
    @DisplayName("请求体不是合法 JSON：HTTP 400 + 不回显解析细节")
    void malformedBodyReturns400() throws Exception {
        mockMvc.perform(post("/probe/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ResultCode.PARAMS_ERROR.code()))
                .andExpect(jsonPath("$.message").value("请求体格式错误，无法解析"));
    }

    @Test
    @DisplayName("请求方法不支持：HTTP 405 + 统一响应体")
    void methodNotAllowedReturns405() throws Exception {
        mockMvc.perform(delete("/probe/required").param("name", "ok"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(405));
    }

    @Test
    @DisplayName("Content-Type 不支持：HTTP 415 + 统一响应体")
    void unsupportedMediaTypeReturns415() throws Exception {
        mockMvc.perform(post("/probe/body").contentType(MediaType.TEXT_PLAIN).content("plain"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(415));
    }

    @Test
    @DisplayName("DTO 校验失败：HTTP 400 + code 4002 + 带上字段说明")
    void invalidRequestBodyReturns400() throws Exception {
        mockMvc.perform(post("/probe/validated")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"price\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(ResultCode.PARAMS_ERROR.code()))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("不能小于0")));
    }

    @Test
    @DisplayName("DTO 校验通过：正常返回")
    void validRequestBodyPasses() throws Exception {
        mockMvc.perform(post("/probe/validated")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"ok\",\"price\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    /** 最小控制器：只用来触发各类入参异常 */
    @RestController
    @RequestMapping("/probe")
    static class ProbeController {

        @GetMapping("/required")
        ResultMessage<String> required(@RequestParam String name) {
            return ResultUtil.data(name);
        }

        @PostMapping(value = "/body", consumes = MediaType.APPLICATION_JSON_VALUE)
        ResultMessage<String> body(@RequestBody Map<String, Object> payload) {
            return ResultUtil.data("ok");
        }

        @PostMapping(value = "/validated", consumes = MediaType.APPLICATION_JSON_VALUE)
        ResultMessage<String> validated(@jakarta.validation.Valid @RequestBody ProbeBody body) {
            return ResultUtil.data(body.getName());
        }
    }

    /** 用来触发 @Valid + 字段约束 */
    static class ProbeBody {

        @jakarta.validation.constraints.NotBlank(message = "名称不能为空")
        private String name;

        @jakarta.validation.constraints.PositiveOrZero(message = "价格不能小于0")
        private Double price;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Double getPrice() {
            return price;
        }

        public void setPrice(Double price) {
            this.price = price;
        }
    }
}
