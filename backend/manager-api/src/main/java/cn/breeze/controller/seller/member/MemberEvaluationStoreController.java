package cn.breeze.controller.seller.member;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dto.EvaluationQueryParams;
import cn.breeze.modules.member.entity.vo.MemberEvaluationListVO;
import cn.breeze.modules.member.entity.vo.MemberEvaluationVO;
import cn.breeze.modules.member.service.MemberEvaluationService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,商品评价管理接口
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
@RestController
@Tag(name = "店铺端,商品评价管理接口")
@RequestMapping("/store/member/evaluation")
@RequiredArgsConstructor
public class MemberEvaluationStoreController {

    private final MemberEvaluationService memberEvaluationService;

    @Operation(summary = "分页获取客户评论列表")
    @GetMapping
    public ResultMessage<IPage<MemberEvaluationListVO>> getByPage(EvaluationQueryParams evaluationQueryParams) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        evaluationQueryParams.setStoreId(storeId);
        return ResultUtil.data(memberEvaluationService.queryPage(evaluationQueryParams));
    }

    @Operation(summary = "通过id获取")
    @Parameter(name = "id", description = "评价ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<MemberEvaluationVO> get(@PathVariable String id) {
        return ResultUtil.data(OperationalJudgment.judgment(
                memberEvaluationService.queryById(id), o -> o.getMemberId(), o -> o.getStoreId()));
    }

    @Operation(summary = "回复评价")
    @Parameter(name = "id", description = "评价ID", required = true)
    @Parameter(name = "reply", description = "回复内容", required = true)
    @Parameter(name = "replyImage", description = "回复图片")
    @PutMapping("/reply/{id}")
    public ResultMessage<MemberEvaluationVO> reply(
            @PathVariable String id, @RequestParam String reply, @RequestParam String replyImage) {
        OperationalJudgment.judgment(memberEvaluationService.queryById(id), o -> o.getMemberId(), o -> o.getStoreId());
        memberEvaluationService.reply(id, reply, replyImage);
        return ResultUtil.success();
    }
}
