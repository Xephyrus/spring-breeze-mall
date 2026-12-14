package cn.breeze.controller.other;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.system.convert.SystemConvertMapper;
import cn.breeze.modules.system.entity.vo.LogisticsVO;
import cn.breeze.modules.system.service.LogisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,物流公司接口
 *
 * @author Bulbasaur
 * @since 2020-05-5 15:10:16
 */
@RestController
@Tag(name = "买家端,物流公司接口")
@RequestMapping("/buyer/other/logistics")
@RequiredArgsConstructor
public class LogisticsBuyerController {

    private final LogisticsService logisticsService;

    @Operation(summary = "分页获取物流公司")
    @GetMapping
    public ResultMessage<List<LogisticsVO>> getByPage() {
        return ResultUtil.data(logisticsService.getOpenLogistics().stream()
                .map(SystemConvertMapper.INSTANCE::toLogisticsVO)
                .collect(java.util.stream.Collectors.toList()));
    }
}
