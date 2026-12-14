package cn.breeze.modules.permission.service;

import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.token.Token;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.permission.entity.dos.AdminUser;
import cn.breeze.modules.permission.entity.dto.AdminUserDTO;
import cn.breeze.modules.permission.entity.vo.AdminUserVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import org.springframework.cache.annotation.CacheConfig;

/**
 * 用户业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:42 下午
 */
@CacheConfig(cacheNames = "{adminuser}")
public interface AdminUserService {

    /**
     * 按主键查询管理员。
     *
     * @param id 主键
     * @return 管理员，不存在时返回 null
     */
    AdminUser getById(String id);

    /**
     * 按主键更新管理员。
     *
     * @param adminUser 管理员
     * @return 是否成功
     */
    boolean updateById(AdminUser adminUser);

    /**
     * 获取管理员分页
     *
     * @param initPage
     * @param initWrapper
     * @return
     */
    IPage<AdminUserVO> adminUserPage(Page<AdminUser> initPage, QueryWrapper<AdminUser> initWrapper);

    /**
     * 多条件分页获取用户列表（由 service 内部构造查询条件）
     *
     * @param adminUserDTO 查询参数
     * @param searchVO 查询条件
     * @param pageVO 分页参数
     * @return 分页结果
     */
    IPage<AdminUserVO> adminUserPage(AdminUserDTO adminUserDTO, SearchVO searchVO, PageVO pageVO);

    /**
     * 通过用户名获取用户
     *
     * @param username
     * @return
     */
    AdminUser findByUsername(String username);

    /**
     * 更新管理员
     *
     * @param adminUser
     * @param roles
     * @return
     */
    boolean updateAdminUser(AdminUser adminUser, List<String> roles);

    /**
     * 修改管理员密码
     *
     * @param password
     * @param newPassword
     */
    void editPassword(String password, String newPassword);

    /**
     * 重置密码
     *
     * @param ids id集合
     */
    void resetPassword(List<String> ids);

    /**
     * 新增管理员
     *
     * @param adminUser
     * @param roles
     */
    void saveAdminUser(AdminUserDTO adminUser, List<String> roles);

    /**
     * 彻底删除
     *
     * @param ids
     */
    void deleteCompletely(List<String> ids);

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return token
     */
    Token login(String username, String password);

    /**
     * 刷新token
     *
     * @param refreshToken
     * @return token
     */
    Token refreshToken(String refreshToken);

    /**
     * 登出
     *
     * @param userEnums token角色类型
     */
    void logout(UserEnums userEnums);

    /**
     * 登出
     *
     * @param adminUserIds 用户id
     */
    void logout(List<String> adminUserIds);
}
