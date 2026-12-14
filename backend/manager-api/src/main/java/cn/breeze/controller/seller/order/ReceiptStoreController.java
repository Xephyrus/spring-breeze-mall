package cn.breeze.controller.seller.order;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dto.OrderReceiptDTO;
import cn.breeze.modules.order.order.entity.dto.ReceiptInvoicingDTO;
import cn.breeze.modules.order.order.entity.dto.ReceiptSearchParams;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.order.service.ReceiptService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,发票接口
 *
 * @author Bulbasaur
 * @since 2020/11/28 14:09
 **/
@RestController
@Tag(name = "店铺端,发票接口")
@RequestMapping("/store/trade/receipt")
@RequiredArgsConstructor
public class ReceiptStoreController {

    private final ReceiptService receiptService;

    private final OrderService orderService;

    @Operation(description = "分页获取")
    @Parameter(name = "page", description = "分页参数")
    @Parameter(name = "receiptSearchParams", description = "发票查询参数")
    @GetMapping
    public ResultMessage<IPage<OrderReceiptDTO>> getByPage(PageVO page, ReceiptSearchParams receiptSearchParams) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        receiptSearchParams.setStoreId(storeId);
        return ResultUtil.data(receiptService.getReceiptData(receiptSearchParams, page));
    }

    @Operation(description = "通过id获取")
    @Parameter(name = "id", description = "发票ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<OrderReceiptDTO> get(@PathVariable String id) {
        return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderReceiptDTO(
                OperationalJudgment.judgment(receiptService.getById(id), o -> o.getMemberId(), o -> o.getStoreId())));
    }

    @Operation(description = "开发票")
    @Parameter(name = "id", description = "发票ID", required = true)
    @PostMapping("/{id}/invoicing")
    public ResultMessage<OrderReceiptDTO> invoicing(
            @PathVariable String id, @Valid ReceiptInvoicingDTO receiptInvoicingDTO) {
        OperationalJudgment.judgment(receiptService.getById(id), o -> o.getMemberId(), o -> o.getStoreId());
        return ResultUtil.data(
                OrderConvertMapper.INSTANCE.toOrderReceiptDTO(receiptService.invoicing(id, receiptInvoicingDTO)));
    }

    @Operation(description = "通过订单编号获取")
    @Parameter(name = "orderSn", description = "订单编号", required = true)
    @GetMapping("/get/orderSn/{orderSn}")
    public ResultMessage<OrderReceiptDTO> getByOrderSn(@PathVariable String orderSn) {
        OperationalJudgment.judgment(orderService.getBySn(orderSn), o -> o.getMemberId(), o -> o.getStoreId());
        return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderReceiptDTO(receiptService.getByOrderSn(orderSn)));
    }
}
