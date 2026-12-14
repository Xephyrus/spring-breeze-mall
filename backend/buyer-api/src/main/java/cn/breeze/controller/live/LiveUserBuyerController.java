package cn.breeze.controller.live;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.live.convert.LiveConvertMapper;
import cn.breeze.modules.live.entity.vos.LiveUserVO;
import cn.breeze.modules.live.service.LiveOperateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Slf4j
@Validated
@RestController
@Tag(name = "直播用户接口")
@RequestMapping("/buyer/live/user")
@RequiredArgsConstructor
public class LiveUserBuyerController {

    private final LiveOperateService liveOperateService;

    @Operation(summary = "观看的同时注册用户")
    @PostMapping(value = "/view")
    public ResultMessage<LiveUserVO> viewUser(@RequestParam String liveRoomId) {
        return ResultUtil.data(LiveConvertMapper.INSTANCE.toLiveUserVO(liveOperateService.checkLiveUser(liveRoomId)));
    }
}
