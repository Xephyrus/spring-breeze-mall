package cn.breeze.controller.wallet;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.wallet.convert.WalletConvertMapper;
import cn.breeze.modules.wallet.entity.vo.WalletLogVO;
import cn.breeze.modules.wallet.service.WalletLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,预存款变动日志记录接口
 *
 * @author pikachu
 * @since 2020/11/16 10:07 下午
 */
@RestController
@Tag(name = "买家端,预存款变动日志记录接口")
@RequestMapping("/buyer/wallet/log")
@RequiredArgsConstructor
public class WalletLogBuyerController {

    private final WalletLogService walletLogService;

    @Operation(description = "分页获取预存款变动日志")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping
    public ResultMessage<IPage<WalletLogVO>> getByPage(PageVO page) {
        // 获取当前登录用户
        AuthUser authUser = UserContext.getCurrentUser();
        return ResultUtil.data(walletLogService
                .memberWalletLogPage(authUser.getId(), page)
                .convert(WalletConvertMapper.INSTANCE::toWalletLogVO));
    }
}
