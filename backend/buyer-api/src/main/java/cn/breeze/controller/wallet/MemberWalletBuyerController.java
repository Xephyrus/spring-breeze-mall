package cn.breeze.controller.wallet;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.SettingValues;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.sms.SmsUtil;
import cn.breeze.modules.system.entity.dto.WithdrawalSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.entity.vo.WithdrawalSettingVO;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.verification.entity.enums.VerificationEnums;
import cn.breeze.modules.verification.service.VerificationService;
import cn.breeze.modules.wallet.entity.dos.MemberWallet;
import cn.breeze.modules.wallet.entity.vo.MemberWalletVO;
import cn.breeze.modules.wallet.service.MemberWalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端,客户余额接口
 *
 * @author pikachu
 * @since 2020/11/16 10:07 下午
 */
@RestController
@Tag(name = "买家端,客户余额接口")
@RequestMapping("/buyer/wallet/wallet")
@Validated
@RequiredArgsConstructor
public class MemberWalletBuyerController {

    /**
     * 客户
     */
    private final MemberService memberService;
    /**
     * 客户余额
     */
    private final MemberWalletService memberWalletService;

    private final SmsUtil smsUtil;
    /**
     * 验证码
     */
    private final VerificationService verificationService;

    private final SettingService settingService;

    @GetMapping
    @Operation(description = "查询客户预存款余额")
    public ResultMessage<MemberWalletVO> get() {
        AuthUser authUser = UserContext.getCurrentUser();
        if (authUser != null) {
            return ResultUtil.data(memberWalletService.getMemberWallet(authUser.getId()));
        }
        throw new ServiceException(ResultCode.USER_NOT_LOGIN);
    }

    @GetMapping("/withdrawalSettingVO")
    @Operation(description = "获取提现设置VO")
    public ResultMessage<Object> minPrice() {
        WithdrawalSetting withdrawalSetting =
                SettingValues.require(settingService, SettingEnum.WITHDRAWAL_SETTING, WithdrawalSetting.class);

        WithdrawalSettingVO withdrawalSettingVO = new WithdrawalSettingVO();
        withdrawalSettingVO.setMinPrice(withdrawalSetting.getMinPrice());
        withdrawalSettingVO.setFee(withdrawalSetting.getFee());
        withdrawalSettingVO.setType(withdrawalSetting.getType());
        withdrawalSettingVO.setWithdrawRule(withdrawalSetting.getWithdrawRule());
        return ResultUtil.data(withdrawalSettingVO);
    }

    @PreventDuplicateSubmissions
    @PostMapping("/withdrawal")
    @Operation(description = "客户中心余额提现")
    @Parameter(name = "price", description = "提现金额", required = true)
    @Parameter(name = "realName", description = "真实姓名", required = true)
    @Parameter(name = "connectNumber", description = "第三方登录账号", required = true)
    public ResultMessage<Boolean> withdrawal(
            @Max(value = 9999, message = "充值金额单次最多允许提现9999元") Double price,
            @RequestParam String realName,
            @RequestParam String connectNumber,
            @RequestParam(required = false) String walletPassword) {
        // 提现是资金流出，与余额支付同一口径：必须先校验支付密码
        memberWalletService.verifyWalletPassword(walletPassword);
        return ResultUtil.data(memberWalletService.applyWithdrawal(price, realName, connectNumber));
    }

    @PostMapping("/set-password")
    @Operation(description = "设置支付密码")
    @Parameter(name = "password", description = "支付密码", required = true)
    public ResultMessage<Object> setPassword(String password, String smsCode, @RequestHeader String uuid) {
        AuthUser authUser = UserContext.getCurrentUser();
        // 校验当前用户是否存在
        Member member = memberService.getById(authUser.getId());
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        MemberWallet wallet = memberWalletService.getMemberWalletDO(member.getId());
        boolean resetExisting = wallet != null && StringUtils.isNotEmpty(wallet.getWalletPassword());
        if (resetExisting) {
            // 已有支付密码时属于「找回」：必须验证**已绑定手机**。
            // 只靠登录态 + 拼图验证就能覆盖支付密码，等于把支付密码这道防线绕过去了。
            if (StringUtils.isEmpty(member.getMobile())) {
                throw new ServiceException(ResultCode.PARAMS_ERROR, "未绑定手机号，无法找回支付密码");
            }
            if (StringUtils.isEmpty(smsCode)
                    || !smsUtil.verifyCode(member.getMobile(), VerificationEnums.FIND_USER, uuid, smsCode)) {
                throw new ServiceException(ResultCode.VERIFICATION_ERROR);
            }
        } else if (!verificationService.check(uuid, VerificationEnums.WALLET_PASSWORD)) {
            // 首次设置没有既有密码可绕过，沿用拼图验证即可
            throw new ServiceException(ResultCode.VERIFICATION_ERROR);
        }
        memberWalletService.setMemberWalletPassword(member, password);
        // 成功必须走正常返回：原先 throw new ServiceException(SUCCESS) 会被全局处理器转成
        // HTTP 400 + success=false，前端无法判断成功，只能拿 code==200 兜底。
        return ResultUtil.data("设置成功");
    }

    @PostMapping("/update-password/ordinary")
    @Operation(description = "普通方式进行支付密码的修改")
    @Parameter(name = "oldPassword", description = "旧支付密码", required = true)
    @Parameter(name = "newPassword", description = "新支付密码", required = true)
    public ResultMessage<Object> updatePassword(
            @RequestParam @Pattern(regexp = "[a-fA-F0-9]{32}", message = "旧密码格式不正确") String oldPassword,
            @RequestParam @Pattern(regexp = "[a-fA-F0-9]{32}", message = "新密码格式不正确") String newPassword) {
        AuthUser authUser = UserContext.getCurrentUser();
        // 校验当前用户是否存在
        Member member = memberService.getById(authUser.getId());
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        MemberWallet memberWallet = this.memberWalletService.getMemberWalletDO(member.getId());
        // 校验新旧密码是否一致
        if (memberWallet != null) {
            if (!new BCryptPasswordEncoder().matches(oldPassword, memberWallet.getWalletPassword())) {
                throw new ServiceException(ResultCode.USER_OLD_PASSWORD_ERROR);
            }
            this.memberWalletService.setMemberWalletPassword(member, newPassword);
            return ResultUtil.data("修改成功");
        } else {
            throw new ServiceException(ResultCode.WALLET_NOT_EXIT_ERROR);
        }
    }

    @GetMapping("/check")
    @Operation(description = "检测客户是否设置过支付密码,客户中心设置或者修改密码时使用")
    public ResultMessage<Boolean> checkPassword() {
        return ResultUtil.data(memberWalletService.checkPassword());
    }
}
