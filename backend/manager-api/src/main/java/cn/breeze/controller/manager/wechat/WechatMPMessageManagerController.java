package cn.breeze.controller.manager.wechat;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.wechat.convert.WechatConvertMapper;
import cn.breeze.modules.wechat.entity.dos.WechatMPMessage;
import cn.breeze.modules.wechat.entity.vo.WechatMPMessageVO;
import cn.breeze.modules.wechat.service.WechatMPMessageService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author Chopper
 */
@RestController
@Tag(name = "微信小程序消息订阅接口")
@RequestMapping("/manager/wechat/wechatMPMessage")
@RequiredArgsConstructor
public class WechatMPMessageManagerController {
    private final WechatMPMessageService wechatMPMessageService;

    @DemoSite
    @GetMapping("/init")
    @Operation(summary = "初始化微信小程序消息订阅")
    public ResultMessage<Object> init() {
        wechatMPMessageService.init();
        return ResultUtil.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查看微信小程序消息订阅详情")
    @Parameter(name = "id", description = "微信小程序消息订阅ID", required = true)
    public ResultMessage<WechatMPMessageVO> get(@PathVariable String id) {

        WechatMPMessage wechatMPMessage = wechatMPMessageService.getById(id);
        return ResultUtil.data(WechatConvertMapper.INSTANCE.toWechatMPMessageVO(wechatMPMessage));
    }

    @GetMapping
    @Operation(summary = "分页获取微信小程序消息订阅")
    @Parameter(name = "entity", description = "微信小程序消息订阅查询参数", required = true)
    @Parameter(name = "searchVo", description = "分页参数", required = true)
    @Parameter(name = "page", description = "分页参数", required = true)
    public ResultMessage<IPage<WechatMPMessageVO>> getByPage(WechatMPMessage entity, SearchVO searchVo, PageVO page) {
        IPage<WechatMPMessage> data = wechatMPMessageService.getByPage(entity, searchVo, page);
        return new ResultUtil<IPage<WechatMPMessageVO>>()
                .setData(data.convert(WechatConvertMapper.INSTANCE::toWechatMPMessageVO));
    }

    @DemoSite
    @PostMapping
    @Operation(summary = "新增微信小程序消息订阅")
    public ResultMessage<WechatMPMessageVO> save(WechatMPMessage wechatMPMessage) {

        wechatMPMessageService.save(wechatMPMessage);
        return ResultUtil.data(WechatConvertMapper.INSTANCE.toWechatMPMessageVO(wechatMPMessage));
    }

    @DemoSite
    @PutMapping("/{id}")
    @Operation(summary = "更新微信小程序消息订阅")
    @Parameter(name = "id", description = "微信小程序消息订阅ID", required = true)
    @Parameter(name = "wechatMPMessage", description = "微信小程序消息订阅参数", required = true)
    public ResultMessage<WechatMPMessageVO> update(@PathVariable String id, WechatMPMessage wechatMPMessage) {
        wechatMPMessageService.updateById(wechatMPMessage);
        return ResultUtil.data(WechatConvertMapper.INSTANCE.toWechatMPMessageVO(wechatMPMessage));
    }

    @DemoSite
    @DeleteMapping("/{ids}")
    @Operation(summary = "删除微信小程序消息订阅")
    @Parameter(name = "ids", description = "微信小程序消息订阅ID列表", required = true)
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {

        wechatMPMessageService.removeByIds(ids);
        return ResultUtil.success();
    }
}
