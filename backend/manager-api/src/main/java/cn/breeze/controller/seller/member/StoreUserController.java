package cn.breeze.controller.seller.member;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.vo.MemberVO;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.vos.StoreVO;
import cn.breeze.modules.store.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,管理员接口
 *
 * @author Chopper
 * @since 2020/11/16 10:57
 */
@RestController
@Tag(name = "店铺端,管理员接口")
@RequestMapping("/store/member/user")
@RequiredArgsConstructor
public class StoreUserController {
    private final MemberService memberService;

    private final StoreService storeService;

    @GetMapping("/info")
    @Operation(summary = "获取当前登录用户接口")
    public ResultMessage<MemberVO> getUserInfo() {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser != null) {
            Member member = memberService.findByUsername(tokenUser.getUsername());
            return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberVO(member));
        }
        throw new ServiceException(ResultCode.USER_NOT_LOGIN);
    }

    @GetMapping("")
    @Operation(summary = "获取当前登录店铺接口")
    public ResultMessage<StoreVO> getStoreInfo() {
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser != null) {
            Store store = storeService.getById(tokenUser.getStoreId());
            return ResultUtil.data(StoreConvertMapper.INSTANCE.toStoreVO(store));
        }
        throw new ServiceException(ResultCode.USER_NOT_LOGIN);
    }
}
