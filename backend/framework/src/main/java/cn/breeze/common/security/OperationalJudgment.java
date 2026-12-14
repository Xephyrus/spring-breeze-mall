package cn.breeze.common.security;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import java.util.Objects;
import java.util.function.Function;

/**
 * 全局统一判定是否可操作某属性。
 *
 * <p>归属判断依赖「会员 ID / 店铺 ID」两个属性。早期实现用 {@code BeanUtil.getFieldValueByName("memberId", obj)}
 * 反射取值：**字段名写错时反射失败、返回 null，判定结果变成"不是你的"，看似拒绝实则是 bug 被掩盖**；
 * 更糟的是实体改名后编译不报错，权限判断悄悄失效。
 *
 * <p>现在要求调用方显式传入取值函数（`o -> o.getMemberId()`）：类型错误、方法不存在都会编译失败，
 * 权限判断不再依赖字符串。
 *
 * @author Chopper
 * @version v1.0
 * 2020-08-20 18:07
 */
public class OperationalJudgment {

    private OperationalJudgment() {}

    /**
     * 判定对象是否属于当前登录用户。
     *
     * @param object          判定的对象
     * @param memberIdGetter  会员 ID 取值函数
     * @param storeIdGetter   店铺 ID 取值函数
     * @param <T>             判定处理对象
     * @return 返回判定本身，防止多次查询对象
     */
    public static <T> T judgment(
            T object, Function<? super T, String> memberIdGetter, Function<? super T, String> storeIdGetter) {
        // 防御性校验：目标对象为空时直接拒绝访问
        if (object == null) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        AuthUser tokenUser = Objects.requireNonNull(UserContext.getCurrentUser());
        switch (tokenUser.getRole()) {
            case MANAGER:
                return object;
            case MEMBER:
                if (Objects.equals(tokenUser.getId(), memberIdGetter.apply(object))) {
                    return object;
                }
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            case STORE:
                if (Objects.equals(tokenUser.getStoreId(), storeIdGetter.apply(object))) {
                    return object;
                }
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            default:
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
    }
}
