package cn.breeze.controller.manager.other;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.message.convert.MessageConvertMapper;
import cn.breeze.modules.message.entity.dos.Message;
import cn.breeze.modules.message.entity.vos.MessageItemVO;
import cn.breeze.modules.message.entity.vos.MessageVO;
import cn.breeze.modules.message.service.MessageService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,消息发送管理接口
 *
 * @author pikachu
 * @since 2020-05-06 15:18:56
 */
@RestController
@Tag(name = "管理端,消息发送管理接口")
@RequestMapping("/manager/other/message")
@RequiredArgsConstructor
public class MessageManagerController {
    private final MessageService messageService;

    @GetMapping
    @Operation(summary = "多条件分页获取")
    public ResultMessage<IPage<MessageItemVO>> getByCondition(MessageVO messageVO, PageVO pageVo) {
        return ResultUtil.data(
                messageService.getPage(messageVO, pageVo).convert(MessageConvertMapper.INSTANCE::toMessageItemVO));
    }

    @PostMapping
    @Operation(summary = "发送消息")
    public ResultMessage<Boolean> sendMessage(Message message) {

        return ResultUtil.data(messageService.sendMessage(message));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除消息")
    public ResultMessage<Boolean> deleteMessage(
            @Parameter(description = "消息id", required = true) @PathVariable String id) {

        return ResultUtil.data(messageService.deleteMessage(id));
    }
}
