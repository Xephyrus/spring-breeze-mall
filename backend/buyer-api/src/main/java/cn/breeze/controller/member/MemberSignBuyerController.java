package cn.breeze.controller.member;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.vo.MemberSignVO;
import cn.breeze.modules.member.service.MemberSignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客户签到控制器
 *
 * @author pikachu
 * @since 2020/11/16 10:07 下午
 */
@RestController
@Tag(name = "买家端，客户签到API")
@RequestMapping("/buyer/members/sign")
@RequiredArgsConstructor
public class MemberSignBuyerController {
    private final MemberSignService memberSignService;

    @PreventDuplicateSubmissions
    @PostMapping
    @Operation(summary = "客户签到")
    public ResultMessage<Boolean> memberSign() {
        return ResultUtil.data(memberSignService.memberSign());
    }

    @GetMapping
    @Operation(summary = "根据时间查询客户签到表，类型是YYYYmm")
    public ResultMessage<List<MemberSignVO>> memberSign(String time) {
        return ResultUtil.data((memberSignService.getMonthSignDay(time))
                .stream()
                        .map(MemberConvertMapper.INSTANCE::toMemberSignVO)
                        .collect(java.util.stream.Collectors.toList()));
    }
}
