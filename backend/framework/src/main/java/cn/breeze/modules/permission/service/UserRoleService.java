package cn.breeze.modules.permission.service;

import cn.breeze.modules.permission.entity.dos.UserRole;
import java.util.List;

/**
 * 管理员业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:46 下午
 */
public interface UserRoleService {

    /**
     * 根据用户查看拥有的角色
     *
     * @param userId
     * @return
     */
    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 关系，不存在时返回 null
     */
    UserRole getById(String id);

    List<UserRole> listByUserId(String userId);

    /**
     * 根据用户查看拥有的角色
     *
     * @param userId
     * @return
     */
    List<String> listId(String userId);

    /**
     * 更新用户拥有的角色
     *
     * @param userId    角色
     * @param userRoles 角色权限
     */
    void updateUserRole(String userId, List<UserRole> userRoles);
}
