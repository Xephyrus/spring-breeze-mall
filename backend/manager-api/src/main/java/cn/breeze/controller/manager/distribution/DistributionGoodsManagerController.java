package cn.breeze.controller.manager.distribution;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.distribution.entity.dto.DistributionGoodsAuditDTO;
import cn.breeze.modules.distribution.entity.dto.DistributionGoodsSearchParams;
import cn.breeze.modules.distribution.entity.vos.DistributionGoodsVO;
import cn.breeze.modules.distribution.service.DistributionGoodsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,分销商品管理接口
 *
 * @author pikachu
 * @since 2020-03-14 23:04:56
 */
@RestController
@Tag(name = "管理端,分销商品管理接口")
@RequestMapping("/manager/distribution/goods")
@RequiredArgsConstructor
public class DistributionGoodsManagerController {

    private final DistributionGoodsService distributionGoodsService;

    @GetMapping("/getByPage")
    @Operation(description = "分页获取")
    public ResultMessage<IPage<DistributionGoodsVO>> getByPage(
            DistributionGoodsSearchParams distributionGoodsSearchParams) {
        return ResultUtil.data(distributionGoodsService.goodsPage(distributionGoodsSearchParams));
    }

    @DeleteMapping("/delByIds/{ids}")
    @Operation(description = "批量删除")
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {

        distributionGoodsService.removeByIds(ids);
        return ResultUtil.success();
    }

    @PreventDuplicateSubmissions
    @PutMapping("/audit")
    @Operation(description = "审核分销商品")
    public ResultMessage<Object> audit(@Valid @RequestBody DistributionGoodsAuditDTO auditDTO) {
        distributionGoodsService.auditDistributionGoods(auditDTO);
        return ResultUtil.success();
    }
}
