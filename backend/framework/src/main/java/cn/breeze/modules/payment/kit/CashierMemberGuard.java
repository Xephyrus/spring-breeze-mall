package cn.breeze.modules.payment.kit;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Strings;

/**
 * 收银台查询 / 发起支付时的买家归属校验。
 * <p>
 * 支付异步通知不走本校验；tradeDetail / pay / result 必须登录且只能操作本人单据，
 * 避免仅凭 SN 匿名或越权读取金额与商品明细。
 */
public final class CashierMemberGuard {

    private CashierMemberGuard() {}

    /**
     * 要求当前登录买家与单据 memberId 一致；未登录或越权一律拒绝。
     *
     * @param memberId 单据所属买家 ID
     */
    public static void requireOwnedByCurrentMember(String memberId) {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || Strings.isBlank(user.getId())) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        if (Strings.isBlank(memberId) || !user.getId().equals(memberId)) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
    }
}
