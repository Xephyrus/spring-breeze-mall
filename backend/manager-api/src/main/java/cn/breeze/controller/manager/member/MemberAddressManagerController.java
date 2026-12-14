package cn.breeze.controller.manager.member;

import cn.breeze.common.aop.annotation.PreventDuplicateSubmissions;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dto.MemberAddressSaveDTO;
import cn.breeze.modules.member.entity.vo.MemberAddressVO;
import cn.breeze.modules.member.service.MemberAddressService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,客户地址API
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
@RestController
@Tag(name = "管理端,客户地址API")
@RequestMapping("/manager/member/address")
@RequiredArgsConstructor
public class MemberAddressManagerController {
    private final MemberAddressService memberAddressService;

    @Operation(description = "客户地址分页列表")
    @GetMapping("/{memberId}")
    public ResultMessage<IPage<MemberAddressVO>> getByPage(PageVO page, @PathVariable("memberId") String memberId) {
        return ResultUtil.data(memberAddressService
                .getAddressByMember(page, memberId)
                .convert(MemberConvertMapper.INSTANCE::toAddressVO));
    }

    @PreventDuplicateSubmissions
    @Operation(description = "删除客户收件地址")
    @Parameter(name = "id", description = "客户地址ID", required = true)
    @DeleteMapping("/delById/{id}")
    public ResultMessage<Object> delShippingAddressById(@PathVariable String id) {
        memberAddressService.removeMemberAddress(id);
        return ResultUtil.success();
    }

    @Operation(description = "修改客户收件地址")
    @PutMapping
    public ResultMessage<MemberAddressVO> editShippingAddress(@Valid MemberAddressSaveDTO dto) {
        // 修改客户地址
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toAddressVO(
                memberAddressService.updateMemberAddress(MemberConvertMapper.INSTANCE.toAddressEntity(dto))));
    }

    @PreventDuplicateSubmissions
    @Operation(description = "新增客户收件地址")
    @PostMapping
    public ResultMessage<MemberAddressVO> addShippingAddress(@Valid MemberAddressSaveDTO dto) {
        // 添加客户地址
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toAddressVO(
                memberAddressService.saveMemberAddress(MemberConvertMapper.INSTANCE.toAddressEntity(dto))));
    }
}
