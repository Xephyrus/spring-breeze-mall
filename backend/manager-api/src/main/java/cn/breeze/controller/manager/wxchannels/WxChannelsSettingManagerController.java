package cn.breeze.controller.manager.wxchannels;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.service.SettingService;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelsSetting;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "管理端,微信视频号设置接口")
@RequestMapping("/manager/wxchannels/setting")
@RequiredArgsConstructor
public class WxChannelsSettingManagerController {

    private final SettingService settingService;

    @GetMapping
    @Operation(summary = "获取视频号小店配置")
    public ResultMessage<WxChannelsSetting> get() {
        Setting s = settingService.get(SettingEnum.WX_CHANNELS.name());
        if (s == null || s.getSettingValue() == null) {
            return ResultUtil.data(new WxChannelsSetting());
        }
        return ResultUtil.data(JsonUtil.parseObject(s.getSettingValue(), WxChannelsSetting.class));
    }

    @PostMapping
    @Operation(summary = "保存视频号小店配置")
    public ResultMessage<Object> save(@RequestBody WxChannelsSetting setting) {
        Setting s = new Setting();
        s.setId(SettingEnum.WX_CHANNELS.name());
        s.setSettingValue(JsonUtil.toJson(setting));
        settingService.saveUpdate(s);
        return ResultUtil.success();
    }
}
