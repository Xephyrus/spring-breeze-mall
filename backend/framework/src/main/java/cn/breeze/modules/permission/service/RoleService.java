package cn.breeze.modules.permission.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.permission.entity.dos.Role;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;

/**
 * 角色业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:45 下午
 */
public interface RoleService {

    /**
     * 查询全部角色。
     *
     * @return 角色列表
     */
    List<Role> list();

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 角色，不存在时返回 null
     */
    Role getById(String id);

    /**
     * 新增角色。
     *
     * @param role 角色
     * @return 是否成功
     */
    boolean save(Role role);

    /**
     * 按主键更新。
     *
     * @param role 角色
     * @return 是否成功
     */
    boolean updateById(Role role);

    /**
     * 获取默认角色
     *
     * @param defaultRole
     * @return
     */
    List<Role> findByDefaultRole(Boolean defaultRole);

    /**
     * 批量删除角色
     * @param roleIds
     */
    void deleteRoles(List<String> roleIds);

    /**
     * 角色分页查询
     *
     * @param pageVO 分页参数
     * @param role 查询参数
     * @return 分页结果
     */
    Page<Role> getRolePage(PageVO pageVO, Role role);
}
