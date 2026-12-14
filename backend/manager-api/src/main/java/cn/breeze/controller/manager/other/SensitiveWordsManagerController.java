package cn.breeze.controller.manager.other;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.system.convert.SystemConvertMapper;
import cn.breeze.modules.system.entity.dos.SensitiveWords;
import cn.breeze.modules.system.entity.vo.SensitiveWordsVO;
import cn.breeze.modules.system.service.SensitiveWordsService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,敏感词管理接口
 *
 * @author Bulbasaur
 * @since 2020-05-06 15:18:56
 */
@RestController
@Tag(name = "管理端,敏感词管理接口")
@RequestMapping("/manager/other/sensitiveWords")
@RequiredArgsConstructor
public class SensitiveWordsManagerController {

    private final SensitiveWordsService sensitiveWordsService;

    @Operation(summary = "通过id获取")
    @GetMapping("/{id}")
    public ResultMessage<SensitiveWordsVO> get(
            @Parameter(description = "敏感词ID", required = true) @PathVariable String id) {
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toSensitiveWordsVO(sensitiveWordsService.getById(id)));
    }

    @Operation(summary = "分页获取")
    @GetMapping
    public ResultMessage<IPage<SensitiveWordsVO>> getByPage(PageVO page) {
        return ResultUtil.data(sensitiveWordsService
                .page(PageUtil.initPage(page))
                .convert(SystemConvertMapper.INSTANCE::toSensitiveWordsVO));
    }

    @Operation(summary = "添加敏感词")
    @PostMapping
    public ResultMessage<SensitiveWordsVO> add(@Valid SensitiveWords sensitiveWords) {
        sensitiveWordsService.save(sensitiveWords);
        sensitiveWordsService.resetCache();
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toSensitiveWordsVO(sensitiveWords));
    }

    @Operation(summary = "修改敏感词")
    @PutMapping("/{id}")
    public ResultMessage<SensitiveWordsVO> edit(
            @Parameter(description = "敏感词ID", required = true) @PathVariable String id, SensitiveWords sensitiveWords) {
        sensitiveWords.setId(id);
        sensitiveWordsService.updateById(sensitiveWords);
        sensitiveWordsService.resetCache();
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toSensitiveWordsVO(sensitiveWords));
    }

    @Operation(summary = "批量删除")
    @DeleteMapping("/delByIds/{ids}")
    public ResultMessage<Object> delAllByIds(
            @Parameter(description = "敏感词ID", required = true) @PathVariable List<String> ids) {
        sensitiveWordsService.removeByIds(ids);
        sensitiveWordsService.resetCache();
        return ResultUtil.success();
    }
}
