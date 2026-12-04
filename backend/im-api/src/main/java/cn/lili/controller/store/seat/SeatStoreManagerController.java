package cn.lili.controller.store.seat;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.enums.ResultUtil;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.common.vo.ResultMessage;
import cn.lili.modules.im.entity.vo.SeatVO;
import cn.lili.modules.im.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * SeatController
 *
 * @author Chopper
 * @version v1.0
 * 2022-02-10 11:50
 */
@RestController
@Tag(name = "店铺端,坐席管理")
@RequestMapping("/manager/seat/setting")
@Transactional(rollbackFor = Exception.class)
public class SeatStoreManagerController {

    @Autowired
    private SeatService seatService;

    @Operation(description = "查看店铺坐席列表")
    @Parameter(name = "storeId", description = "店铺ID")
    @GetMapping("/list")
    public ResultMessage<List<SeatVO>> getSeats(String storeId) {
        // 该接口可以按任意 storeId 查看，必须限定平台管理员：
        // im-api 安全链对 /manager/seat/** 只要求已登录，商家/买家 token 也能通过
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || !UserEnums.MANAGER.equals(user.getRole())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        return ResultUtil.data(seatService.seatVoList(storeId));
    }

}
