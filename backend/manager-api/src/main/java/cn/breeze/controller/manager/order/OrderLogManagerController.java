package cn.breeze.controller.manager.order;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import cn.breeze.modules.order.trade.entity.vo.OrderLogVO;
import cn.breeze.modules.order.trade.service.OrderLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端,订单日志管理接口
 *
 * @author Chopper
 * @since 2020/11/17 4:34 下午
 */
@RestController
@Tag(name = "管理端,订单日志管理接口")
@RequestMapping("/manager/order/orderLog")
@RequiredArgsConstructor
public class OrderLogManagerController {
    private final OrderLogService orderLogService;

    @Operation(description = "通过id获取")
    @Parameter(name = "id", description = "订单日志ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<OrderLogVO> get(@PathVariable String id) {

        return ResultUtil.data(OrderConvertMapper.INSTANCE.toOrderLogVO(orderLogService.getById(id)));
    }

    @Operation(description = "分页获取")
    @Parameter(name = "entity", description = "查询参数")
    @Parameter(name = "searchVo", description = "分页参数")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping("/getByPage")
    public ResultMessage<IPage<OrderLogVO>> getByPage(OrderLog entity, SearchVO searchVo, PageVO page) {
        return ResultUtil.data(
                orderLogService.getByPage(entity, searchVo, page).convert(OrderConvertMapper.INSTANCE::toOrderLogVO));
    }
}
