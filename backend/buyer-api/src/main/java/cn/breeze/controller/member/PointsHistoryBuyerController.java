package cn.breeze.controller.member;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.vo.MemberPointsHistoryVO;
import cn.breeze.modules.member.service.MemberPointsHistoryService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,客户积分历史接口
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
@RestController
@Tag(name = "买家端,客户积分历史接口")
@RequestMapping("/buyer/member/memberPointsHistory")
@RequiredArgsConstructor
public class PointsHistoryBuyerController {
    private final MemberPointsHistoryService memberPointsHistoryService;

    @Operation(summary = "分页获取")
    @GetMapping("/getByPage")
    public ResultMessage<IPage<MemberPointsHistoryVO>> getByPage(PageVO page) {
        return ResultUtil.data(memberPointsHistoryService
                .pageByMemberId(UserContext.getCurrentUser().getId(), page)
                .convert(MemberConvertMapper.INSTANCE::toMemberPointsHistoryVO));
    }

    @Operation(summary = "获取客户积分VO")
    @GetMapping("/getMemberPointsHistoryVO")
    public ResultMessage<MemberPointsHistoryVO> getMemberPointsHistoryVO() {
        return ResultUtil.data(memberPointsHistoryService.getMemberPointsHistoryVO(
                UserContext.getCurrentUser().getId()));
    }
}
