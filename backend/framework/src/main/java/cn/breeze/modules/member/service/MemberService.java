package cn.breeze.modules.member.service;

import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.token.Token;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.connect.entity.dto.ConnectAuthUser;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dto.ManagerMemberEditDTO;
import cn.breeze.modules.member.entity.dto.MemberAddDTO;
import cn.breeze.modules.member.entity.dto.MemberEditDTO;
import cn.breeze.modules.member.entity.vo.MemberSearchVO;
import cn.breeze.modules.member.entity.vo.MemberVO;
import cn.breeze.modules.member.entity.vo.QRCodeLoginSessionVo;
import cn.breeze.modules.member.entity.vo.QRLoginResultVo;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 客户业务层
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
public interface MemberService {

    /**
     * 按主键查询会员。
     *
     * @param id 主键
     * @return 会员，不存在时返回 null
     */
    Member getById(String id);

    /**
     * 按主键更新会员。
     *
     * @param member 会员
     * @return 是否成功
     */
    boolean updateById(Member member);

    /**
     * 按条件查询会员列表。
     *
     * @param wrapper 查询条件
     * @return 会员列表
     */
    List<Member> list(Wrapper<Member> wrapper);

    /**
     * 会员分页（条件由调用方构造）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    IPage<Member> page(IPage<Member> page, Wrapper<Member> wrapper);

    /**
     * 按条件查单条会员（多条时抛异常）。
     *
     * @param wrapper 查询条件
     * @return 会员，不存在时返回 null
     */
    Member getOne(Wrapper<Member> wrapper);

    /**
     * 按主键集合查会员。
     *
     * @param ids 会员主键集合
     * @return 会员列表
     */
    List<Member> listByIds(Collection<String> ids);
    /**
     * 默认密码
     */
    static String DEFAULT_PASSWORD = "111111";

    /**
     * 获取当前登录的用户信息
     *
     * @return 客户信息
     */
    Member getUserInfo();

    /**
     * 通过手机获取用户
     *
     * @param mobile 手机号
     * @return 操作状态
     */
    Member findByMobile(String mobile);

    boolean findByMobile(String uuid, String mobile);

    /**
     * 通过用户名获取用户
     *
     * @param username 用户名
     * @return 客户信息
     */
    Member findByUsername(String username);

    /**
     * 登录：用户名、密码登录
     *
     * @param username 用户名
     * @param password 密码
     * @return token
     */
    Token usernameLogin(String username, String password);

    /**
     * 商家登录：用户名、密码登录
     *
     * @param username 用户名
     * @param password 密码
     * @return token
     */
    Token usernameStoreLogin(String username, String password);

    /**
     * 商家登录：用户名、密码登录
     *
     * @param mobilePhone 用户名
     * @return token
     */
    Token mobilePhoneStoreLogin(String mobilePhone);

    /**
     * 注册：手机号、验证码登录
     *
     * @param mobilePhone 手机号
     * @return token
     */
    Token mobilePhoneLogin(String mobilePhone);

    /**
     * 修改客户信息
     *
     * @param memberEditDTO 客户修改信息
     * @return 修改后的客户
     */
    Member editOwn(MemberEditDTO memberEditDTO);

    /**
     * 修改用户密码
     *
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    Member modifyPass(String oldPassword, String newPassword);

    /**
     * 注册客户
     *
     * @param userName    客户
     * @param password    密码
     * @param mobilePhone mobilePhone
     * @return 处理结果
     */
    Token register(String userName, String password, String mobilePhone);

    /**
     * 注册客户（支持分享码）
     *
     * @param userName 客户
     * @param password 密码
     * @param mobilePhone 手机号
     * @param shareCode 分享码
     * @return 处理结果
     */
    Token register(String userName, String password, String mobilePhone, String shareCode);

    /**
     * 是否可以初始化密码
     *
     * @return
     */
    boolean canInitPass();

    /**
     * 初始化密码
     *
     * @param password 密码
     * @return 操作结果
     */
    void initPass(String password);

    /**
     * 注销账号
     *
     * @return 操作结果
     */
    void cancellation();
    /**
     * 修改当前客户的手机号
     *
     * @param mobile 手机号
     * @return 操作结果
     */
    boolean changeMobile(String mobile);

    /**
     * 修改用户手机号
     * @param memberId 客户ID
     * @param mobile 手机号
     * @return
     */
    boolean changeMobile(String memberId, String mobile);

    /**
     * 通过手机号修改密码
     *
     * @param mobile   手机号
     * @param password 密码
     * @return
     */
    boolean resetByMobile(String mobile, String password);

