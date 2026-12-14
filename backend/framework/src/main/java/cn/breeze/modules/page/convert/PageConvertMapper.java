package cn.breeze.modules.page.convert;

import cn.breeze.modules.page.entity.dos.Article;
import cn.breeze.modules.page.entity.dos.ArticleCategory;
import cn.breeze.modules.page.entity.dos.Feedback;
import cn.breeze.modules.page.entity.dos.PageData;
import cn.breeze.modules.page.entity.vos.ArticleCategoryVO;
import cn.breeze.modules.page.entity.vos.ArticleVO;
import cn.breeze.modules.page.entity.vos.FeedbackVO;
import cn.breeze.modules.page.entity.vos.PageDataDetailVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 页面/文章域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝；
 * 视图/DTO 由业务补充的字段不参与映射，故用 {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PageConvertMapper {

    /** 静态实例 */
    PageConvertMapper INSTANCE = Mappers.getMapper(PageConvertMapper.class);

    /**
     * 文章分类 → 分类视图。
     *
     * @param category 分类
     * @param target   目标视图
     */
    void copyArticleCategory(ArticleCategory category, @MappingTarget ArticleCategoryVO target);

    /**
     * 文章覆盖复制（更新场景：保留 id）。
     *
     * @param source 源文章
     * @param target 目标文章
     */
    void copyArticle(Article source, @MappingTarget Article target);
    /**
     * 页面实体 → 页面详情视图。
     *
     * @param pageData 页面实体
     * @return 页面详情视图
     */
    PageDataDetailVO toPageDataDetailVO(PageData pageData);
    /**
     * 文章实体 → 文章视图。
     *
     * @param article 文章实体
     * @return 文章视图
     */
    ArticleVO toArticleVO(Article article);
    /**
     * 文章分类实体 → 分类视图。
     *
     * @param category 分类实体
     * @return 分类视图
     */
    ArticleCategoryVO toArticleCategoryVO(ArticleCategory category);
    /**
     * 意见反馈 → 视图。
     *
     * @param entity 反馈实体
     * @return 视图
     */
    FeedbackVO toFeedbackVO(Feedback entity);
}
