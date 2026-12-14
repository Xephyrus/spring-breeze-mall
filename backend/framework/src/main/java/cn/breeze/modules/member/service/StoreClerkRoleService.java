package cn.breeze.modules.member.service;

import cn.breeze.modules.member.entity.dos.StoreClerkRole;
import java.util.List;

/**
 * 店铺店员角色业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:46 下午
 */
public interface StoreClerkRoleService {

    /**
     * 批量保存店员角色关联。
     *
     * @param storeClerkRoles 关联列表
     * @return 是否全部成功
     */
    boolean saveBatch(List<StoreClerkRole> storeClerkRoles);

    /**
     * 根据用户查看拥有的角色
     *
     * @param clerkId 店员id
     * @return
     */
    List<StoreClerkRole> listByUserId(String clerkId);

    /**
     * 根据店员id查看角色
     *
     * @param clerkId 店员id
     * @return
     */
    List<String> listId(String clerkId);

    /**
     * 更新用户拥有的角色
     *
     * @param clerkId         店员id
     * @param storeClerkRoles 角色权限
     */
    void updateClerkRole(String clerkId, List<StoreClerkRole> storeClerkRoles);
}
