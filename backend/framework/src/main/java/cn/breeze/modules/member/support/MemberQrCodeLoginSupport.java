package cn.breeze.modules.member.support;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.token.Token;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.enums.QRCodeLoginSessionStatusEnum;
import cn.breeze.modules.member.entity.vo.QRCodeLoginSessionVo;
import cn.breeze.modules.member.entity.vo.QRLoginResultVo;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.member.token.MemberTokenGenerate;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;

/**
 * PC端二维码扫码登录业务支持类
 *
 * @author Bulbasaur
 * @since 2026-11-12
 */
@Component
public class MemberQrCodeLoginSupport {

    private final Cache<Object> cache;

    private final MemberTokenGenerate memberTokenGenerate;

    public MemberQrCodeLoginSupport(Cache<Object> cache, MemberTokenGenerate memberTokenGenerate) {
        this.cache = cache;
        this.memberTokenGenerate = memberTokenGenerate;
    }

    /**
     * 创建PC端扫码会话
     *
     * @return 扫码登录会话 VO
     */
    public QRCodeLoginSessionVo createPcSession() {
        QRCodeLoginSessionVo session = new QRCodeLoginSessionVo();
        session.setStatus(QRCodeLoginSessionStatusEnum.WAIT_SCANNING.getCode());
        // 过期时间，20s
        Long duration = 20 * 1000L;
        session.setDuration(duration);
        String token = CachePrefix.QR_CODE_LOGIN_SESSION.name() + SnowFlake.getIdStr();
        session.setToken(token);
        cache.put(token, session, duration, TimeUnit.MILLISECONDS);
        return session;
    }

    /**
     * 移动端扫描二维码会话
     *
     * @param token 会话标识
     * @return 状态码
     */
    public Object appScanner(String token) {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        QRCodeLoginSessionVo session = cache.get(token);
        if (session == null) {
            return QRCodeLoginSessionStatusEnum.NO_EXIST.getCode();
        }
        session.setStatus(QRCodeLoginSessionStatusEnum.SCANNING.getCode());
        cache.put(token, session, session.getDuration(), TimeUnit.MILLISECONDS);
        return QRCodeLoginSessionStatusEnum.SCANNING.getCode();
    }

    /**
     * 移动端确认/拒绝二维码登录授权
     *
     * @param token 会话标识
     * @param code  操作码：1-同意，其他-拒绝
     * @return 是否处理成功
     */
    public boolean appSConfirm(String token, Integer code) {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        QRCodeLoginSessionVo session = cache.get(token);
        if (session == null) {
            return false;
        }
        if (code != null && code == 1) {
            // 同意
            session.setStatus(QRCodeLoginSessionStatusEnum.VERIFIED.getCode());
            session.setUserId(Long.parseLong(tokenUser.getId()));
        } else {
            // 拒绝
            session.setStatus(QRCodeLoginSessionStatusEnum.CANCELED.getCode());
        }
        cache.put(token, session, session.getDuration(), TimeUnit.MILLISECONDS);
        return true;
    }

    /**
     * PC端轮询获取扫码登录状态与Token
     *
     * @param memberService 会员服务实例
     * @param sessionToken 会话标识
     * @return 扫码登录结果 VO
     */
    public QRLoginResultVo loginWithSession(MemberService memberService, String sessionToken) {
        QRLoginResultVo result = new QRLoginResultVo();
        result.setStatus(QRCodeLoginSessionStatusEnum.NO_EXIST.getCode());
        QRCodeLoginSessionVo session = cache.get(sessionToken);
        if (session == null) {
            return result;
        }
        result.setStatus(session.getStatus());
        if (QRCodeLoginSessionStatusEnum.VERIFIED.getCode().equals(session.getStatus())) {
            // 生成token
            Member member = memberService.getById(String.valueOf(session.getUserId()));
            if (member == null) {
                throw new ServiceException(ResultCode.USER_NOT_EXIST);
            } else {
                Token token = memberTokenGenerate.createToken(member, false);
                result.setToken(token);
                cache.vagueDel(sessionToken);
            }
        }
        return result;
    }
}
