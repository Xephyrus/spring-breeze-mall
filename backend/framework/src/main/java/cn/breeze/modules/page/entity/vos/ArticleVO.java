package cn.breeze.modules.page.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文章VO
 *
 * @author Chopper
 * @since 2021-03-26 11:32
 */
@Data
public class ArticleVO {

    @Schema(description = "文章ID")
    private String id;

    @Schema(description = "文章标题")
    private String title;

    @Schema(description = "分类名称")
    private String articleCategoryName;

    @Schema(description = "分类ID")
    private String categoryId;

    @Schema(description = "文章排序")
    private Integer sort;

    @Schema(description = "开启状态")
    private Boolean openStatus;

    /**
     * 文章正文。
     *
     * <p>列表查询的 SQL 只 select id/title/sort/category_name/open_status，所以列表里这个字段是 null；
     * 详情接口（{@code GET /manager/other/article/{id}}、{@code /type/{type}}）从实体映射，会带上正文。
     * 管理端编辑文章、卖家端查看公告详情都依赖它。
     */
    @Schema(description = "文章正文（仅详情接口返回，列表为 null）")
    private String content;

    @Schema(description = "文章类型（如隐私协议等特殊页使用）")
    private String type;
}
