package cn.breeze.controller.seller.passport;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.vo.MemberVO;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.sms.SmsUtil;
import cn.breeze.modules.verification.entity.enums.VerificationEnums;
import cn.breeze.modules.verification.service.VerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,商家登录接口
 *
 * @author Chopper
 * @since 2020/12/22 15:02
 */
@RestController
@Tag(name = "店铺端,商家登录接口 ")
@RequestMapping("/store/passport/login")
@RequiredArgsConstructor
@Validated
public class StorePassportController {

    /**
     * 客户
     */
    private final MemberService memberService;

    private final SmsUtil smsUtil;

    private final VerificationService verificationService;

    @Operation(description = "登录接口")
    @Parameter(name = "username", description = "用户名", required = true)
    @Parameter(name = "password", description = "密码", required = true)
    @PostMapping("/userLogin")
    public ResultMessage<Object> userLogin(
            @NotNull(message = "用户名不能为空") @RequestParam String username,
            @NotNull(message = "密码不能为空") @RequestParam String password,
            @RequestHeader String uuid) {
        if (verificationService.check(uuid, VerificationEnums.LOGIN)) {
            try {
                return ResultUtil.data(this.memberService.usernameStoreLogin(username, password));
            } catch (ServiceException e) {
                if (ResultCode.USER_PASSWORD_ERROR.equals(e.getResultCode())
                        || ResultCode.USER_PASSWORD_ERROR_LOCKED.equals(e.getResultCode())) {
                    return ResultUtil.error(e.getResultCode().code(), e.getMessage());
                }
                throw e;
            }
        } else {
            return ResultUtil.error(ResultCode.VERIFICATION_ERROR);
        }
    }

    @Operation(description = "短信登录接口")
    @Parameter(name = "mobile", description = "手机号", required = true)
    @Parameter(name = "code", description = "验证码", required = true)
    @PostMapping("/smsLogin")
    public ResultMessage<Object> smsLogin(
            @NotNull(message = "手机号为空") @RequestParam String mobile,
            @NotNull(message = "验证码为空") @RequestParam String code,
            @RequestHeader String uuid) {
        if (smsUtil.verifyCode(mobile, VerificationEnums.LOGIN, uuid, code)) {
            return ResultUtil.data(memberService.mobilePhoneStoreLogin(mobile));
        } else {
            throw new ServiceException(ResultCode.VERIFICATION_SMS_CHECKED_ERROR);
        }
    }

    @Operation(description = "注销接口")
    @PostMapping("/logout")
    public ResultMessage<Object> logout() {
        this.memberService.logout(UserEnums.STORE);
        return ResultUtil.success();
    }

    @Operation(description = "通过短信重置密码")
    @Parameter(name = "mobile", description = "手机号", required = true)
    @Parameter(name = "code", description = "验证码", required = true)
    @PostMapping("/resetByMobile")
    public ResultMessage<MemberVO> resetByMobile(
            @NotNull(message = "手机号为空") @RequestParam String mobile,
            @NotNull(message = "验证码为空") @RequestParam String code,
            @RequestHeader String uuid) {
        // 校验短信验证码是否正确
        if (smsUtil.verifyCode(mobile, VerificationEnums.FIND_USER, uuid, code)) {
            // 校验是否通过手机号可获取客户,存在则将客户信息存入缓存，有效时间3分钟
            memberService.findByMobile(uuid, mobile);
            return ResultUtil.success();
        } else {
            throw new ServiceException(ResultCode.VERIFICATION_SMS_CHECKED_ERROR);
        }
    }

    @Operation(description = "修改密码")
    @Parameter(name = "password", description = "密码", required = true)
    @Parameter(name = "newPassword", description = "新密码", required = true)
    @PostMapping("/resetPassword")
    public ResultMessage<Object> resetByMobile(
            @NotNull(message = "密码为空") @RequestParam String password, @RequestHeader String uuid) {
        return ResultUtil.data(memberService.resetByMobile(uuid, password));
    }

    @Operation(description = "修改密码")
    @Parameter(name = "password", description = "旧密码", required = true)
    @Parameter(name = "newPassword", description = "新密码", required = true)
    @PostMapping("/modifyPass")
    public ResultMessage<MemberVO> modifyPass(
            @NotNull(message = "旧密码不能为空") @RequestParam String password,
            @NotNull(message = "新密码不能为空") @RequestParam String newPassword) {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        return ResultUtil.data(
                MemberConvertMapper.INSTANCE.toMemberVO(memberService.modifyPass(password, newPassword)));
    }

    @Operation(description = "刷新token")
    @Parameter(name = "refreshToken", description = "刷新token", required = true)
    @GetMapping("/refresh/{refreshToken}")
    public ResultMessage<Object> refreshToken(@NotNull(message = "刷新token不能为空") @PathVariable String refreshToken) {
        return ResultUtil.data(this.memberService.refreshStoreToken(refreshToken));
    }
}
