package cn.breeze.controller.message;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.message.convert.MessageConvertMapper;
import cn.breeze.modules.message.entity.dos.MemberMessage;
import cn.breeze.modules.message.entity.enums.MessageStatusEnum;
import cn.breeze.modules.message.entity.vo.MemberMessageVO;
import cn.breeze.modules.message.entity.vos.MemberMessageQueryVO;
import cn.breeze.modules.message.service.MemberMessageService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端,客户站内消息接口
 *
 * @author Bulbasaur
 * @since 2020/11/16 10:07 下午
 */
@RestController
@Tag(name = "买家端,客户站内消息接口")
@RequestMapping("/buyer/message/member")
@RequiredArgsConstructor
public class MemberMessageBuyerController {

    /**
     * 客户站内消息
     */
    private final MemberMessageService memberMessageService;

    @Operation(summary = "分页获取客户站内消息")
    @GetMapping
    public ResultMessage<IPage<MemberMessageVO>> page(MemberMessageQueryVO memberMessageQueryVO, PageVO page) {
        memberMessageQueryVO.setMemberId(UserContext.getCurrentUser().getId());
        return ResultUtil.data(memberMessageService
                .getPage(memberMessageQueryVO, page)
                .convert(MessageConvertMapper.INSTANCE::toMemberMessageVO));
    }

    @Operation(summary = "查看客户站内消息")
    @Parameter(name = "messageId", description = "客户消息id", required = true)
    @GetMapping("/{message_id}")
    public ResultMessage<MemberMessageVO> get(@PathVariable("message_id") String messageId) {
        MemberMessage memberMessage =
                OperationalJudgment.judgment(memberMessageService.getById(messageId), o -> o.getMemberId(), o -> null);
        return ResultUtil.data(MessageConvertMapper.INSTANCE.toMemberMessageVO(memberMessage));
    }

    @Operation(summary = "消息已读")
    @Parameter(name = "messageId", description = "客户消息id", required = true)
    @PutMapping("/{message_id}")
    public ResultMessage<Boolean> read(@PathVariable("message_id") String messageId) {
        OperationalJudgment.judgment(memberMessageService.getById(messageId), o -> o.getMemberId(), o -> null);
        return ResultUtil.data(memberMessageService.editStatus(MessageStatusEnum.ALREADY_READY.name(), messageId));
    }

    @Operation(summary = "消息放入回收站")
    @Parameter(name = "messageId", description = "客户消息id", required = true)
    @DeleteMapping("/{message_id}")
    public ResultMessage<Boolean> deleteMessage(@PathVariable("message_id") String messageId) {
        OperationalJudgment.judgment(memberMessageService.getById(messageId), o -> o.getMemberId(), o -> null);
        return ResultUtil.data(memberMessageService.editStatus(MessageStatusEnum.ALREADY_REMOVE.name(), messageId));
    }
}
