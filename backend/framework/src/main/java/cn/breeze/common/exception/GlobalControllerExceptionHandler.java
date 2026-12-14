package cn.breeze.common.exception;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.ResultMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 异常处理
 *
 * @author Chopper
 */
@RestControllerAdvice
@Slf4j
public class GlobalControllerExceptionHandler {

    /**
     * 如果超过长度，则前后段交互体验不佳，使用默认错误消息
     */
    static Integer MAX_LENGTH = 200;

    /**
     * 自定义异常
     *
     * @param e
     * @return
     */
    @ExceptionHandler(ServiceException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ResultMessage<Object> handleServiceException(
            HttpServletRequest request, final Exception e, HttpServletResponse response) {

        // 如果是自定义异常，则获取异常，返回自定义错误消息
        if (e instanceof ServiceException) {

            ServiceException serviceException = ((ServiceException) e);
            ResultCode resultCode = serviceException.getResultCode();

            Integer code = resultCode.code();
            String message = resultCode.message();

            // 如果有扩展消息，则输出异常中，跟随补充异常
            if (message != null) {
                message = appendErrorMessage(message, serviceException.getMsg());
            }

            // ServiceException 均为预期内的业务异常，只记录单行 warn 日志，不打印堆栈；
            // 系统级异常由通用异常处理器记录 ERROR 全堆栈
            log.warn("业务异常[{}]:{} {}", code, message, request.getRequestURI());
            return ResultUtil.error(code, message);

        } else {

            log.error("全局异常[ServiceException]:", e);
        }

        // 默认错误消息
        String errorMsg = "服务器异常，请稍后重试";
        if (e != null && e.getMessage() != null && e.getMessage().length() < MAX_LENGTH) {
            errorMsg = e.getMessage();
        }
        return ResultUtil.error(ResultCode.ERROR.code(), errorMsg);
    }
    /*
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(description = HttpStatus.BAD_REQUEST)
    public ResultMessage<Object> constraintExceptionHandler(HttpServletRequest request, final Exception e, HttpServletResponse response) {

        log.error("全局异常[RuntimeException]:", e);

        return ResultUtil.error(001, e.getMessage());
    }*/

    /**
     * 请求参数类型转换失败
     * 例如 Integer 参数收到非数字内容，属于入参问题，返回参数异常
     * 只记录参数名与简要原因，避免打印完整堆栈刷满日志
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ResultMessage<Object> argumentTypeMismatchExceptionHandler(
            HttpServletRequest request, final MethodArgumentTypeMismatchException e, HttpServletResponse response) {
        log.warn("请求参数类型不匹配，path:{}, param:{}", request.getRequestURI(), e.getName());
        return ResultUtil.error(ResultCode.PARAMS_ERROR);
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public ResultMessage<Object> runtimeExceptionHandler(
            HttpServletRequest request, final Exception e, HttpServletResponse response) {

        log.error("全局异常[RuntimeException]:", e);

        // 检查异常链是否包含 ServiceException
        ServiceException serviceException = findServiceException(e);

        if (serviceException != null) {
            ResultCode resultCode = serviceException.getResultCode();
            Integer code = resultCode.code();
            String message = resultCode.message();
            if (message != null) {
                message = appendErrorMessage(message, serviceException.getMsg());
            }
            return ResultUtil.error(code, message);
        }

        // 未知异常也要把"是什么异常、简短原因"带回去。
        // 只返回「服务器繁忙」会让前端与使用者完全无法定位问题。
        return ResultUtil.error(ResultCode.ERROR.code(), describeUnexpected(e));
    }

    /**
     * 把未知异常压缩成一句可读的原因。
     * <p>
     * 原则：**不回显堆栈、不泄露内部路径**，但要给出"异常类型 + 简短信息"，
     * 否则排查时只能看到「服务器繁忙」，等于没有信息。
     *
     * @param e 异常
     * @return 简短原因
     */
    private String describeUnexpected(Throwable e) {
        if (e == null) {
            return ResultCode.ERROR.message();
        }
        String type = e.getClass().getSimpleName();
        String msg = e.getMessage();
        if (Strings.isBlank(msg)) {
            return type;
        }
        // 单行化并截断，避免把 SQL / 堆栈片段整段抛给前端
        msg = msg.replaceAll("\\s+", " ").trim();
        if (msg.length() > MAX_LENGTH) {
            msg = msg.substring(0, MAX_LENGTH) + "…";
        }
        return type + ": " + msg;
    }

    // 遍历异常链，查找 ServiceException
    private ServiceException findServiceException(Throwable ex) {
        while (ex != null) {
            if (ex instanceof ServiceException) {
                return (ServiceException) ex;
            }
            ex = ex.getCause();
        }
        return null;
    }

    //   /**
    //    * 通用的接口映射异常处理方
    //    */
    //   @Override
    //   protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
    // HttpStatus status, WebRequest request) {
    //       if (ex instanceof MethodArgumentNotValidException) {
    //           MethodArgumentNotValidException exception = (MethodArgumentNotValidException) ex;
    //           return new ResponseEntity<>(new
    // ResultUtil<>().setErrorMsg(exception.getBindingResult().getAllErrors().get(0).getDefaultMessage()),
    //           status);
    //       }
    //       if (ex instanceof MethodArgumentTypeMismatchException) {
    //           MethodArgumentTypeMismatchException exception = (MethodArgumentTypeMismatchException) ex;
    //           logger.error("参数转换失败，方法：" + exception.getParameter().getMethod().getName() + "，参数：" +
    // exception.getName()
    //                   + ",信息：" + exception.getLocalizedMessage());
    //           return new ResponseEntity<>(new ResultUtil<>().setErrorMsg("参数转换失败"), status);
    //       }
    //       ex.printStackTrace();
    //       return new ResponseEntity<>(new ResultUtil<>().setErrorMsg("未知异常，请联系管理员"), status);
    //   }

    /**
     * bean校验未通过异常
     *
     * @see jakarta.validation.Valid
     * @see org.springframework.validation.Validator
     * @see org.springframework.validation.DataBinder
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ResultMessage<Object> validExceptionHandler(
            HttpServletRequest request, final Exception e, HttpServletResponse response) {

        BindException exception = (BindException) e;
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();
        // 错误消息处理
        try {
            if (!fieldErrors.isEmpty()) {
                return ResultUtil.error(
                        ResultCode.PARAMS_ERROR.code(),
                        fieldErrors.stream()
                                // 获取每个对象的名称字段
                                .map(FieldError::getDefaultMessage)
                                .collect(Collectors.joining(", ")));
            }
            return ResultUtil.error(ResultCode.PARAMS_ERROR);
        } catch (Exception ex) {
            return ResultUtil.error(ResultCode.PARAMS_ERROR);
        }
    }

    /**
     * bean校验未通过异常
     *
     * @see jakarta.validation.Valid
     * @see org.springframework.validation.Validator
     * @see org.springframework.validation.DataBinder
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ResultMessage<Object> constraintViolationExceptionHandler(
            HttpServletRequest request, final Exception e, HttpServletResponse response) {
        ConstraintViolationException exception = (ConstraintViolationException) e;
        return ResultUtil.error(ResultCode.PARAMS_ERROR.code(), exception.getMessage());
    }

    /**
     * 入参缺失 / 请求体不可解析 / 参数校验未通过——统一 HTTP 400 + 统一响应体。
     *
     * <p>这几类异常在 Spring 里分属不同层级（有的继承 RuntimeException，有的是 checked），
     * 不显式处理就会落进各自的默认分支：轻则回显 JDK 类名与 Jackson 解析细节，
     * 重则直接走 Servlet 默认错误页，响应体与项目约定的 {@code ResultMessage} 不一致。
     *
     * @param request 请求
     * @param e       入参异常
     * @return 参数异常响应
     */
    @ExceptionHandler({
        MissingServletRequestParameterException.class,
        MissingPathVariableException.class,
        HttpMessageNotReadableException.class,
        HandlerMethodValidationException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ResultMessage<Object> badRequestHandler(HttpServletRequest request, final Exception e) {
        String detail = describeBadRequest(e);
        log.warn(
                "请求参数异常[{}] type={} detail={}",
                request.getRequestURI(),
                e.getClass().getSimpleName(),
                detail);
        return ResultUtil.error(ResultCode.PARAMS_ERROR.code(), detail);
    }

    /**
     * 把入参类异常翻译成一句前端可直接展示的原因。
     *
     * <p>只吐参数名与校验说明，不带类型全名、不带堆栈、不带框架内部路径。
     *
     * @param e 入参异常
     * @return 可读原因
     */
    String describeBadRequest(Exception e) {
        if (e instanceof MissingServletRequestParameterException missing) {
            return "缺少必要参数：" + missing.getParameterName();
        }
        if (e instanceof MissingPathVariableException missing) {
            return "缺少路径参数：" + missing.getVariableName();
        }
        if (e instanceof HttpMessageNotReadableException) {
            return "请求体格式错误，无法解析";
        }
        if (e instanceof HandlerMethodValidationException invalid) {
            String messages = invalid.getParameterValidationResults().stream()
                    .flatMap(result -> result.getResolvableErrors().stream()
                            .map(error -> describeConstraint(result.getMethodParameter(), error)))
                    .filter(message -> !message.isEmpty())
                    .distinct()
                    .collect(Collectors.joining("；"));
            return messages.isEmpty() ? "参数校验未通过" : "参数校验未通过：" + messages;
        }
        return ResultCode.PARAMS_ERROR.message();
    }

    /**
     * 拼出「参数名 + 校验说明」，参数名缺失时只保留说明。
     *
     * @param parameter 方法参数
     * @param error     约束错误
     * @return 说明
     */
    private String describeConstraint(
            org.springframework.core.MethodParameter parameter, MessageSourceResolvable error) {
        String raw = error.getDefaultMessage();
        String message = raw == null ? "" : raw.trim();
        String name = parameter == null ? null : parameter.getParameterName();
        if (name == null || name.isEmpty()) {
            return message;
        }
        return message.isEmpty() ? name : name + " " + message;
    }

    /**
     * 请求方法不支持（例如对只接受 POST 的接口发了 GET）——HTTP 405。
     *
     * @param request 请求
     * @param e       异常
     * @return 405 响应
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ResponseBody
    public ResultMessage<Object> methodNotSupportedHandler(
            HttpServletRequest request, final HttpRequestMethodNotSupportedException e) {
        String supported = e.getSupportedMethods() == null ? "" : String.join(",", e.getSupportedMethods());
        String detail =
                supported.isEmpty() ? "请求方法不支持：" + e.getMethod() : "请求方法不支持：" + e.getMethod() + "，支持：" + supported;
        log.warn("请求方法不支持[{}] {}", request.getRequestURI(), detail);
        return ResultUtil.error(HttpStatus.METHOD_NOT_ALLOWED.value(), detail);
    }

    /**
     * 请求 Content-Type 不支持（例如该收 JSON 的接口发了 text/plain）——HTTP 415。
     *
     * @param request 请求
     * @param e       异常
     * @return 415 响应
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    @ResponseBody
    public ResultMessage<Object> mediaTypeNotSupportedHandler(
            HttpServletRequest request, final HttpMediaTypeNotSupportedException e) {
        String detail = "请求类型不支持：" + Objects.toString(e.getContentType(), "未知");
        log.warn("请求类型不支持[{}] {}", request.getRequestURI(), detail);
        return ResultUtil.error(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(), detail);
    }

    /**
     * 路径不存在——HTTP 404。
     *
     * <p>Spring Boot 3.2+ 对未匹配路由抛 {@link NoResourceFoundException}（checked），
     * 不处理会返回框架默认错误页；这里收敛成统一响应体，前端不必对两种错误结构分别解析。
     *
     * @param request 请求
     * @param e       异常
     * @return 404 响应
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public ResultMessage<Object> noResourceFoundHandler(HttpServletRequest request, final NoResourceFoundException e) {
        String path = request.getRequestURI();
        String detail = "接口不存在：" + (path.isEmpty() ? e.getResourcePath() : path);
        log.warn("接口不存在[{}] {}", request.getRequestURI(), detail);
        return ResultUtil.error(HttpStatus.NOT_FOUND.value(), detail);
    }

    /**
     * 拼接错误消息
     *
     * @param message       原始消息
     * @param appendMessage 需要拼接的消息
     * @return 拼接后的消息
     */
    private String appendErrorMessage(String message, String appendMessage) {

        // 这里的代码看起来有点乱，简单解释一下
        // 场景1：服务A，服务B=》
        // 服务A调用服务B=》
        // 服务B抛出异常{扩展消息}，拼接后成为{默认消息}：{扩展消息}
        // 异常被服务A捕获=》
        // 最终消息拼接过程中，当前方法体参数message是{默认消息}，参数appendMessage是服务A给的{默认消息}+{扩展消息}，最终会形成{默认消息}+{默认消息}+{扩展消息}
        // 场景2：只有服务A=》
        // 服务A抛出异常{扩展消息}=》
        // 当前方法体拼接{默认消息}：{扩展消息} 并输出返回。
        //
        // 总的来说，由于消息拼接是一个流式传递，由服务间传递，所以这里的消息可能存在A包含B，也可能出现B包含A，
        // 所以这里需要双重判定，A包含B=》返回A，B包含A=》返回B，否则返回拼接后的消息

        if (message.contains(appendMessage)) {
            return message;
        }
        if (appendMessage.contains(message)) {
            return appendMessage;
        }
        // 忽略默认错误信息，如果有其他错误消息体就不再返回默认的错误消息
        if (message.equals(ResultCode.ERROR.message())) {
            return appendMessage;
        }
        if (appendMessage.equals(ResultCode.ERROR.message())) {
            return message;
        }
        return Strings.format("{}-{}", message, appendMessage);
    }
}
