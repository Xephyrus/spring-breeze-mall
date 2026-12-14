package cn.breeze.controller.manager.wechat;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.wechat.convert.WechatConvertMapper;
import cn.breeze.modules.wechat.entity.dos.WechatMessage;
import cn.breeze.modules.wechat.entity.vo.WechatMessageVO;
import cn.breeze.modules.wechat.service.WechatMessageService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,微信消息接口
 *
 * @author Chopper
 * @since 2020/12/2 10:40
 */
@RestController
@Tag(name = "管理端,微信消息接口")
@RequestMapping("/manager/wechat/wechatMessage")
@RequiredArgsConstructor
public class WechatMessageManageController {
    private final WechatMessageService wechatMessageService;

    @GetMapping("/init")
    @Operation(summary = "初始化微信消息")
    @DemoSite
    public ResultMessage<Object> init() {
        wechatMessageService.init();
        return ResultUtil.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查看微信消息详情")
    @Parameter(name = "id", description = "微信消息ID", required = true)
    public ResultMessage<WechatMessageVO> get(@PathVariable String id) {

        WechatMessage wechatMessage = wechatMessageService.getById(id);
        return ResultUtil.data(WechatConvertMapper.INSTANCE.toWechatMessageVO(wechatMessage));
    }

    @GetMapping
    @Operation(summary = "分页获取微信消息")
    @Parameter(name = "page", description = "分页参数", required = true)
    public ResultMessage<IPage<WechatMessageVO>> getByPage(PageVO page) {
        IPage<WechatMessage> data = wechatMessageService.page(PageUtil.initPage(page));
        return ResultUtil.data(data.convert(WechatConvertMapper.INSTANCE::toWechatMessageVO));
    }

    @DemoSite
    @PostMapping
    @Operation(summary = "新增微信消息")
    public ResultMessage<WechatMessageVO> save(WechatMessage wechatMessage) {

        wechatMessageService.save(wechatMessage);
        return ResultUtil.data(WechatConvertMapper.INSTANCE.toWechatMessageVO(wechatMessage));
    }

    @DemoSite
    @PutMapping("/{id}")
    @Operation(summary = "更新微信消息")
    @Parameter(name = "id", description = "微信消息ID", required = true)
    public ResultMessage<WechatMessageVO> update(@PathVariable String id, WechatMessage wechatMessage) {
        wechatMessageService.updateById(wechatMessage);
        return ResultUtil.data(WechatConvertMapper.INSTANCE.toWechatMessageVO(wechatMessage));
    }

    @DemoSite
    @DeleteMapping("/{ids}")
    @Operation(summary = "删除微信消息")
    @Parameter(name = "ids", description = "微信消息ID列表", required = true)
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {
        wechatMessageService.removeByIds(ids);
        return ResultUtil.success();
    }
}
