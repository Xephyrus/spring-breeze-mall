package cn.breeze.controller.manager.order;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.context.ThreadContextHolder;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.utils.Numbers;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dto.MemberAddressDTO;
import cn.breeze.modules.order.order.entity.dto.OrderSearchParams;
import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.order.order.entity.vo.OrderInfoVO;
import cn.breeze.modules.order.order.entity.vo.OrderNumVO;
import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.order.order.service.OrderPriceService;
import cn.breeze.modules.order.order.service.OrderService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,订单API
 *
 * @author Chopper
 * @since 2020/11/17 4:34 下午
 */
@RestController
@RequestMapping("/manager/order/order")
@Tag(name = "管理端,订单API")
@RequiredArgsConstructor
@Validated
public class OrderManagerController {

    /**
     * 订单
     */
    private final OrderService orderService;
    /**
     * 订单价格
     */
    private final OrderPriceService orderPriceService;

    @Operation(summary = "查询订单列表分页")
    @GetMapping
    public ResultMessage<IPage<OrderSimpleVO>> queryMineOrder(OrderSearchParams orderSearchParams) {
        return ResultUtil.data(orderService.queryManageByParams(orderSearchParams));
    }

    @Operation(summary = "获取订单数量")
    @Parameter(name = "orderSearchParams", description = "查询参数")
    @GetMapping("/orderNum")
    public ResultMessage<OrderNumVO> getOrderNumVO(OrderSearchParams orderSearchParams) {
        return ResultUtil.data(orderService.getOrderNumVO(orderSearchParams));
    }

    @Operation(summary = "查询订单导出列表")
    @GetMapping("/queryExportOrder")
    public void queryExportOrder(OrderSearchParams orderSearchParams) {
        HttpServletResponse response = ThreadContextHolder.getHttpResponse();
        orderService.queryExportOrder(response, orderSearchParams);
    }

    @Operation(summary = "订单明细")
    @Parameter(name = "orderSn", description = "订单编号", required = true)
    @GetMapping("/{orderSn}")
    public ResultMessage<OrderDetailVO> detail(@PathVariable String orderSn) {
        return ResultUtil.data(orderService.queryDetail(orderSn));
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "确认收款")
    @Parameter(name = "orderSn", description = "订单编号", required = true)
    @PostMapping("/{orderSn}/pay")
    public ResultMessage<Object> payOrder(@PathVariable String orderSn) {
        orderPriceService.adminPayOrder(orderSn);
        return ResultUtil.success();
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "修改收货人信息")
    @Parameter(name = "orderSn", description = "订单sn", required = true)
    @PostMapping("/update/{orderSn}/consignee")
    public ResultMessage<OrderInfoVO> consignee(
            @NotNull(message = "参数非法") @PathVariable String orderSn, @Valid MemberAddressDTO memberAddressDTO) {
        return ResultUtil.data(new OrderInfoVO(orderService.updateConsignee(orderSn, memberAddressDTO), null));
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "修改订单价格")
    @Parameters({
        @Parameter(name = "orderSn", description = "订单sn", required = true),
        @Parameter(name = "price", description = "订单价格", required = true)
    })
    @PutMapping("/update/{orderSn}/price")
    public ResultMessage<OrderInfoVO> updateOrderPrice(
            @PathVariable String orderSn, @NotNull(message = "订单价格不能为空") @RequestParam Double price) {
        if (Numbers.isGreater(Numbers.toBigDecimal(price), Numbers.toBigDecimal(0))) {
            return ResultUtil.data(new OrderInfoVO(orderPriceService.updatePrice(orderSn, price), null));
        } else {
            return ResultUtil.error(ResultCode.ORDER_PRICE_ERROR);
        }
    }

    @PreventDuplicateSubmissions
    @Operation(summary = "取消订单")
    @Parameters({
        @Parameter(name = "orderSn", description = "订单编号", required = true),
        @Parameter(name = "reason", description = "取消原因", required = true)
    })
    @PostMapping("/{orderSn}/cancel")
    public ResultMessage<OrderInfoVO> cancel(@PathVariable String orderSn, @RequestParam String reason) {
        return ResultUtil.data(new OrderInfoVO(orderService.cancel(orderSn, reason), null));
    }

    @Operation(summary = "查询物流踪迹")
    @Parameters({@Parameter(name = "orderSn", description = "订单编号", required = true)})
    @PostMapping("/getTraces/{orderSn}")
    public ResultMessage<Object> getTraces(@NotBlank(message = "订单编号不能为空") @PathVariable String orderSn) {
        return ResultUtil.data(orderService.getTraces(orderSn));
    }

    @Operation(summary = "卖家订单备注")
    @PutMapping("/{orderSn}/sellerRemark")
    public ResultMessage<Object> sellerRemark(@PathVariable String orderSn, @RequestParam String sellerRemark) {
        orderService.updateSellerRemark(orderSn, sellerRemark);
        return ResultUtil.success();
    }
}
