package cn.breeze.controller.manager.message;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.system.convert.SystemConvertMapper;
import cn.breeze.modules.system.entity.dos.ServiceNotice;
import cn.breeze.modules.system.entity.vo.ServiceNoticeVO;
import cn.breeze.modules.system.service.ServiceNoticeService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,服务订阅消息接口
 *
 * @author Chopper
 * @since 2020/11/17 4:33 下午
 */
@RestController
@Tag(name = "管理端,服务订阅消息接口")
@RequestMapping("/manager/message/serviceNotice")
@RequiredArgsConstructor
public class ServiceNoticeManagerController {
    private final ServiceNoticeService serviceNoticeService;

    @Operation(summary = "查看服务订阅消息详情")
    @Parameter(name = "id", description = "服务订阅消息ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<ServiceNoticeVO> get(@PathVariable String id) {
        ServiceNotice serviceNotice = serviceNoticeService.getById(id);
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toServiceNoticeVO(serviceNotice));
    }

    @Operation(summary = "分页获取服务订阅消息")
    @Parameter(name = "entity", description = "服务订阅消息查询实体")
    @Parameter(name = "searchVo", description = "分页查询参数")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping("/page")
    public ResultMessage<IPage<ServiceNoticeVO>> getByPage(ServiceNotice entity, SearchVO searchVo, PageVO page) {
        return ResultUtil.data(serviceNoticeService
                .getByPage(entity, searchVo, page)
                .convert(SystemConvertMapper.INSTANCE::toServiceNoticeVO));
    }

    @Operation(summary = "新增服务订阅消息")
    @Parameter(name = "serviceNotice", description = "服务订阅消息实体", required = true)
    @PostMapping
    public ResultMessage<ServiceNoticeVO> save(ServiceNotice serviceNotice) {
        // 标记平台消息
        serviceNotice.setStoreId("-1");
        serviceNoticeService.saveOrUpdate(serviceNotice);
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toServiceNoticeVO(serviceNotice));
    }

    @Operation(summary = "更新服务订阅消息")
    @Parameter(name = "id", description = "服务订阅消息ID", required = true)
    @Parameter(name = "serviceNotice", description = "服务订阅消息实体", required = true)
    @PostMapping("/{id}")
    public ResultMessage<ServiceNoticeVO> update(@PathVariable String id, ServiceNotice serviceNotice) {
        serviceNoticeService.saveOrUpdate(serviceNotice);
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toServiceNoticeVO(serviceNotice));
    }

    @Operation(summary = "删除服务订阅消息")
    @Parameter(name = "ids", description = "服务订阅消息ID列表", required = true)
    @DeleteMapping("/{ids}")
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {
        serviceNoticeService.removeByIds(ids);
        return ResultUtil.success();
    }
}
