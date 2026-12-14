package cn.breeze.common.aop.interceptor;

import cn.breeze.cache.Cache;
import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.JsonUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class PreventDuplicateSubmissionsInterceptor {

    private final Cache<Object> cache;

    @Before("@annotation(preventDuplicateSubmissions)")
    public void interceptor(PreventDuplicateSubmissions preventDuplicateSubmissions) {

        try {
            String redisKey = getParams(preventDuplicateSubmissions.userIsolation());
            Long count = cache.incr(redisKey, preventDuplicateSubmissions.expire());
            log.debug("防重复提交：params-{},value-{}", redisKey, count);
            // 如果超过0或者设置的参数，则表示重复提交了
            if (count.intValue() > 0) {
                throw new ServiceException(ResultCode.LIMIT_ERROR);
            }
        }
        // 如果参数为空，则表示用户未登录，直接略过，不做处理
        catch (NullPointerException e) {
            return;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("防重复提交拦截器异常", e);
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    /**
     * 获取表单参数
     *
     * @param userIsolation 用户是否隔离
     * @return 计数器key
     */
    private String getParams(Boolean userIsolation) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            // 非 Web 上下文：没有「同一个请求」的概念，交给调用方跳过防重
            throw new IllegalStateException("当前上下文不是 Web 请求，跳过防重复提交");
        }
        HttpServletRequest request = servletAttributes.getRequest();
        StringBuilder stringBuilder = new StringBuilder();
        // 拼接请求地址
        stringBuilder.append(request.getRequestURI());

        // 参数不为空则拼接参数
        if (!request.getParameterMap().isEmpty()) {
            stringBuilder.append(JsonUtil.toSignValue(request.getParameterMap()));
        }
        // 用户隔离设置为开启，则选择当前用户（Boolean 可能为 null，按「不隔离」处理）
        if (Boolean.TRUE.equals(userIsolation)) {
            AuthUser authUser = UserContext.getCurrentUser();
            // 用户为空则发出警告，但不拼接，否则拼接用户id
            if (authUser == null) {
                log.warn("user isolation settings are on,but current user is null");
            }
            //           不为空则拼接用户id
            else {
                stringBuilder.append(authUser.getId());
            }
        }
        // 请求地址
        return stringBuilder.toString();
    }
}
