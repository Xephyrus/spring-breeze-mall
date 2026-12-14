package cn.breeze.controller.manager.passport;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dto.ManagerMemberEditDTO;
import cn.breeze.modules.member.entity.dto.MemberAddDTO;
import cn.breeze.modules.member.entity.enums.PointTypeEnum;
import cn.breeze.modules.member.entity.vo.MemberSearchVO;
import cn.breeze.modules.member.entity.vo.MemberVO;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.system.aspect.annotation.SystemLogPoint;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,客户接口
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
@RestController
@Tag(name = "管理端,客户接口")
@RequestMapping("/manager/passport/member")
@RequiredArgsConstructor
public class MemberManagerController {
    private final MemberService memberService;

    @Operation(description = "客户分页列表")
    @Parameter(name = "memberSearchVO", description = "客户查询参数", required = false)
    @Parameter(name = "page", description = "分页参数", required = false)
    @GetMapping
    public ResultMessage<IPage<MemberVO>> getByPage(MemberSearchVO memberSearchVO, PageVO page) {
        return ResultUtil.data(memberService.getMemberPage(memberSearchVO, page));
    }

    @Operation(description = "通过ID获取客户信息")
    @Parameter(name = "id", description = "客户ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<MemberVO> get(@PathVariable String id) {

        return ResultUtil.data(memberService.getMember(id));
    }

    @Operation(description = "添加客户")
    @SystemLogPoint(description = "添加客户", customerLog = "'新增用户名称: ['+#member.username+']'")
    @PostMapping
    public ResultMessage<MemberVO> save(@Valid MemberAddDTO member) {

        return ResultUtil.data(MemberConvertMapper.INSTANCE.toMemberVO(memberService.addMember(member)));
    }

    @DemoSite
    @PreventDuplicateSubmissions
    @SystemLogPoint(description = "修改客户信息", customerLog = "'修改的用户名称: ['+#managerMemberEditDTO.username+']'")
    @Operation(description = "修改客户基本信息")
    @Parameter(name = "managerMemberEditDTO", description = "客户修改参数", required = true)
    @PutMapping
    public ResultMessage<MemberVO> update(@Valid ManagerMemberEditDTO managerMemberEditDTO) {
        return ResultUtil.data(
                MemberConvertMapper.INSTANCE.toMemberVO(memberService.updateMember(managerMemberEditDTO)));
    }

    @DemoSite
    @PreventDuplicateSubmissions
    @SystemLogPoint(description = "修改客户状态", customerLog = "'修改的客户名称: ['+#memberIds+']，是否开启: ['+#disabled+']'")
    @Operation(description = "修改客户状态,开启关闭客户")
    @Parameter(name = "memberIds", description = "客户ID", required = true)
    @Parameter(name = "disabled", description = "是否开启", required = true)
    @PutMapping("/updateMemberStatus")
    public ResultMessage<Object> updateMemberStatus(
            @RequestParam List<String> memberIds, @RequestParam Boolean disabled) {
        memberService.updateMemberStatus(memberIds, disabled);
        return ResultUtil.success();
    }

    @Operation(description = "根据条件查询客户总数")
    @Parameter(name = "memberSearchVO", description = "客户查询参数", required = false)
    @GetMapping("/num")
    public ResultMessage<Long> getByPage(MemberSearchVO memberSearchVO) {
        return ResultUtil.data(memberService.getMemberNum(memberSearchVO));
    }

    @PutMapping("/updateMemberPoint")
    @Operation(summary = "增加用户余额")
    @Parameter(name = "memberId", description = "客户ID", required = true)
    @Parameter(name = "point", description = "积分", required = true)
    @Parameter(name = "type", description = "类型", required = true)
    public ResultMessage<Object> updateMemberPoint(String memberId, Long point, String type) {
        String content = "";
        if (type.equals(PointTypeEnum.INCREASE.name())) {
            content = "运营后台手动增加积分:" + point;
        } else {
            content = "运营后台手动减少积分:" + point;
        }
        if (memberService.updateMemberPoint(
                point, type, memberId, content, cn.breeze.modules.member.entity.enums.PointSourceEnum.ADMIN.name())) {
            return ResultUtil.success();
        }
        return ResultUtil.error();
    }

    @Operation(description = "回收站客户分页列表")
    @Parameter(name = "page", description = "分页参数", required = false)
    @Parameter(name = "mobile", description = "客户手机号，模糊匹配", required = false)
    @GetMapping("/recycle")
    public ResultMessage<IPage<MemberVO>> getRecyclePage(@RequestParam(required = false) String mobile, PageVO page) {
        return ResultUtil.data(
                memberService.getRecycleMemberPage(mobile, page).convert(MemberConvertMapper.INSTANCE::toMemberVO));
    }

    @Operation(description = "恢复回收站客户")
    @Parameter(name = "id", description = "客户ID", required = true)
    @PutMapping("/recycle/{id}/restore")
    public ResultMessage<Object> restoreRecycleMember(@PathVariable String id) {
        memberService.restoreMember(id);
        return ResultUtil.success();
    }

    @Operation(description = "彻底删除回收站客户")
    @Parameter(name = "id", description = "客户ID", required = true)
    @DeleteMapping("/recycle/{id}")
    public ResultMessage<Object> purgeRecycleMember(@PathVariable String id) {
        memberService.purgeMember(id);
        return ResultUtil.success();
    }
}
