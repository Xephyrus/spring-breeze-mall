package cn.breeze.controller.store.seat;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.im.convert.ImConvertMapper;
import cn.breeze.modules.im.entity.dos.SeatSetting;
import cn.breeze.modules.im.entity.vo.SeatSettingVO;
import cn.breeze.modules.im.service.SeatSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,坐席设置管理接口
 *
 * @author pikachu
 * @since 2020-02-18 15:18:56
 */
@RestController
@Tag(name = "店铺端,坐席设置")
@RequestMapping("/store/seat/setting")
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class SeatSettingStoreController {

    private final SeatSettingService seatSettingService;

    @Operation(description = "查询坐席设置")
    @GetMapping
    public ResultMessage<SeatSettingVO> getSetting() {
        // im-api 的安全链只要求「已登录」，任何角色（含买家）的 token 都能进来；
        // 坐席设置是店铺维度数据，必须在这里按角色再次收口
        requireStoreOperator();
        return ResultUtil.data(ImConvertMapper.INSTANCE.toSeatSettingVO(
                seatSettingService.getSetting(UserContext.getCurrentUser().getTenantId())));
    }

    @Operation(description = "更新坐席设置")
    @Parameter(name = "seatSetting", description = "坐席设置")
    @PutMapping
    public void update(SeatSetting seatSetting) {
        requireStoreOperator();
        seatSetting.setTenantId(UserContext.getCurrentUser().getTenantId());
        seatSettingService.updateByStore(seatSetting);
    }

    /**
     * 坐席设置只允许商家端与平台管理员操作。
     *
     * <p>为什么在 Controller 再做一次：im-api 的过滤器只解析 token 不校验角色，
     * 买家 token 同样能通过安全链，所以角色必须显式校验。
     */
    private void requireStoreOperator() {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || !(UserEnums.STORE.equals(user.getRole()) || UserEnums.MANAGER.equals(user.getRole()))) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
    }
}
