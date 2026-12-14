package cn.breeze.controller.live;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.live.convert.LiveConvertMapper;
import cn.breeze.modules.live.entity.dos.LiveMessage;
import cn.breeze.modules.live.entity.vos.LiveMessageVO;
import cn.breeze.modules.live.service.LiveOperateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 直播消息接口
 *
 * @author chc
 * @since 2022/6/21 14:46
 */
@Slf4j
@Validated
@RestController
@Tag(name = "直播消息接口")
@RequestMapping("/buyer/live/message")
@RequiredArgsConstructor
public class LiveMessageBuyerController {

    private final LiveOperateService liveOperateService;

    @Operation(summary = "发送直播消息")
    @PostMapping
    public ResultMessage<LiveMessageVO> sendMessage(@RequestBody LiveMessage liveMessage) {
        liveOperateService.sendMessage(liveMessage);
        return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveMessageVO(liveMessage));
    }
}
