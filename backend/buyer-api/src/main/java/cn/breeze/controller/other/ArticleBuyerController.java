package cn.breeze.controller.other;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.page.convert.PageConvertMapper;
import cn.breeze.modules.page.entity.dto.ArticleSearchParams;
import cn.breeze.modules.page.entity.vos.ArticleCategoryVO;
import cn.breeze.modules.page.entity.vos.ArticleVO;
import cn.breeze.modules.page.service.ArticleCategoryService;
import cn.breeze.modules.page.service.ArticleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 买家端,文章接口
 *
 * @author Chopper
 * @since 2020/11/16 10:02 下午
 */
@Tag(name = "买家端,文章接口")
@RestController
@RequestMapping("/buyer/other/article")
@RequiredArgsConstructor
@Validated
public class ArticleBuyerController {

    /**
     * 文章
     */
    private final ArticleService articleService;

    /**
     * 文章分类
     */
    private final ArticleCategoryService articleCategoryService;

    @Operation(summary = "获取文章分类列表")
    @GetMapping("/articleCategory/list")
    public ResultMessage<List<ArticleCategoryVO>> getArticleCategoryList() {
        return ResultUtil.data(articleCategoryService.allChildren());
    }

    @Operation(summary = "分页获取")
    @GetMapping
    public ResultMessage<IPage<ArticleVO>> getByPage(ArticleSearchParams articleSearchParams) {
        return ResultUtil.data(articleService.articlePage(articleSearchParams));
    }

    @Operation(summary = "通过id获取文章")
    @Parameter(name = "id", description = "文章ID", required = true)
    @GetMapping("/get/{id}")
    public ResultMessage<ArticleVO> get(@NotNull(message = "文章ID") @PathVariable("id") String id) {
        return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.customGet(id)));
    }

    @Operation(description = "通过类型获取文章")
    @Parameter(name = "type", description = "文章类型", required = true)
    @GetMapping("/type/{type}")
    public ResultMessage<ArticleVO> getByType(@NotNull(message = "文章类型") @PathVariable("type") String type) {
        return ResultUtil.data(PageConvertMapper.INSTANCE.toArticleVO(articleService.customGetByType(type)));
    }
}
