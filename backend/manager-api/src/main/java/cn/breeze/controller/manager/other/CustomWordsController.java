package cn.breeze.controller.manager.other;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.search.convert.SearchConvertMapper;
import cn.breeze.modules.search.entity.vo.CustomWordsVO;
import cn.breeze.modules.search.service.CustomWordsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,自定义分词接口
 */
@Slf4j
@RestController
@Tag(name = "管理端,自定义分词接口")
@RequestMapping("/manager/other/customWords")
@RequiredArgsConstructor
@Validated
public class CustomWordsController {

    private final CustomWordsService customWordsService;

    @Operation(summary = "添加自定义分词")
    @PostMapping
    public ResultMessage<CustomWordsVO> addCustomWords(@Valid CustomWordsVO customWords) {
        customWordsService.addCustomWords(customWords);
        return ResultUtil.data(customWords);
    }

    @Operation(summary = "修改自定义分词")
    @PutMapping
    public ResultMessage<CustomWordsVO> updateCustomWords(@Valid CustomWordsVO customWords) {
        customWordsService.updateCustomWords(customWords);
        return ResultUtil.data(customWords);
    }

    @Operation(summary = "删除自定义分词")
    @DeleteMapping("/{id}")
    public ResultMessage<String> deleteCustomWords(
            @Parameter(description = "文章ID", required = true) @NotNull @PathVariable String id) {
        customWordsService.deleteCustomWords(id);
        return ResultUtil.success();
    }

    @Operation(summary = "分页获取自定义分词")
    @GetMapping("/page")
    public ResultMessage<IPage<CustomWordsVO>> getCustomWords(
            @Parameter(description = "分词", required = true) @RequestParam String words, PageVO pageVo) {
        return ResultUtil.data(customWordsService
                .getCustomWordsByPage(words, pageVo)
                .convert(SearchConvertMapper.INSTANCE::toCustomWordsVO));
    }
}
