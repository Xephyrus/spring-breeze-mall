package cn.breeze.modules.member.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.event.TransactionCommitSendMQEvent;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.security.support.LoginFailLimitSupport;
import cn.breeze.common.security.token.Token;
import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.sensitive.SensitiveWordsHelper;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.message.MessageSendCallbackBuilder;
import cn.breeze.modules.connect.entity.dto.ConnectAuthUser;
import cn.breeze.modules.connect.support.ConnectBindingSupport;
import cn.breeze.modules.member.aop.annotation.PointLogPoint;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberGrade;
import cn.breeze.modules.member.entity.dto.*;
import cn.breeze.modules.member.entity.enums.PointTypeEnum;
import cn.breeze.modules.member.entity.vo.MemberSearchVO;
import cn.breeze.modules.member.entity.vo.MemberVO;
import cn.breeze.modules.member.entity.vo.QRCodeLoginSessionVo;
import cn.breeze.modules.member.entity.vo.QRLoginResultVo;
import cn.breeze.modules.member.event.MemberRegisterEvent;
import cn.breeze.modules.member.mapper.MemberMapper;
import cn.breeze.modules.member.repository.MemberRepository;
import cn.breeze.modules.member.service.MemberGradeService;
import cn.breeze.modules.member.service.MemberGroupService;
import cn.breeze.modules.member.service.MemberGroupUserService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.member.support.MemberAccountSupport;
import cn.breeze.modules.member.support.MemberConnectSupport;
import cn.breeze.modules.member.support.MemberManageSupport;
import cn.breeze.modules.member.support.MemberQrCodeLoginSupport;
import cn.breeze.modules.member.support.MemberSecuritySupport;
import cn.breeze.modules.member.token.MemberTokenGenerate;
import cn.breeze.modules.member.token.StoreTokenGenerate;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import cn.breeze.modules.store.service.StoreService;
import cn.breeze.mybatis.util.PageUtil;
import cn.breeze.rocketmq.tags.MemberTagsEnum;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 客户接口业务层实现
 *
 * @author Chopper
 * @since 2021-03-29 14:10:16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    /**
     * 客户token
     */
    private final MemberTokenGenerate memberTokenGenerate;
    /**
     * 商家token
     */
    private final StoreTokenGenerate storeTokenGenerate;
    /**
     * 店铺
     */
    private final StoreService storeService;
    /**
     * RocketMQ 配置
     */
    private final RocketmqCustomProperties rocketmqCustomProperties;

    private final BreezeMessageTemplate breezeMessageTemplate;

    private final ApplicationEventPublisher applicationEventPublisher;
    /**
     * 缓存
     */
    private final Cache<Object> cache;

    private final LoginFailLimitSupport loginFailLimitSupport;

    private final MemberGradeService memberGradeService;

    private final MemberQrCodeLoginSupport memberQrCodeLoginSupport;

    private final MemberConnectSupport memberConnectSupport;

    private final MemberManageSupport memberManageSupport;

    private final MemberSecuritySupport memberSecuritySupport;

    private final MemberAccountSupport memberAccounts;

    private final ConnectBindingSupport connectBindings;

    private final MemberGroupUserService memberGroupUserService;

    private final MemberGroupService memberGroupService;

    private final MemberRepository memberRepository;

    /**
     * 仅转发给会员管理支撑类做自定义 SQL，业务代码不直接拼 SQL。
     */
    private final MemberMapper memberMapper;

    @Override
    public Member getById(String id) {
        return memberRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(Member member) {
        return memberRepository.updateById(member);
    }

    @Override
    public List<Member> list(Wrapper<Member> wrapper) {
        return memberRepository.listMatching(wrapper);
    }

    @Override
    public IPage<Member> page(IPage<Member> page, Wrapper<Member> wrapper) {
        return memberRepository.pageMatching(page, wrapper);
    }

    @Override
    public Member getOne(Wrapper<Member> wrapper) {
        return memberRepository.findOneMatching(wrapper).orElse(null);
    }

    @Override
    public List<Member> listByIds(Collection<String> ids) {
        return memberRepository.listByIds(ids);
    }

    @Override
    public Member findByUsername(String userName) {
        return memberRepository.findByUsername(userName).orElse(null);
    }

    @Override
    public Member getUserInfo() {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser != null) {
            Member member = this.findByUsername(tokenUser.getUsername());
            if (member != null && !member.getDisabled()) {
                throw new ServiceException(ResultCode.USER_STATUS_ERROR);
            }
            return member;
        }
        throw new ServiceException(ResultCode.USER_NOT_LOGIN);
    }

    @Override
    public Member findByMobile(String mobile) {
        return memberAccounts.findByMobile(mobile);
    }

    @Override
    public boolean findByMobile(String uuid, String mobile) {
        Member member = memberRepository.findByMobile(mobile).orElse(null);
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_PHONE);
        }
        cache.put(CachePrefix.FIND_MOBILE + uuid, mobile, 300L);
        return true;
    }

    @Override
    public Token usernameLogin(String username, String password) {
        loginFailLimitSupport.checkLoginLock(UserEnums.MEMBER, username);
        Member member = this.findMember(username);
        // 判断用户是否存在
        if (member == null || !member.getDisabled()) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        // 判断密码是否输入正确
        if (!new BCryptPasswordEncoder().matches(password, member.getPassword())) {
            loginFailLimitSupport.recordPasswordFail(UserEnums.MEMBER, username);
        }
        loginFailLimitSupport.clearLoginFail(UserEnums.MEMBER, username);
        loginBindUser(member);
        return memberTokenGenerate.createToken(member, false);
    }

    @Override
    public void resetPassword(List<String> ids) {
        memberAccounts.resetPassword(ids);
    }

    @Override
    public void updateHaveShop(Boolean haveStore, String storeId, List<String> memberIds) {
        memberAccounts.updateHaveShop(haveStore, storeId, memberIds);
    }

    @Override
    public Token usernameStoreLogin(String username, String password) {
        loginFailLimitSupport.checkLoginLock(UserEnums.STORE, username);
        Member member = this.findMember(username);
        // 判断用户是否存在
        if (member == null || !member.getDisabled()) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        // 判断密码是否输入正确
        if (!new BCryptPasswordEncoder().matches(password, member.getPassword())) {
            loginFailLimitSupport.recordPasswordFail(UserEnums.STORE, username);
        }
        loginFailLimitSupport.clearLoginFail(UserEnums.STORE, username);
        // 对店铺状态的判定处理
        return checkMemberStore(member);
    }

    @Override
    public Token mobilePhoneStoreLogin(String mobilePhone) {
        Member member = this.findMember(mobilePhone);
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        loginBindUser(member);
        return checkMemberStore(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Member autoRegister(ConnectAuthUser authUser) {
        return getMemberConnectSupport().autoRegister(authUser, this::registerHandler);
    }

    @Override
    public Token refreshToken(String refreshToken) {
        return memberTokenGenerate.refreshToken(refreshToken);
    }

    @Override
    public Token refreshStoreToken(String refreshToken) {
        return storeTokenGenerate.refreshToken(refreshToken);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Token mobilePhoneLogin(String mobilePhone) {
        Member member = memberRepository.findByMobileWithoutThrow(mobilePhone).orElse(null);
        // 如果手机号不存在则自动注册用户
        if (member == null) {
            member = new Member(mobilePhone, SnowFlake.getIdStr(), mobilePhone);
            registerHandler(member);
        }
        // 判断用户是否有效
        if (Boolean.FALSE.equals(member.getDisabled()) || Boolean.TRUE.equals(member.getDeleteFlag())) {
            throw new ServiceException(ResultCode.USER_STATUS_ERROR);
        }
        loginBindUser(member);
        return memberTokenGenerate.createToken(member, false);
    }

    @Transactional(rollbackFor = Exception.class)
    public void registerHandler(Member member) {
        member.setId(SnowFlake.getIdStr());
        // 新客户默认写入客户等级（按经验值匹配，无匹配则取默认等级）
        assignDefaultMemberGradeIfAbsent(member);
        // 保存客户
        memberRepository.insert(member);
        UserContext.settingInviter(member.getId(), cache);
        // 发送客户注册信息
        applicationEventPublisher.publishEvent(new TransactionCommitSendMQEvent(
                "new member register",
                rocketmqCustomProperties.getMemberTopic(),
                MemberTagsEnum.MEMBER_REGISTER.name(),
                member));
    }

    @Override
    public void assignDefaultMemberGradeIfAbsent(Member member) {
        if (member == null || Strings.isNotBlank(member.getGradeId())) {
            return;
        }
        if (memberGradeService != null) {
            MemberGrade grade = memberGradeService.getCurrentGradeByExperience(
                    member.getExperience() == null ? 0L : member.getExperience());
            if (grade != null) {
                member.setGradeId(grade.getId());
            }
        }
    }

    @Override
    public Member editOwn(MemberEditDTO memberEditDTO) {
        // 过滤客户昵称敏感词
        if (Strings.isNotBlank(memberEditDTO.getNickName())) {
            memberEditDTO.setNickName(
                    SensitiveWordsHelper.filter(SensitiveFilterScene.MEMBER, memberEditDTO.getNickName()));
        }
        // 查询客户信息
        Member member = this.findByUsername(
                Objects.requireNonNull(UserContext.getCurrentUser()).getUsername());
        // 传递修改客户信息
        MemberConvertMapper.INSTANCE.applyMemberEdit(memberEditDTO, member);
        // 修改客户
        memberRepository.updateById(member);
        String destination = rocketmqCustomProperties.getMemberTopic() + ":" + MemberTagsEnum.MEMBER_INFO_EDIT.name();
        // 发送订单变更mq消息
        breezeMessageTemplate.asyncSend(destination, member, MessageSendCallbackBuilder.commonCallback());
        return member;
    }

    @DemoSite
    @Override
    public Member modifyPass(String oldPassword, String newPassword) {
        return getMemberSecuritySupport().modifyPass(this, oldPassword, newPassword);
    }

    @Override
    public boolean canInitPass() {
        return getMemberSecuritySupport().canInitPass(this);
    }

    @Override
    public void initPass(String password) {
        getMemberSecuritySupport().initPass(this, password);
    }

    @Override
    public void cancellation() {
        getMemberSecuritySupport().cancellation(this);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Token register(String userName, String password, String mobilePhone) {
        return register(userName, password, mobilePhone, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Token register(String userName, String password, String mobilePhone, String shareCode) {
        // 检测客户信息
        checkMember(userName, mobilePhone);
        // 设置客户信息
        Member member = new Member(userName, new BCryptPasswordEncoder().encode(password), mobilePhone);
        // 注册成功后用户自动登录
        registerHandler(member);
        // 发布客户注册事件，解耦绑定分享邀请来源等后续处理逻辑
        applicationEventPublisher.publishEvent(new MemberRegisterEvent(this, member, shareCode));
        return memberTokenGenerate.createToken(member, false);
    }

    @Override
    public boolean changeMobile(String mobile) {
        return getMemberSecuritySupport().changeMobile(this, mobile);
    }

    @Override
    public boolean changeMobile(String memberId, String mobile) {
        return getMemberSecuritySupport().changeMobile(this, memberId, mobile);
    }

    @Override
    public boolean resetByMobile(String uuid, String password) {
        return getMemberSecuritySupport().resetByMobile(this, uuid, password);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Member addMember(MemberAddDTO memberAddDTO) {
        checkMember(memberAddDTO.getUsername(), memberAddDTO.getMobile());
        Member member = new Member(
                memberAddDTO.getUsername(),
                new BCryptPasswordEncoder().encode(memberAddDTO.getPassword()),
                memberAddDTO.getMobile());
        registerHandler(member);
        return member;
    }

    @Override
    public Member updateMember(ManagerMemberEditDTO managerMemberEditDTO) {
        return getMemberManageSupport().updateMember(this, managerMemberEditDTO);
    }

    @Override
    public IPage<MemberVO> getMemberPage(MemberSearchVO memberSearchVO, PageVO page) {
        return getMemberManageSupport().getMemberPage(memberMapper, memberSearchVO, page);
    }

    @Override
    public IPage<Member> getRecycleMemberPage(String mobile, PageVO page) {
        return memberRepository.pageDeletedMember(PageUtil.initPage(page), mobile);
    }

    @Override
    public boolean restoreMember(String id) {
        return memberRepository.restoreDeletedMember(id);
    }

    @Override
    public boolean purgeMember(String id) {
        return memberRepository.purgeDeletedMember(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateMemberPoint(Long point, String type, String memberId, String content) {
        return updateMemberPoint(
                point, type, memberId, content, cn.breeze.modules.member.entity.enums.PointSourceEnum.UNKNOWN.name());
    }

    @Override
    @PointLogPoint
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateMemberPoint(Long point, String type, String memberId, String content, String pointSource) {
        // 积分变动复用抽奖事务持有的会员行锁，避免并发增减覆盖余额。
        Member member = memberRepository.lockPointMember(memberId).orElse(null);
        if (member != null) {
            long currentPoint;
            long totalPoint = member.getTotalPoint();
            if (type.equals(PointTypeEnum.INCREASE.name())) {
                currentPoint = member.getPoint() + point;
                totalPoint = totalPoint + point;
            } else {
                // 扣减时余额必须够：不够就返回 false，由调用方回滚整笔下单。
                // 以前是「不足就扣到 0 并返回成功」，两个并发订单各自把余额清零后
                // 都能拿到积分抵扣，等于积分超支。
                if (member.getPoint() < point) {
                    log.warn("会员[{}]积分不足，扣减失败：需要 {}，当前 {}", memberId, point, member.getPoint());
                    return false;
                }
                currentPoint = member.getPoint() - point;
            }
            member.setPoint(currentPoint);
            member.setTotalPoint(totalPoint);
            boolean result = memberRepository.updateById(member);
            if (result) {
                MemberPointMessage memberPointMessage = new MemberPointMessage();
                memberPointMessage.setPoint(point);
                memberPointMessage.setType(type);
                memberPointMessage.setMemberId(memberId);
                applicationEventPublisher.publishEvent(new TransactionCommitSendMQEvent(
                        "update member point",
                        rocketmqCustomProperties.getMemberTopic(),
                        MemberTagsEnum.MEMBER_POINT_CHANGE.name(),
                        memberPointMessage));
                return true;
            }
            return false;
        }
        throw new ServiceException(ResultCode.USER_NOT_EXIST);
    }

    @Override
    public Boolean updateMemberStatus(List<String> memberIds, Boolean status) {
        if (Boolean.FALSE.equals(status)) {
            disableMemberLogout(memberIds);
        }
        return memberRepository.updateDisabledByIds(memberIds, status) > 0;
    }

    @Override
    public long getMemberNum(MemberSearchVO memberSearchVO) {
        return getMemberManageSupport().getMemberNum(memberMapper, memberSearchVO);
    }

    @Override
    public List<Map<String, Object>> listFieldsByMemberIds(String columns, List<String> memberIds) {
        return getMemberManageSupport().listFieldsByMemberIds(memberMapper, columns, memberIds);
    }

    @Override
    public void logout(UserEnums userEnums) {
        String currentUserToken = UserContext.getCurrentUserToken();
        AuthUser authUser = UserContext.getAuthUser(currentUserToken);
        if (Strings.isNotEmpty(currentUserToken)) {
            cache.remove(CachePrefix.ACCESS_TOKEN.getPrefix(userEnums, authUser.getId()) + currentUserToken);
            cache.vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(userEnums, authUser.getId()));
        }
    }

    @Override
    public void logout(String userId) {
        cache.vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.MANAGER, userId));
        cache.vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(UserEnums.MANAGER, userId));
    }

    @Override
    public void revokeMemberTokens(List<String> memberIds) {
        memberAccounts.revokeMemberTokens(memberIds);
    }

    public void disableMemberLogout(List<String> memberIds) {
        revokeMemberTokens(memberIds);
    }

    @Override
    public boolean updateMemberLoginTime(String memberId) {
        return memberRepository.updateLastLoginDate(memberId, new Date()) > 0;
    }

    @Override
    public MemberVO getMember(String id) {
        return memberRepository.findMemberVOById(id).orElse(null);
    }

    @Override
    public QRCodeLoginSessionVo createPcSession() {
        return getMemberQrCodeLoginSupport().createPcSession();
    }

    @Override
    public Object appScanner(String token) {
        return getMemberQrCodeLoginSupport().appScanner(token);
    }

    @Override
    public boolean appSConfirm(String token, Integer code) {
        return getMemberQrCodeLoginSupport().appSConfirm(token, code);
    }

    @Override
    public QRLoginResultVo loginWithSession(String sessionToken) {
        return getMemberQrCodeLoginSupport().loginWithSession(this, sessionToken);
    }

    private Token checkMemberStore(Member member) {
        if (Boolean.TRUE.equals(member.getHaveStore())) {
            Store store = storeService.getById(member.getStoreId());
            if (!store.getStoreDisable().equals(StoreStatusEnum.OPEN.name())) {
                throw new ServiceException(ResultCode.STORE_CLOSE_ERROR);
            }
        } else {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        return storeTokenGenerate.createToken(member, false);
    }

    private Member findMember(String userName) {
        return memberRepository.findByUsernameOrMobile(userName).orElse(null);
    }

    private Long findMember(String mobilePhone, String userName) {
        return memberRepository.countByMobileOrUsername(mobilePhone, userName);
    }

    private void loginBindUser(Member member) {
        getMemberConnectSupport().loginBindUser(member);
    }

    private void checkMember(String userName, String mobilePhone) {
        if (findMember(mobilePhone, userName) > 0) {
            throw new ServiceException(ResultCode.USER_EXIST);
        }
    }

    private MemberQrCodeLoginSupport getMemberQrCodeLoginSupport() {
        // TODO(注入改造): 测试改成显式装配后删除这个回退
        return this.memberQrCodeLoginSupport != null
                ? this.memberQrCodeLoginSupport
                : new MemberQrCodeLoginSupport(cache, memberTokenGenerate);
    }

    private MemberConnectSupport getMemberConnectSupport() {
        // TODO(注入改造): 测试改成显式装配后删除这个回退
        return this.memberConnectSupport != null
                ? this.memberConnectSupport
                : new MemberConnectSupport(connectBindings, cache);
    }

    private MemberManageSupport getMemberManageSupport() {
        // TODO(注入改造): 测试改成显式装配后删除这个回退
        return this.memberManageSupport != null
                ? this.memberManageSupport
                : new MemberManageSupport(memberGroupUserService, memberGroupService);
    }

    private MemberSecuritySupport getMemberSecuritySupport() {
        // TODO(注入改造): 测试改成显式装配后删除这个回退
        return this.memberSecuritySupport != null
                ? this.memberSecuritySupport
                : new MemberSecuritySupport(cache, loginFailLimitSupport, connectBindings, memberRepository);
    }
}
