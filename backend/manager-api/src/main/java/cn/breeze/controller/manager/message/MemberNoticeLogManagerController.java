package cn.breeze.controller.manager.message;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.MemberNoticeLog;
import cn.breeze.modules.member.entity.vo.MemberNoticeLogVO;
import cn.breeze.modules.member.service.MemberNoticeLogService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,客户消息接口
 *
 * @author Chopper
 * @since 2020-02-25 14:10:16
 */
@RestController
@Tag(name = "管理端,客户消息接口")
@RequestMapping("/manager/message/memberNoticeLog")
@RequiredArgsConstructor
public class MemberNoticeLogManagerController {
    private final MemberNoticeLogService memberNoticeLogService;

    @Operation(summary = "通过id获取")
    @Parameter(name = "id", description = "客户消息日志ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<MemberNoticeLogVO> get(@PathVariable String id) {
        MemberNoticeLog memberNoticeLog = memberNoticeLogService.getById(id);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberNoticeLogVO(memberNoticeLog));
    }

    @Operation(summary = "获取全部数据")
    @GetMapping("/getAll")
    public ResultMessage<List<MemberNoticeLogVO>> getAll() {
        List<MemberNoticeLog> list = memberNoticeLogService.list();
        return ResultUtil.data(list.stream()
                .map(MemberConvertMapper.INSTANCE::toMemberNoticeLogVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(summary = "分页获取")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping("/getByPage")
    public ResultMessage<IPage<MemberNoticeLogVO>> getByPage(PageVO page) {
        IPage<MemberNoticeLog> data = memberNoticeLogService.page(PageUtil.initPage(page));
        return ResultUtil.data(data.convert(MemberConvertMapper.INSTANCE::toMemberNoticeLogVO));
    }

    @Operation(summary = "编辑或更新数据")
    @Parameter(name = "memberNoticeLog", description = "客户消息日志实体")
    @PostMapping("/insertOrUpdate")
    public ResultMessage<MemberNoticeLogVO> saveOrUpdate(MemberNoticeLog memberNoticeLog) {
        memberNoticeLogService.saveOrUpdate(memberNoticeLog);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberNoticeLogVO(memberNoticeLog));
    }

    @Operation(summary = "批量删除")
    @Parameter(name = "ids", description = "客户消息日志ID列表", required = true)
    @DeleteMapping("/delByIds/{ids}")
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {
        memberNoticeLogService.removeByIds(ids);
        return ResultUtil.success();
    }
}
