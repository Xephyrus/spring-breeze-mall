package cn.breeze.controller.manager.wxchannels;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.wxchannels.convert.WxChannelConvertMapper;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelOrderSearchParams;
import cn.breeze.modules.wxchannels.entity.vo.WxChannelOrderVO;
import cn.breeze.modules.wxchannels.service.WxChannelOrderService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "管理端,微信视频号订单接口")
@RequestMapping("/manager/wxchannels/order")
@RequiredArgsConstructor
public class WxChannelOrderManagerController {

    private final WxChannelOrderService wxChannelOrderService;

    @GetMapping
    @Operation(summary = "分页获取视频号订单")
    @Parameter(name = "channelOrderSn", description = "订单编号")
    @Parameter(name = "memberNickName", description = "客户昵称")
    @Parameter(name = "goodsName", description = "商品名称")
    @Parameter(name = "status", description = "订单状态")
    @Parameter(name = "scene", description = "下单场景 LIVE,WINDOW")
    @Parameter(name = "startTime", description = "开始时间")
    @Parameter(name = "endTime", description = "结束时间")
    public ResultMessage<IPage<WxChannelOrderVO>> page(WxChannelOrderSearchParams params) {
        return ResultUtil.data(wxChannelOrderService.page(params).convert(WxChannelConvertMapper.INSTANCE::toOrderVO));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查看订单详情")
    public ResultMessage<WxChannelOrderVO> get(@PathVariable String id) {
        return ResultUtil.data(WxChannelConvertMapper.INSTANCE.toOrderVO(wxChannelOrderService.getById(id)));
    }
}
