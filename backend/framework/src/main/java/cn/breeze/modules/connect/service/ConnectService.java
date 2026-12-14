package cn.breeze.modules.connect.service;

import cn.breeze.cache.CachePrefix;
import cn.breeze.common.security.token.Token;
import cn.breeze.modules.connect.entity.Connect;
import cn.breeze.modules.connect.entity.dto.ConnectAuthUser;
import cn.breeze.modules.connect.entity.dto.WechatMPLoginParams;
import cn.breeze.modules.member.entity.dto.ConnectQueryDTO;
import java.util.List;

/**
 * 联合登录接口
 *
 * @author Chopper
 */
public interface ConnectService {

    /**
     * 新增绑定（导入分销员时补绑定用）。
     *
     * @param connect 绑定
     * @return 是否成功
     */
    boolean save(Connect connect);

    /**
     * 按主键更新绑定。
     *
     * @param connect 绑定
     * @return 是否成功
     */
    boolean updateById(Connect connect);

    /**
     * 判断会员是否已绑定某渠道第三方账号。
     *
     * @param userId    会员主键
     * @param unionType 绑定类型
     * @return 是否已绑定
     */
    boolean isBound(String userId, String unionType);

    /**
     * 批量查多个会员在某渠道的绑定（导出时一次性预加载 openid）。
     *
     * @param userIds   会员主键集合
     * @param unionType 绑定类型
     * @return 绑定列表
     */
    List<Connect> listByUserIdsAndType(java.util.Collection<String> userIds, String unionType);

    /**
     * 联合登录cookie 常量
     */
    String CONNECT_COOKIE = "CONNECT_COOKIE";
    /**
     * 联合登录cookie 常量
     */
    String CONNECT_TYPE = "CONNECT_TYPE";

    /**
     * 联合登录对象直接登录
     *
     * @param authUser 第三方登录返回封装类
     * @param uuid     用户uuid
     * @return token
     */
    Token unionLoginCallback(ConnectAuthUser authUser, String uuid);

    /**
     * 绑定
     *
     * @param unionId
     * @param type
     * @return
     */
    void bind(String unionId, String type);

    /**
     * 解绑
     *
     * @param type
     */
    void unbind(String type);

    /**
     * 已绑定列表
     *
     * @return
     */
    List<String> bindList();

    /**
     * 联合登录缓存key生成
     * 这个方法返回的key从缓存中可以获取到redis中记录到客户信息，有效时间30分钟
     *
     * @param type 联合登录类型
     * @param uuid 联合登录uuid
     * @return 返回KEY
     */
    static String cacheKey(String type, String uuid) {
        return CachePrefix.CONNECT_AUTH.getPrefix() + type + uuid;
    }

    /**
     * 微信一键登录
     * 小程序自动登录 没有账户自动注册
     *
     * @param params 微信小程序登录参数
     * @return token
     */
    Token miniProgramAutoLogin(WechatMPLoginParams params);

    /**
     * 根据查询dto获取查询对象
     *
     * @param connectQueryDTO
     * @return
     */
    Connect queryConnect(ConnectQueryDTO connectQueryDTO);

    /**
     * 根据客户id删除记录
     *
     * @param userId 客户id
     */
    void deleteByMemberId(String userId);

    /**
     * 绑定第三方平台用户
     * @param userId 用户ID
     * @param unionId 第三方平台用户ID
     * @param type 平台类型
     */
    void loginBindUser(String userId, String unionId, String type);
}
