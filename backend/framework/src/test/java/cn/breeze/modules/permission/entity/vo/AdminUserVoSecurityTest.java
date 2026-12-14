package cn.breeze.modules.permission.entity.vo;

import static org.junit.jupiter.api.Assertions.assertFalse;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.permission.entity.dos.AdminUser;
import org.junit.jupiter.api.Test;

/**
 * 管理员视图不得泄露密码哈希。
 *
 * <p>回归背景：`AdminUserVO` 曾经 `extends AdminUser`，管理端用户列表会把
 * `password`（BCrypt 哈希）一起序列化出去。改成扁平 VO 后，用 JSON 断言把它钉住。
 *
 * @author Bulishi
 */
class AdminUserVoSecurityTest {

    @Test
    void adminUserVoMustNotSerializePassword() {
        AdminUser user = new AdminUser();
        user.setId("admin-1");
        user.setUsername("admin");
        user.setNickName("管理员");
        user.setMobile("13800001111");
        user.setPassword("$2a$10$super-secret-bcrypt-hash");

        AdminUserVO vo = new AdminUserVO(user);
        String json = JsonUtil.toJson(vo);

        assertFalse(json.contains("super-secret-bcrypt-hash"), "响应里不应出现密码哈希");
        assertFalse(json.contains("password"), "响应里不应出现 password 字段");
    }
}