    /**
     * 后台-添加客户
     *
     * @param memberAddDTO 客户
     * @return 客户
     */
    Member addMember(MemberAddDTO memberAddDTO);

    /**
     * 若客户尚未绑定等级，按当前经验写入对应/默认客户等级。
     *
     * @param member 客户
     */
    void assignDefaultMemberGradeIfAbsent(Member member);

    /**
     * 后台-修改客户
     *
     * @param managerMemberEditDTO 后台修改客户参数
     * @return 客户
     */
    Member updateMember(ManagerMemberEditDTO managerMemberEditDTO);

    /**
     * 获取客户分页
     *
     * @param memberSearchVO 客户搜索VO
     * @param page           分页
     * @return 客户分页
     */
    IPage<MemberVO> getMemberPage(MemberSearchVO memberSearchVO, PageVO page);

    /**
     * 分页查询回收站中的客户
     *
     * @param mobile 手机号，模糊匹配，可为空
     * @param page   分页参数
     * @return 已删除客户分页
     */
    IPage<Member> getRecycleMemberPage(String mobile, PageVO page);

    /**
     * 从回收站恢复客户，将删除标志置回未删除
     *
     * @param id 客户ID
     * @return 是否恢复成功
     */
    boolean restoreMember(String id);

    /**
     * 彻底删除回收站客户（物理删除，不可恢复）
     *
     * @param id 客户ID
     * @return 是否删除成功
     */
    boolean purgeMember(String id);

    //    /**
    //     * 一键注册客户
    //     *
    //     * @return
    //     */
    //    Token autoRegister();

    /**
     * 一键注册客户
     *
     * @param authUser 联合登录用户
     * @return Token
     */
    Member autoRegister(ConnectAuthUser authUser);

    /**
     * 刷新token
     *
     * @param refreshToken
     * @return Token
     */
    Token refreshToken(String refreshToken);

    /**
     * 刷新token
     *
     * @param refreshToken
     * @return Token
     */
    Token refreshStoreToken(String refreshToken);

    /**
     * 客户积分变动
     *
     * @param point    变动积分
     * @param type     是否增加积分 INCREASE 增加  REDUCE 扣减
     * @param memberId 客户id
     * @param content  变动日志
     * @return 操作结果
     */
    Boolean updateMemberPoint(Long point, String type, String memberId, String content);

    /**
     * 客户积分变动（带来源）
     *
     * @param point       变动积分
     * @param type        是否增加积分 INCREASE 增加  REDUCE 扣减
     * @param memberId    客户id
     * @param content     变动日志
     * @param pointSource 积分来源 {@link cn.breeze.modules.member.entity.enums.PointSourceEnum}
     * @return 操作结果
     */
    Boolean updateMemberPoint(Long point, String type, String memberId, String content, String pointSource);

    /**
     * 修改客户状态
     *
     * @param memberIds 客户id集合
     * @param status    状态
     * @return 修改结果
     */
    Boolean updateMemberStatus(List<String> memberIds, Boolean status);

    /**
     * 根据条件查询客户总数
     *
     * @param memberSearchVO
     * @return 客户总数
     */
    long getMemberNum(MemberSearchVO memberSearchVO);

    /**
     * 获取指定客户数据
     *
     * @param columns   指定获取的列
     * @param memberIds 客户ids
     * @return 指定客户数据
     */
    List<Map<String, Object>> listFieldsByMemberIds(String columns, List<String> memberIds);

    /**
     * 登出
     *
     * @param userEnums token角色类型
     */
    void logout(UserEnums userEnums);

    /**
     * 登出
     *
     * @param userId 用户id
     */
    void logout(String userId);

    /**
     * 修改客户是否拥有店铺
     *
     * @param haveStore 是否拥有店铺
     * @param storeId   店铺id
     * @param memberIds 客户id
     * @return
     */
    void updateHaveShop(Boolean haveStore, String storeId, List<String> memberIds);

    /**
     * 重置客户密码为123456
     *
     * @param ids 客户id
     */
    void resetPassword(List<String> ids);

    /**
     * 吊销会员及其关联角色的所有有效令牌缓存（包含买家端和商家端会话）
     *
     * @param memberIds 会员ID集合
     */
    void revokeMemberTokens(List<String> memberIds);

    /**
     * 更新客户登录时间为最新时间
     *
     * @param memberId 客户id
     * @return 是否更新成功
     */
    boolean updateMemberLoginTime(String memberId);

    /**
     * 获取用户VO
     * @param id 客户id
     * @return 用户VO
     */
    MemberVO getMember(String id);

    QRCodeLoginSessionVo createPcSession();

    Object appScanner(String token);

    boolean appSConfirm(String token, Integer code);

    QRLoginResultVo loginWithSession(String token);
}
