package cn.breeze.controller.manager.order;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.order.aftersale.convert.AfterSaleConvertMapper;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSaleReason;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleReasonVO;
import cn.breeze.modules.order.aftersale.service.AfterSaleReasonService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,售后原因接口
 *
 * @author Bulbasaur
 * @since 2021/1/6 14:11
 */
@RestController
@RequestMapping("/manager/order/afterSaleReason")
@Tag(name = "管理端,售后原因接口")
@RequiredArgsConstructor
public class AfterSaleReasonManagerController {

    /**
     * 售后原因
     */
    private final AfterSaleReasonService afterSaleReasonService;

    @Operation(description = "查看售后原因")
    @Parameter(name = "id", description = "售后原因ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<AfterSaleReasonVO> get(@PathVariable String id) {

        return ResultUtil.data(AfterSaleConvertMapper.INSTANCE.toAfterSaleReasonVO(afterSaleReasonService.getById(id)));
    }

    @Operation(description = "分页获取售后原因")
    @Parameter(name = "serviceType", description = "售后类型", required = true)
    @GetMapping("/getByPage")
    public ResultMessage<IPage<AfterSaleReasonVO>> getByPage(PageVO page, @RequestParam String serviceType) {
        return ResultUtil.data(afterSaleReasonService
                .pageByServiceType(page, serviceType)
                .convert(AfterSaleConvertMapper.INSTANCE::toAfterSaleReasonVO));
    }

    @Operation(description = "添加售后原因")
    @Parameter(name = "afterSaleReason", description = "售后原因", required = true)
    @PostMapping
    public ResultMessage<AfterSaleReasonVO> save(@Valid AfterSaleReason afterSaleReason) {
        afterSaleReasonService.save(afterSaleReason);
        return ResultUtil.data(AfterSaleConvertMapper.INSTANCE.toAfterSaleReasonVO(afterSaleReason));
    }

    @Operation(description = "修改售后原因")
    @Parameter(name = "id", description = "售后原因ID", required = true)
    @PutMapping("update/{id}")
    public ResultMessage<AfterSaleReasonVO> update(
            @Valid AfterSaleReason afterSaleReason, @PathVariable("id") String id) {
        afterSaleReason.setId(id);
        return ResultUtil.data(AfterSaleConvertMapper.INSTANCE.toAfterSaleReasonVO(
                afterSaleReasonService.editAfterSaleReason(afterSaleReason)));
    }

    @Operation(description = "删除售后原因")
    @Parameter(name = "id", description = "售后原因ID", required = true)
    @DeleteMapping("/delByIds/{id}")
    public ResultMessage<Object> delAllByIds(@PathVariable String id) {
        afterSaleReasonService.removeById(id);
        return ResultUtil.success();
    }
}
