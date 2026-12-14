package cn.breeze.controller.manager.goods;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.entity.dto.SpecificationDTO;
import cn.breeze.modules.goods.entity.dto.SpecificationSearchDTO;
import cn.breeze.modules.goods.entity.vo.SpecificationVO;
import cn.breeze.modules.goods.service.SpecificationService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端,商品规格管理接口
 *
 * @author Bulbasaur
 * @since 2020/11/26 16:15
 */
@RestController
@Tag(name = "管理端,商品规格管理接口")
@RequestMapping("/manager/goods/specs")
@RequiredArgsConstructor
public class SpecificationManagerController {

    private final SpecificationService specificationService;

    @Operation(summary = "规格分页列表")
    @Parameter(name = "specificationSearchDTO", description = "规格查询参数")
    @GetMapping
    public ResultMessage<IPage<SpecificationVO>> page(SpecificationSearchDTO specificationSearchDTO) {
        return ResultUtil.data(specificationService.page(specificationSearchDTO));
    }

    @Operation(summary = "规格详细")
    @Parameter(name = "id", description = "规格ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<SpecificationVO> detail(@PathVariable String id) {
        return ResultUtil.data(specificationService.detail(id));
    }

    @Operation(summary = "添加规格")
    @PostMapping
    public ResultMessage<SpecificationDTO> save(@RequestBody @Valid SpecificationDTO specificationDTO) {
        if (specificationService.save(specificationDTO)) {
            return ResultUtil.data(specificationDTO);
        }
        throw new ServiceException(ResultCode.SPEC_SAVE_ERROR);
    }

    @Operation(summary = "编辑规格")
    @PutMapping
    public ResultMessage<SpecificationDTO> update(@RequestBody @Valid SpecificationDTO specificationDTO) {
        if (specificationService.update(specificationDTO)) {
            return ResultUtil.data(specificationDTO);
        }
        throw new ServiceException(ResultCode.SPEC_UPDATE_ERROR);
    }

    @Operation(summary = "通过id删除规格")
    @Parameter(name = "id", description = "规格ID", required = true)
    @DeleteMapping("/{id}")
    public ResultMessage<Object> delById(@PathVariable String id) {
        specificationService.remove(id);
        return ResultUtil.success();
    }
}
