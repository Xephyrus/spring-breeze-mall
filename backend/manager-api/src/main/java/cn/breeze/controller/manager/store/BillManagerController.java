package cn.breeze.controller.manager.store;

import cn.breeze.common.context.ThreadContextHolder;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.order.order.service.StoreFlowService;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dto.BillSearchParams;
import cn.breeze.modules.store.entity.vos.BillListVO;
import cn.breeze.modules.store.entity.vos.BillVO;
import cn.breeze.modules.store.entity.vos.StoreFlowVO;
import cn.breeze.modules.store.service.BillService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,商家结算单接口
 *
 * @author Chopper
 * @since 2020/11/17 7:23 下午
 */
@RestController
@Tag(name = "管理端,商家结算单接口")
@RequestMapping("/manager/order/bill")
@RequiredArgsConstructor
@Validated
public class BillManagerController {
    private final BillService billService;

    private final StoreFlowService storeFlowService;

    @Operation(summary = "通过id获取结算单")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<BillVO> get(@PathVariable @NotNull String id) {
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toBillVO(billService.getById(id)));
    }

    @Operation(summary = "获取结算单分页")
    @Parameter(name = "billSearchParams", description = "结算单查询参数", required = true)
    @GetMapping("/getByPage")
    public ResultMessage<IPage<BillListVO>> getByPage(BillSearchParams billSearchParams) {
        return ResultUtil.data(billService.billPage(billSearchParams));
    }

    @Operation(summary = "获取商家结算单流水分页")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @Parameter(name = "flowType", description = "流水类型:PAY、REFUND")
    @GetMapping("/{id}/getStoreFlow")
    public ResultMessage<IPage<StoreFlowVO>> getStoreFlow(@PathVariable String id, String flowType, PageVO pageVO) {
        return ResultUtil.data(storeFlowService
                .getStoreFlow(id, flowType, pageVO)
                .convert(StoreConvertMapper.INSTANCE::toStoreFlowVO));
    }

    @Operation(summary = "支付结算单")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @PutMapping("/pay/{id}")
    public ResultMessage<Object> pay(@PathVariable String id) {
        billService.complete(id);
        return ResultUtil.success();
    }

    @Operation(summary = "下载结算单")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @GetMapping(value = "/downLoad/{id}", produces = "application/octet-stream")
    public void downLoadDeliverExcel(@PathVariable String id) {
        OperationalJudgment.judgment(billService.getById(id), o -> null, o -> o.getStoreId());
        HttpServletResponse response = ThreadContextHolder.getHttpResponse();
        billService.download(response, id);
    }
}
