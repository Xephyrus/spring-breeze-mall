package cn.breeze.controller.manager.other;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.system.convert.SystemConvertMapper;
import cn.breeze.modules.system.entity.dos.Logistics;
import cn.breeze.modules.system.entity.vo.LogisticsVO;
import cn.breeze.modules.system.service.LogisticsService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,物流公司接口
 *
 * @author Chopper
 * @since 2020/11/17 7:56 下午
 */
@RestController
@Tag(name = "管理端,物流公司接口")
@RequestMapping("/manager/other/logistics")
@RequiredArgsConstructor
@Validated
public class LogisticsManagerController {
    private final LogisticsService logisticsService;

    @Operation(summary = "通过id获取物流公司")
    @GetMapping("/{id}")
    public ResultMessage<LogisticsVO> get(@Parameter(description = "物流公司ID", required = true) @PathVariable String id) {
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toLogisticsVO(logisticsService.getById(id)));
    }

    @Operation(summary = "分页获取物流公司")
    @GetMapping(value = "/getByPage")
    public ResultMessage<IPage<LogisticsVO>> getByPage(PageVO page) {
        return ResultUtil.data(
                logisticsService.page(PageUtil.initPage(page)).convert(SystemConvertMapper.INSTANCE::toLogisticsVO));
    }

    @Operation(summary = "编辑物流公司")
    @PutMapping("/{id}")
    public ResultMessage<LogisticsVO> update(
            @Parameter(description = "物流公司ID", required = true) @NotNull @PathVariable String id,
            @Valid Logistics logistics) {
        logistics.setId(id);
        logisticsService.updateById(logistics);
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toLogisticsVO(logistics));
    }

    @Operation(summary = "添加物流公司")
    @PostMapping
    public ResultMessage<LogisticsVO> save(@Valid Logistics logistics) {
        logisticsService.save(logistics);
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toLogisticsVO(logistics));
    }

    @Operation(summary = "删除物流公司")
    @DeleteMapping("/{id}")
    public ResultMessage<Object> delAllByIds(
            @Parameter(description = "物流公司ID", required = true) @PathVariable String id) {
        logisticsService.removeById(id);
        return ResultUtil.success();
    }
}
