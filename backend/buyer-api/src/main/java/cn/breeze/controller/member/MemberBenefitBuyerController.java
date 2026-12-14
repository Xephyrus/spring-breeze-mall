package cn.breeze.controller.member;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.vo.MemberCurrentBenefitVO;
import cn.breeze.modules.member.service.MemberBenefitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,客户权益接口
 *
 * @author Bulbasaur
 * @since 2026-11-04
 */
@RestController
@Tag(name = "买家端,客户权益接口")
@RequestMapping("/buyer/member/benefit")
@RequiredArgsConstructor
public class MemberBenefitBuyerController {

    private final MemberBenefitService memberBenefitService;

    @Operation(summary = "获取当前客户权益及等级升级经验进度")
    @GetMapping("/current")
    public ResultMessage<MemberCurrentBenefitVO> current() {
        String memberId = Objects.requireNonNull(UserContext.getCurrentUser()).getId();
        return ResultUtil.data(memberBenefitService.getCurrentMemberBenefits(memberId));
    }
}
