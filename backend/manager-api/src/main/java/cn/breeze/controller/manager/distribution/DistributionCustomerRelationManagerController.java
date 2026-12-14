package cn.breeze.controller.manager.distribution;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.distribution.entity.dto.DistributionCustomerRelationLogSearchParams;
import cn.breeze.modules.distribution.entity.dto.DistributionCustomerRelationSearchParams;
import cn.breeze.modules.distribution.entity.vos.DistributionCustomerRelationDetailVO;
import cn.breeze.modules.distribution.entity.vos.DistributionCustomerRelationLogVO;
import cn.breeze.modules.distribution.entity.vos.DistributionCustomerRelationVO;
import cn.breeze.modules.distribution.service.DistributionCustomerRelationService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,分销客户关系接口
 *
 * @author Bulbasaur
 * @since 2026-07-28
 */
@RestController
@Tag(name = "管理端,分销客户关系接口")
@RequestMapping("/manager/distribution/customerRelation")
@RequiredArgsConstructor
public class DistributionCustomerRelationManagerController {

    private final DistributionCustomerRelationService customerRelationService;

    @Operation(summary = "客户关系分页")
    @GetMapping
    public ResultMessage<IPage<DistributionCustomerRelationVO>> page(
            DistributionCustomerRelationSearchParams params, PageVO page) {
        return ResultUtil.data(customerRelationService.relationPage(params, page));
    }

    @Operation(summary = "客户关系详情")
    @GetMapping("/{id}")
    public ResultMessage<DistributionCustomerRelationDetailVO> detail(@PathVariable String id) {
        return ResultUtil.data(customerRelationService.getRelationDetail(id));
    }

    @Operation(summary = "客户关系变更日志分页")
    @GetMapping("/log/page")
    public ResultMessage<IPage<DistributionCustomerRelationLogVO>> logPage(
            DistributionCustomerRelationLogSearchParams params, PageVO page) {
        return ResultUtil.data(customerRelationService.logPage(params, page));
    }

    @Operation(summary = "客户关系变更记录")
    @GetMapping("/{id}/logs")
    public ResultMessage<List<DistributionCustomerRelationLogVO>> logs(@PathVariable String id) {
        return ResultUtil.data(customerRelationService.listRelationLogs(id));
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "后台换绑")
    @PutMapping("/rebind")
    public ResultMessage<Object> rebind(
            @RequestParam String memberId,
            @RequestParam String distributionId,
            @RequestParam(required = false) String reason) {
        customerRelationService.adminRebind(memberId, distributionId, reason, null);
        return ResultUtil.success();
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "后台解绑")
    @PutMapping("/unbind")
    public ResultMessage<Object> unbind(@RequestParam String memberId, @RequestParam(required = false) String reason) {
        customerRelationService.adminUnbind(memberId, reason, null);
        return ResultUtil.success();
    }
}
