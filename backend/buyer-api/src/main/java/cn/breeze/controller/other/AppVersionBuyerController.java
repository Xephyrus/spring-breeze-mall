package cn.breeze.controller.other;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.system.convert.SystemConvertMapper;
import cn.breeze.modules.system.entity.vo.AppVersionVO;
import cn.breeze.modules.system.service.AppVersionService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,APP版本
 *
 * @author Bulbasaur
 * @since 2021/5/21 11:15 上午
 */
@RestController
@Tag(name = "买家端,APP版本接口")
@RequestMapping("/buyer/other/appVersion")
@RequiredArgsConstructor
public class AppVersionBuyerController {

    private final AppVersionService appVersionService;

    @Operation(description = "获取版本号")
    @Parameter(name = "appType", description = "app类型", required = true)
    @GetMapping("/{appType}")
    public ResultMessage<Object> getAppVersion(@PathVariable String appType) {
        return ResultUtil.data(appVersionService.getAppVersion(appType));
    }

    @Operation(summary = "获取版本号列表")
    @Parameter(name = "appType", description = "app类型", required = true)
    @GetMapping("/appVersion/{appType}")
    public ResultMessage<IPage<AppVersionVO>> appVersion(@PathVariable String appType, PageVO pageVO) {
        return ResultUtil.data(
                appVersionService.pageByType(appType, pageVO).convert(SystemConvertMapper.INSTANCE::toAppVersionVO));
    }
}
