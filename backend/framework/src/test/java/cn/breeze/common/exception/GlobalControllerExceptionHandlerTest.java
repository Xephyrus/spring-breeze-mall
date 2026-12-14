package cn.breeze.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.vo.ResultMessage;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.method.MethodValidationResult;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 入参类异常的统一响应回归。
 *
 * <p>这些异常此前会落进「未知异常」分支：响应体里带 `MissingServletRequestParameterException: ...`
 * 这类实现细节，或者干脆走框架默认错误页。这里锁定「HTTP 400/405/415/404 + code + 可读原因」。
 *
 * @author Bulishi
 */
class GlobalControllerExceptionHandlerTest {

    private final GlobalControllerExceptionHandler handler = new GlobalControllerExceptionHandler();

    @Test
    @DisplayName("缺少必填查询参数：400 + 参数异常 + 指出参数名")
    void missingRequestParameter() {
        ResultMessage<Object> result = handler.badRequestHandler(
                new MockHttpServletRequest("GET", "/probe"),
                new MissingServletRequestParameterException("pageSize", "int"));

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getCode()).isEqualTo(ResultCode.PARAMS_ERROR.code());
        assertThat(result.getMessage()).contains("缺少必要参数").contains("pageSize");
    }

    @Test
    @DisplayName("缺少路径变量：400 + 指出变量名")
    void missingPathVariable() throws Exception {
        Method method = SampleController.class.getDeclaredMethod("detail", String.class);
        MethodParameter parameter = new MethodParameter(method, 0);

        ResultMessage<Object> result = handler.badRequestHandler(
                new MockHttpServletRequest("GET", "/probe"), new MissingPathVariableException("id", parameter));

        assertThat(result.getCode()).isEqualTo(ResultCode.PARAMS_ERROR.code());
        assertThat(result.getMessage()).contains("缺少路径参数").contains("id");
    }

    @Test
    @DisplayName("请求体无法解析：400 + 不回显 JSON 解析细节")
    void unreadableBody() {
        HttpMessageNotReadableException exception = new HttpMessageNotReadableException(
                "JSON parse error: Unexpected character '}' at line 1", new MockHttpInputMessage(new byte[0]));

        ResultMessage<Object> result =
                handler.badRequestHandler(new MockHttpServletRequest("GET", "/probe"), exception);

        assertThat(result.getCode()).isEqualTo(ResultCode.PARAMS_ERROR.code());
        assertThat(result.getMessage()).isEqualTo("请求体格式错误，无法解析");
        assertThat(result.getMessage()).doesNotContain("JSON parse error");
    }

    @Test
    @DisplayName("方法参数校验未通过：400 + 参数名与校验说明")
    void handlerMethodValidation() throws Exception {
        Method method = SampleController.class.getDeclaredMethod("detail", String.class);
        MethodParameter parameter = new MethodParameter(method, 0);
        ParameterValidationResult validationResult = new ParameterValidationResult(
                parameter,
                "",
                List.of(new org.springframework.validation.FieldError("sample", "id", "不能为空")),
                null,
                null,
                null,
                null);
        MethodValidationResult source =
                MethodValidationResult.create(new SampleController(), method, List.of(validationResult));

        ResultMessage<Object> result = handler.badRequestHandler(
                new MockHttpServletRequest("GET", "/probe"), new HandlerMethodValidationException(source));

        assertThat(result.getCode()).isEqualTo(ResultCode.PARAMS_ERROR.code());
        assertThat(result.getMessage()).contains("参数校验未通过").contains("id").contains("不能为空");
    }

    @Test
    @DisplayName("请求方法不支持：405 + 列出支持的方法")
    void methodNotSupported() {
        HttpRequestMethodNotSupportedException exception =
                new HttpRequestMethodNotSupportedException("GET", List.of("POST"));

        ResultMessage<Object> result =
                handler.methodNotSupportedHandler(new MockHttpServletRequest("GET", "/probe"), exception);

        assertThat(result.getCode()).isEqualTo(405);
        assertThat(result.getMessage()).contains("请求方法不支持").contains("GET").contains("POST");
    }

    @Test
    @DisplayName("请求类型不支持：415 + 指出实际类型")
    void mediaTypeNotSupported() {
        HttpMediaTypeNotSupportedException exception =
                new HttpMediaTypeNotSupportedException(MediaType.TEXT_PLAIN, List.of(MediaType.APPLICATION_JSON));

        ResultMessage<Object> result =
                handler.mediaTypeNotSupportedHandler(new MockHttpServletRequest("GET", "/probe"), exception);

        assertThat(result.getCode()).isEqualTo(415);
        assertThat(result.getMessage()).contains("请求类型不支持").contains("text/plain");
    }

    @Test
    @DisplayName("路径不存在：404 + 指出路径")
    void noResourceFound() {
        NoResourceFoundException exception =
                new NoResourceFoundException(HttpMethod.GET, "/api/not-exists", "not-exists");

        ResultMessage<Object> result =
                handler.noResourceFoundHandler(new MockHttpServletRequest("GET", "/api/not-exists"), exception);

        assertThat(result.getCode()).isEqualTo(404);
        assertThat(result.getMessage()).contains("接口不存在").contains("/api/not-exists");
    }

    @Test
    @DisplayName("未知的入参类异常：回落到「参数异常」而不是回显类名")
    void unknownBadRequestFallsBack() {
        assertThat(handler.describeBadRequest(new IllegalStateException("boom")))
                .isEqualTo(ResultCode.PARAMS_ERROR.message());
    }

    /** 只为取方法参数元数据 */
    static class SampleController {

        ResultMessage<String> detail(String id) {
            return null;
        }
    }
}
