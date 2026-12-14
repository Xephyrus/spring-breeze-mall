package cn.breeze.modules.page.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.breeze.modules.page.convert.PageConvertMapper;
import cn.breeze.modules.page.entity.dos.Article;
import cn.breeze.modules.page.entity.vos.ArticleVO;
import org.junit.jupiter.api.Test;

/**
 * 文章视图：详情接口必须带上正文与分类。
 *
 * <p>回归背景：{@code ArticleVO} 原本只有 id/title/articleCategoryName/sort/openStatus 五个字段，
 * 详情接口（{@code GET /manager/other/article/{id}}、{@code /type/{type}}）拿不到 {@code content}。
 * 管理端编辑文章页把 {@code res.result.content} 读成空串后原样提交，会把原正文清空；
 * 卖家端公告详情也因缺少正文而渲染空白。
 *
 * <p>这里守住「实体 → VO 映射会带上 content / categoryId / type」，
 * 列表 SQL 只 select 部分列，所以列表里 content 为空属预期。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
class ArticleVoMappingTest {

    @Test
    void articleVoMustCarryContentAndCategory() {
        Article article = new Article();
        article.setId("article-1");
        article.setTitle("关于发货时效的说明");
        article.setCategoryId("category-1");
        article.setSort(3);
        article.setOpenStatus(true);
        article.setContent("<p>正文内容</p>");
        article.setType("NOTICE");

        ArticleVO vo = PageConvertMapper.INSTANCE.toArticleVO(article);

        assertEquals("article-1", vo.getId());
        assertEquals("关于发货时效的说明", vo.getTitle());
        assertEquals("category-1", vo.getCategoryId(), "编辑页依赖 categoryId 回显分类");
        assertEquals("<p>正文内容</p>", vo.getContent(), "编辑页依赖 content 回显正文，缺失会导致保存时清空原文");
        assertEquals("NOTICE", vo.getType());
        assertEquals(3, vo.getSort());
        assertEquals(Boolean.TRUE, vo.getOpenStatus());
    }
}
