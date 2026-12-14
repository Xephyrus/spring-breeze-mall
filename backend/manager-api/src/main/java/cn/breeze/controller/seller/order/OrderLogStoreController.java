package cn.breeze.controller.seller.order;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.service.OrderService;
import cn.breeze.modules.order.trade.entity.vo.OrderLogVO;
import cn.breeze.modules.order.trade.service.OrderLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,订单日志接口
 *
 * @author Chopper
 * @since 2020/12/5
 **/
@RestController
@Tag(name = "店铺端,订单日志接口")
@RequestMapping("/store/order/orderLog")
@RequiredArgsConstructor
public class OrderLogStoreController {

    private final OrderLogService orderLogService;

    private final OrderService orderService;

    @Operation(description = "通过订单编号获取订单日志")
    @Parameter(name = "orderSn", description = "订单编号", required = true)
    @GetMapping("/{orderSn}")
    public ResultMessage<List<OrderLogVO>> get(@PathVariable String orderSn) {
        OperationalJudgment.judgment(orderService.getBySn(orderSn), o -> o.getMemberId(), o -> o.getStoreId());
        return ResultUtil.data(orderLogService.getOrderLog(orderSn).stream()
                .map(OrderConvertMapper.INSTANCE::toOrderLogVO)
                .collect(java.util.stream.Collectors.toList()));
    }
}
