package cn.breeze.controller.seller.common;

import cn.breeze.cache.limit.annotation.LimitPoint;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.sms.SmsUtil;
import cn.breeze.modules.verification.entity.enums.VerificationEnums;
import cn.breeze.modules.verification.service.VerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 短信验证码接口
 *
 * @author Chopper
 * @since 2020/11/26 15:41
 */
@RestController
@Tag(name = "短信验证码接口")
@RequestMapping("/store/common/sms")
@RequiredArgsConstructor
public class SmsStoreController {

    private final SmsUtil smsUtil;
    private final VerificationService verificationService;

    @LimitPoint(name = "sms_send", key = "sms", period = 60, limit = 1)
    @Parameters({
        @Parameter(name = "mobile", description = "手机号"),
        @Parameter(name = "uuid", description = "uuid"),
    })
    @GetMapping("/{verificationEnums}/{mobile}")
    @Operation(summary = "发送短信验证码：同一 IP 每分钟 1 次；同一手机号另有 60 秒限流")
    public ResultMessage<Object> getSmsCode(
            @RequestHeader String uuid,
            @PathVariable String mobile,
            @PathVariable VerificationEnums verificationEnums) {
        verificationService.check(uuid, verificationEnums);
        smsUtil.sendSmsCode(mobile, verificationEnums, uuid);
        return ResultUtil.success(ResultCode.VERIFICATION_SEND_SUCCESS);
    }
}
