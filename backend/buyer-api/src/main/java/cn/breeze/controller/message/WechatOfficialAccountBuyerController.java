package cn.breeze.controller.message;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.connect.entity.enums.SourceEnum;
import cn.breeze.modules.connect.service.ConnectService;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.WechatOfficialAccountSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.entity.vo.WechatOfficialAccountSettingVO;
import cn.breeze.modules.system.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,公众号通知接口
 *
 * @author Bulbasaur
 * @since 2026-11-02
 */
@RestController
@Tag(name = "买家端,公众号通知接口")
@RequestMapping("/buyer/message/wechatOfficialAccount")
@RequiredArgsConstructor
public class WechatOfficialAccountBuyerController {

    private final SettingService settingService;

    private final ConnectService connectService;

    @Operation(summary = "获取公众号通知配置及当前会员绑定状态")
    @GetMapping
    public ResultMessage<WechatOfficialAccountSettingVO> get() {
        WechatOfficialAccountSettingVO vo = new WechatOfficialAccountSettingVO();
        Setting setting = settingService.get(SettingEnum.WECHAT_OFFICIAL_ACCOUNT_SETTING.name());
        WechatOfficialAccountSetting oaSetting = setting == null || setting.getSettingValue() == null
                ? new WechatOfficialAccountSetting()
                : JsonUtil.parseObject(setting.getSettingValue(), WechatOfficialAccountSetting.class);

        boolean enabled = Boolean.TRUE.equals(oaSetting.getEnabled()) && oaSetting.getArticleUrl() != null;
        vo.setEnabled(enabled);
        vo.setAccountName(oaSetting.getAccountName());
        vo.setArticleUrl(enabled ? oaSetting.getArticleUrl() : null);

        AuthUser authUser = UserContext.getCurrentUser();
        boolean bound = false;
        if (authUser != null) {
            bound = connectService.isBound(authUser.getId(), SourceEnum.WECHAT_OFFIACCOUNT_OPEN_ID.name());
        }
        vo.setBound(bound);
        return ResultUtil.data(vo);
    }
}
