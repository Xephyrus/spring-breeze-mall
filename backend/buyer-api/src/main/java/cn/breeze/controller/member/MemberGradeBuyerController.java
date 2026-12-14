package cn.breeze.controller.member;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberExperienceLog;
import cn.breeze.modules.member.entity.dos.MemberGrade;
import cn.breeze.modules.member.entity.vo.ExperienceRuleProgressListVO;
import cn.breeze.modules.member.entity.vo.MemberGradeDetailVO;
import cn.breeze.modules.member.service.MemberExperienceService;
import cn.breeze.modules.member.service.MemberGradeService;
import cn.breeze.modules.member.service.MemberService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,客户等级接口
 *
 * @author Bulbasaur
 * @since 2026-11-04
 */
@RestController
@Tag(name = "买家端,客户等级接口")
@RequestMapping("/buyer/member/memberGrade")
@RequiredArgsConstructor
public class MemberGradeBuyerController {

    private final MemberService memberService;
    private final MemberGradeService memberGradeService;
    private final MemberExperienceService memberExperienceService;

    @Operation(summary = "获取当前客户等级信息与经验值记录")
    @Parameter(name = "ruleKey", description = "规则编码(可选)", required = false)
    @Parameter(name = "page", description = "分页参数", required = false)
    @GetMapping("/current")
    public ResultMessage<Map<String, Object>> current(String ruleKey, PageVO page) {
        String memberId = Objects.requireNonNull(UserContext.getCurrentUser()).getId();
        Member member = memberService.getById(memberId);
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        MemberGrade grade = null;
        if (Strings.isNotBlank(member.getGradeId())) {
            grade = memberGradeService.getById(member.getGradeId());
        }
        if (grade == null || !"OPEN".equals(grade.getGradeState())) {
            grade = memberGradeService.getCurrentGradeByExperience(member.getExperience());
        }
        IPage<MemberExperienceLog> experiencePage =
                memberExperienceService.getExperiencePageByMemberId(memberId, ruleKey, page);

        Map<String, Object> result = new HashMap<>(4);
        result.put("grade", grade);
        result.put("experience", member.getExperience());
        result.put("gradeId", grade == null ? null : grade.getId());
        result.put("experienceLogs", experiencePage);
        return ResultUtil.data(result);
    }

    @Operation(summary = "获取经验值获取方式列表")
    @GetMapping("/rules")
    public ResultMessage<ExperienceRuleProgressListVO> rules() {
        String memberId = Objects.requireNonNull(UserContext.getCurrentUser()).getId();
        return ResultUtil.data(memberExperienceService.getEnabledRuleProgress(memberId));
    }

    @Operation(summary = "获取客户等级列表（每项含关联权益信息）")
    @GetMapping("/list")
    public ResultMessage<List<MemberGradeDetailVO>> list() {
        return ResultUtil.data(memberGradeService.listForUpgradeWithBenefits());
    }
}
