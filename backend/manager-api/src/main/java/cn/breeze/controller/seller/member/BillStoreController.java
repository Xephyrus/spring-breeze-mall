package cn.breeze.controller.seller.member;

import cn.breeze.common.context.ThreadContextHolder;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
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
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,结算单接口
 *
 * @author Chopper
 * @since 2020/11/17 4:29 下午
 */
@RestController
@Tag(name = "店铺端,结算单接口")
@RequestMapping("/store/order/bill")
@RequiredArgsConstructor
public class BillStoreController {

    private final BillService billService;

    private final StoreFlowService storeFlowService;

    @Operation(summary = "获取结算单分页")
    @GetMapping("/getByPage")
    public ResultMessage<IPage<BillListVO>> getByPage(BillSearchParams billSearchParams) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        billSearchParams.setStoreId(storeId);
        return ResultUtil.data(billService.billPage(billSearchParams));
    }

    @Operation(summary = "通过id获取结算单")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<BillVO> get(@PathVariable String id) {
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toBillVO(
                OperationalJudgment.judgment(billService.getById(id), o -> null, o -> o.getStoreId())));
    }

    @Operation(summary = "获取商家结算单流水分页")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @Parameter(name = "flowType", description = "流水类型:PAY、REFUND")
    @GetMapping("/{id}/getStoreFlow")
    public ResultMessage<IPage<StoreFlowVO>> getStoreFlow(@PathVariable String id, String flowType, PageVO pageVO) {
        OperationalJudgment.judgment(billService.getById(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(storeFlowService
                .getStoreFlow(id, flowType, pageVO)
                .convert(StoreConvertMapper.INSTANCE::toStoreFlowVO));
    }

    @Operation(summary = "获取商家分销订单流水分页")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @GetMapping("/{id}/getDistributionFlow")
    public ResultMessage<IPage<StoreFlowVO>> getDistributionFlow(@PathVariable String id, PageVO pageVO) {
        OperationalJudgment.judgment(billService.getById(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(
                storeFlowService.getDistributionFlow(id, pageVO).convert(StoreConvertMapper.INSTANCE::toStoreFlowVO));
    }

    @Operation(summary = "核对结算单")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @PutMapping("/check/{id}")
    public ResultMessage<Object> examine(@PathVariable String id) {
        OperationalJudgment.judgment(billService.getById(id), o -> null, o -> o.getStoreId());
        billService.check(id);
        return ResultUtil.success();
    }

    @Operation(summary = "下载结算单")
    @Parameter(name = "id", description = "结算单ID", required = true)
    @GetMapping("/downLoad/{id}")
    public void downLoadDeliverExcel(@PathVariable String id) {
        OperationalJudgment.judgment(billService.getById(id), o -> null, o -> o.getStoreId());
        HttpServletResponse response = ThreadContextHolder.getHttpResponse();
        billService.download(response, id);
    }
}
