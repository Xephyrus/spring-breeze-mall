package cn.breeze.controller.distribution;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.distribution.convert.DistributionConvertMapper;
import cn.breeze.modules.distribution.entity.dto.DistributionBankCardAddDTO;
import cn.breeze.modules.distribution.entity.vos.DistributionBankCardVO;
import cn.breeze.modules.distribution.service.DistributionBankCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端 - 分销员银行卡管理接口
 *
 * @author Bulbasaur
 * @since 2026-08-06
 */
@RestController
@Tag(name = "买家端,分销员银行卡管理接口")
@RequestMapping("/buyer/distribution/bank-card")
@Validated
@RequiredArgsConstructor
public class DistributionBankCardBuyerController {

    private final DistributionBankCardService bankCardService;

    @Operation(summary = "查询我的银行卡列表")
    @GetMapping
    public ResultMessage<List<DistributionBankCardVO>> list() {
        return ResultUtil.data(bankCardService.listMyCards().stream()
                .map(DistributionConvertMapper.INSTANCE::toDistributionBankCardVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Operation(summary = "添加银行卡")
    @PostMapping
    public ResultMessage<DistributionBankCardVO> add(@Validated @RequestBody DistributionBankCardAddDTO dto) {
        return ResultUtil.data(
                DistributionConvertMapper.INSTANCE.toDistributionBankCardVO(bankCardService.addCard(dto)));
    }

    @Operation(summary = "删除银行卡")
    @DeleteMapping("/{id}")
    public ResultMessage<Object> delete(@Parameter(description = "银行卡ID", required = true) @PathVariable String id) {
        bankCardService.deleteCard(id);
        return ResultUtil.success();
    }

    @Operation(summary = "设置默认银行卡")
    @PutMapping("/{id}/default")
    public ResultMessage<Object> setDefault(
            @Parameter(description = "银行卡ID", required = true) @PathVariable String id) {
        bankCardService.setDefault(id);
        return ResultUtil.success();
    }
}
