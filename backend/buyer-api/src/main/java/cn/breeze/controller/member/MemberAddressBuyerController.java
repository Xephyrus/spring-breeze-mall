package cn.breeze.controller.member;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.MemberAddress;
import cn.breeze.modules.member.entity.dto.MemberAddressSaveDTO;
import cn.breeze.modules.member.entity.vo.MemberAddressVO;
import cn.breeze.modules.member.service.MemberAddressService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端,客户地址接口
 *
 * @author Bulbasaur
 * @since 2020/11/16 10:07 下午
 */
@RestController
@Tag(name = "买家端,客户地址接口")
@RequestMapping("/buyer/member/address")
@RequiredArgsConstructor
public class MemberAddressBuyerController {

    /**
     * 客户收件地址
     */
    private final MemberAddressService memberAddressService;

    @Operation(summary = "获取客户收件地址分页列表")
    @GetMapping
    public ResultMessage<IPage<MemberAddressVO>> page(PageVO page) {
        return ResultUtil.data(memberAddressService
                .getAddressByMember(page, UserContext.getCurrentUser().getId())
                .convert(MemberConvertMapper.INSTANCE::toAddressVO));
    }

    @Operation(summary = "根据ID获取客户收件地址")
    @Parameter(name = "id", description = "客户地址ID")
    @GetMapping("/get/{id}")
    public ResultMessage<MemberAddressVO> getShippingAddress(@PathVariable String id) {
        return ResultUtil.data(MemberConvertMapper.INSTANCE.toAddressVO(memberAddressService.getMemberAddress(id)));
    }

    @Operation(summary = "获取当前客户默认收件地址")
    @GetMapping("/get/default")
    public ResultMessage<MemberAddressVO> getDefaultShippingAddress() {
        return ResultUtil.data(
                MemberConvertMapper.INSTANCE.toAddressVO(memberAddressService.getDefaultMemberAddress()));
    }

    @Operation(summary = "新增客户收件地址")
    @PostMapping
    public ResultMessage<MemberAddressVO> addShippingAddress(@Valid MemberAddressSaveDTO dto) {
        // 添加客户地址：memberId 一律用当前登录人，防止请求体伪造
        MemberAddress shippingAddress = MemberConvertMapper.INSTANCE.toAddressEntity(dto);
        shippingAddress.setMemberId(
                Objects.requireNonNull(UserContext.getCurrentUser()).getId());
        if (Objects.isNull(shippingAddress.getIsDefault())) {
            shippingAddress.setIsDefault(false);
        }
        return ResultUtil.data(
                MemberConvertMapper.INSTANCE.toAddressVO(memberAddressService.saveMemberAddress(shippingAddress)));
    }

    @Operation(summary = "修改客户收件地址")
    @PutMapping
    public ResultMessage<MemberAddressVO> editShippingAddress(@Valid MemberAddressSaveDTO dto) {
        OperationalJudgment.judgment(memberAddressService.getById(dto.getId()), o -> o.getMemberId(), o -> null);
        MemberAddress shippingAddress = MemberConvertMapper.INSTANCE.toAddressEntity(dto);
        shippingAddress.setMemberId(
                Objects.requireNonNull(UserContext.getCurrentUser()).getId());
        return ResultUtil.data(
                MemberConvertMapper.INSTANCE.toAddressVO(memberAddressService.updateMemberAddress(shippingAddress)));
    }

    @Operation(summary = "删除客户收件地址")
    @Parameter(name = "id", description = "客户地址ID")
    @DeleteMapping("/delById/{id}")
    public ResultMessage<Object> delShippingAddressById(@PathVariable String id) {
        OperationalJudgment.judgment(memberAddressService.getById(id), o -> o.getMemberId(), o -> null);
        memberAddressService.removeMemberAddress(id);
        return ResultUtil.success();
    }
}
