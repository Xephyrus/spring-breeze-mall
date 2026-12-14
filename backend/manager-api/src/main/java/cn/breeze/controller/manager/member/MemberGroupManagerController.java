package cn.breeze.controller.manager.member;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.MemberGroup;
import cn.breeze.modules.member.entity.vo.MemberGroupUserVO;
import cn.breeze.modules.member.entity.vo.MemberGroupVO;
import cn.breeze.modules.member.service.MemberGroupService;
import cn.breeze.modules.member.service.MemberGroupUserService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "管理端,客户分组接口")
@RequestMapping("/manager/member/memberGroup")
@RequiredArgsConstructor
public class MemberGroupManagerController {

    private final MemberGroupService memberGroupService;

    private final MemberGroupUserService memberGroupUserService;

    @Operation(description = "通过id获取客户分组")
    @Parameter(name = "id", description = "客户分组ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<MemberGroupVO> get(@PathVariable String id) {
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberGroupVO(memberGroupService.getById(id)));
    }

    @Operation(description = "获取客户分组分页")
    @Parameter(name = "page", description = "分页参数")
    @GetMapping("/getByPage")
    public ResultMessage<IPage<MemberGroupVO>> getByPage(PageVO page) {
        IPage<MemberGroup> result = memberGroupService.page(PageUtil.initPage(page));
        // 分组列表的「分组人数」列直接读 memberCount，这里一次性补齐
        for (MemberGroup group : result.getRecords()) {
            group.setMemberCount(memberGroupUserService.countByGroupId(group.getId()));
        }
        return ResultUtil.data(result.convert(MemberConvertMapper.INSTANCE::toMemberGroupVO));
    }

    @Operation(description = "添加客户分组")
    @Parameter(name = "memberGroup", description = "客户分组")
    @PostMapping
    public ResultMessage<Object> add(@Validated MemberGroup memberGroup) {
        if (memberGroupService.save(memberGroup)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "修改客户分组")
    @Parameter(name = "id", description = "客户分组ID", required = true)
    @Parameter(name = "memberGroup", description = "客户分组")
    @PutMapping("/update/{id}")
    public ResultMessage<Object> update(@PathVariable String id, MemberGroup memberGroup) {
        if (memberGroupService.updateById(memberGroup)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "删除客户分组")
    @Parameter(name = "id", description = "客户分组ID", required = true)
    @DeleteMapping("/delete/{id}")
    public ResultMessage<Object> delete(@PathVariable String id) {
        long count = memberGroupUserService.countByGroupId(id);
        if (count > 0) {
            return ResultUtil.error(ResultCode.ERROR.code(), "请移除分组下的用户后再删除");
        }
        if (memberGroupService.removeById(id)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "给分组添加客户")
    @Parameter(name = "groupId", description = "客户分组ID", required = true)
    @Parameter(name = "memberIds", description = "客户ID列表", required = true)
    @PostMapping("/{groupId}/users")
    public ResultMessage<Object> addUsers(@PathVariable String groupId, @RequestParam List<String> memberIds) {
        if (memberGroupUserService.updateGroupUsers(groupId, memberIds)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "获取分组下客户分页")
    @Parameter(name = "groupId", description = "客户分组ID", required = true)
    @Parameter(name = "page", description = "分页参数")
    @GetMapping("/{groupId}/users")
    public ResultMessage<IPage<MemberGroupUserVO>> getGroupUsers(@PathVariable String groupId, PageVO page) {
        return ResultUtil.data(memberGroupUserService
                .pageByGroupId(groupId, page)
                .convert(MemberConvertMapper.INSTANCE::toMemberGroupUserVO));
    }

    @Operation(description = "移除分组中的客户")
    @Parameter(name = "groupId", description = "客户分组ID", required = true)
    @Parameter(name = "memberId", description = "客户ID", required = true)
    @DeleteMapping("/{groupId}/user/{memberId}")
    public ResultMessage<Object> removeUser(@PathVariable String groupId, @PathVariable String memberId) {
        if (memberGroupUserService.removeByGroupAndMember(groupId, memberId)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "给客户设定分组")
    @Parameter(name = "memberId", description = "客户ID", required = true)
    @Parameter(name = "groupIds", description = "分组ID列表", required = true)
    @PostMapping("/user/{memberId}/groups")
    public ResultMessage<Object> setUserGroups(@PathVariable String memberId, @RequestParam List<String> groupIds) {
        if (memberGroupUserService.updateUserGroups(memberId, groupIds)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }

    @Operation(description = "批量给客户设定同一分组")
    @Parameter(name = "memberIds", description = "客户ID列表", required = true)
    @Parameter(name = "groupIds", description = "分组ID列表", required = true)
    @PostMapping("/users/groups")
    public ResultMessage<Object> setUsersGroups(
            @RequestParam List<String> memberIds, @RequestParam List<String> groupIds) {
        if (memberGroupUserService.updateUsersGroups(memberIds, groupIds)) {
            return ResultUtil.success(ResultCode.SUCCESS);
        }
        return ResultUtil.error(ResultCode.ERROR);
    }
}
