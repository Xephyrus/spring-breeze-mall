package cn.breeze.controller.manager.message;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.MemberNoticeSenter;
import cn.breeze.modules.member.entity.vo.MemberNoticeSenterVO;
import cn.breeze.modules.member.service.MemberNoticeSenterService;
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
@RequestMapping("/manager/message/memberNoticeSenter")
@RequiredArgsConstructor
public class MemberNoticeSenterManagerController {
    private final MemberNoticeSenterService memberNoticeSenterService;

    @Operation(summary = "通过id获取")
    @Parameter(name = "id", description = "客户消息ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<MemberNoticeSenterVO> get(@PathVariable String id) {
        MemberNoticeSenter memberNoticeSenter = memberNoticeSenterService.getById(id);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberNoticeSenterVO(memberNoticeSenter));
    }

    @Operation(summary = "获取全部数据")
    @GetMapping("/getAll")
    public ResultMessage<List<MemberNoticeSenterVO>> getAll() {

        List<MemberNoticeSenter> list = memberNoticeSenterService.list();
        return ResultUtil.data(list.stream()
                .map(MemberConvertMapper.INSTANCE::toMemberNoticeSenterVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(summary = "分页获取")
    @Parameter(name = "entity", description = "客户消息查询实体")
    @Parameter(name = "searchVo", description = "分页查询参数")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping("/getByPage")
    public ResultMessage<IPage<MemberNoticeSenterVO>> getByPage(
            MemberNoticeSenter entity, SearchVO searchVo, PageVO page) {
        return ResultUtil.data(memberNoticeSenterService
                .getByPage(entity, searchVo, page)
                .convert(MemberConvertMapper.INSTANCE::toMemberNoticeSenterVO));
    }

    @Operation(summary = "编辑或更新数据")
    @Parameter(name = "memberNoticeSenter", description = "客户消息实体", required = true)
    @PostMapping("/insertOrUpdate")
    public ResultMessage<MemberNoticeSenterVO> saveOrUpdate(MemberNoticeSenter memberNoticeSenter) {

        memberNoticeSenterService.customSave(memberNoticeSenter);
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberNoticeSenterVO(memberNoticeSenter));
    }

    @Operation(summary = "批量删除")
    @Parameter(name = "ids", description = "客户消息ID列表", required = true)
    @DeleteMapping("/delByIds/{ids}")
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {
        memberNoticeSenterService.removeByIds(ids);
        return ResultUtil.success();
    }
}
