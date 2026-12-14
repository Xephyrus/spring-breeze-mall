package cn.breeze.common.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 权限匹配路径规整测试。
 *
 * <p>背景：管理端/商家端权限校验拿 `request.getRequestURI()`（原始路径），
 * 而 Spring 分发用的是容器规整后的路径。两者不一致时，
 * `PUT /manager/goods/%2e%2e/passport/user/editPassword` 这类变形路径
 * 可能匹配到 `/manager/goods*` 的宽松权限，却实际执行用户密码修改。
 *
 * @author Bulishi
 */
class PermissionPathCheckerTest {

    @Test
    @DisplayName("正常路径原样放行")
    void normalPathsPass() {
        assertEquals("/manager/goods/goods", PermissionPathChecker.check("/manager/goods/goods"));
        assertEquals("/store/order/123456789", PermissionPathChecker.check("/store/order/123456789"));
        assertEquals(
                "/manager/order/order/S202612010001",
                PermissionPathChecker.check("/manager/order/order/S202612010001"));
    }

    @Test
    @DisplayName("编码的点/斜杠/反斜杠被拒绝")
    void encodedSeparatorsRejected() {
        assertRejected("/manager/goods/%2e%2e/passport/user/editPassword");
        assertRejected("/manager/goods/%2E%2E/passport/user/editPassword");
        assertRejected("/manager/goods%2fpassport/user");
        assertRejected("/manager/goods%5cpassport/user");
    }

    @Test
    @DisplayName("目录穿越与连续斜杠被拒绝")
    void traversalAndDoubleSlashRejected() {
        assertRejected("/manager/goods/../passport/user/editPassword");
        assertRejected("/manager//passport/user");
        assertRejected("/manager/goods/..");
    }

    @Test
    @DisplayName("反斜杠路径被拒绝")
    void backslashRejected() {
        assertRejected("/manager\\goods\\passport");
    }

    @Test
    @DisplayName("空路径被拒绝")
    void emptyRejected() {
        assertRejected(null);
        assertRejected("");
    }

    private void assertRejected(String uri) {
        ServiceException exception = assertThrows(ServiceException.class, () -> PermissionPathChecker.check(uri));
        assertEquals(ResultCode.USER_AUTHORITY_ERROR, exception.getResultCode());
    }
}
