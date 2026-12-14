package cn.breeze.modules.page.service;

import cn.breeze.modules.page.entity.dos.ArticleCategory;
import cn.breeze.modules.page.entity.vos.ArticleCategoryVO;
import java.util.List;

/**
 * 文章分类业务层
 *
 * @author Bulbasaur
 * @since 2020/11/24 17:07
 */
public interface ArticleCategoryService {

    /**
     * 按主键查询文章分类。
     *
     * @param id 主键
     * @return 文章分类，不存在时返回 null
     */
    ArticleCategory getById(String id);

    /**
     * 添加文章分类
     *
     * @param articleCategory 文章分类
     * @return 文章分类
     */
    ArticleCategory saveArticleCategory(ArticleCategory articleCategory);

    /**
     * 修改文章分类
     *
     * @param articleCategory 文章分类
     * @return 文章分类
     */
    ArticleCategory updateArticleCategory(ArticleCategory articleCategory);

    /**
     * 查询所有的分类，父子关系
     *
     * @return 文章分类
     */
    List<ArticleCategoryVO> allChildren();

    /**
     * 删除文章分类
     *
     * @param id 文章分类id
     * @return 操作状态
     */
    boolean deleteById(String id);
}
