package cn.breeze.controller.store.seat;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.im.entity.vo.SeatVO;
import cn.breeze.modules.im.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SeatController
 *
 * @author Chopper
 * @version v1.0
 * 2022-02-10 11:50
 */
@RestController
@Tag(name = "店铺端,坐席管理")
@RequestMapping("/store/seat/setting")
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class SeatStoreController {

    private final SeatService seatService;

    @Operation(description = "分页获取坐席")
    @GetMapping("/list")
    public ResultMessage<List<SeatVO>> getSeats() {
        // im-api 安全链只要求已登录，买家 token 也能进来；坐席列表按店铺维度返回，这里补角色校验
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || !(UserEnums.STORE.equals(user.getRole()) || UserEnums.MANAGER.equals(user.getRole()))) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        return ResultUtil.data(seatService.seatVoList(user.getTenantId()));
    }
}
