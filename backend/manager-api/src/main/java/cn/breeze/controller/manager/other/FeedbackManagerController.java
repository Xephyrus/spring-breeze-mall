package cn.breeze.controller.manager.other;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.page.convert.PageConvertMapper;
import cn.breeze.modules.page.entity.vos.FeedbackVO;
import cn.breeze.modules.page.service.FeedbackService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端,意见反馈接口
 *
 * @author Bulbasaur
 * @since 2020-05-5 15:10:16
 */
@RestController
@Tag(name = "管理端,意见反馈接口")
@RequestMapping("/manager/other/feedback")
@RequiredArgsConstructor
public class FeedbackManagerController {

    /**
     * 意见反馈
     */
    private final FeedbackService feedbackService;

    @Operation(summary = "查询意见反馈列表")
    @GetMapping()
    public ResultMessage<IPage<FeedbackVO>> page(PageVO pageVO) {
        return ResultUtil.data(
                feedbackService.page(PageUtil.initPage(pageVO)).convert(PageConvertMapper.INSTANCE::toFeedbackVO));
    }

    @Operation(summary = "查看意见反馈")
    @GetMapping("/{id}")
    public ResultMessage<FeedbackVO> getFeedback(
            @Parameter(description = "意见反馈ID", required = true) @PathVariable String id) {
        return ResultUtil.data(PageConvertMapper.INSTANCE.toFeedbackVO(this.feedbackService.getById(id)));
    }
}
