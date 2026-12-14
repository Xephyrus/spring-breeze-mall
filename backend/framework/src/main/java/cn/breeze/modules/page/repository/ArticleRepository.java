package cn.breeze.modules.page.repository;

import cn.breeze.modules.page.entity.dos.Article;
import cn.breeze.modules.page.entity.vos.ArticleVO;
import cn.breeze.modules.page.mapper.ArticleMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 文章数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class ArticleRepository {

    private final ArticleMapper articleMapper;

    /**
     * 文章分页视图（含分类名）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<ArticleVO> pageVO(IPage<ArticleVO> page, Wrapper<ArticleVO> wrapper) {
        return articleMapper.getArticleList(page, wrapper);
    }

    /**
     * 新增文章。
     *
     * @param article 文章
     * @return 是否成功
     */
    public boolean insert(Article article) {
        return articleMapper.insert(article) > 0;
    }

    /**
     * 按主键查询文章。
     *
     * @param id 主键
     * @return 文章（不存在时为空）
     */
    public Optional<Article> findById(String id) {
        return Optional.ofNullable(articleMapper.selectById(id));
    }

    /**
     * 按文章类型查询文章。
     *
     * @param type 文章类型
     * @return 文章（不存在时为空）
     */
    public Optional<Article> findByType(String type) {
        return Optional.ofNullable(
                articleMapper.selectOne(Wrappers.<Article>lambdaQuery().eq(Article::getType, type)));
    }

    /**
     * 按分类查询文章（分类为空时查全部）。
     *
     * @param categoryId 分类 ID，可为空
     * @return 文章列表
     */
    public List<Article> listByCategory(String categoryId) {
        return articleMapper.selectList(
                Wrappers.<Article>query().eq(categoryId != null && !categoryId.isBlank(), "category_id", categoryId));
    }

    /**
     * 统计某分类下的文章数（删除分类前的占用校验）。
     *
     * @param categoryId 分类 ID
     * @return 数量
     */
    public long countByCategoryId(String categoryId) {
        return articleMapper.selectCount(Wrappers.<Article>lambdaQuery().eq(Article::getCategoryId, categoryId));
    }

    /**
     * 按主键更新文章。
     *
     * @param article 文章
     * @return 是否成功
     */
    public boolean updateById(Article article) {
        return articleMapper.updateById(article) > 0;
    }

    /**
     * 按主键删除文章。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return articleMapper.deleteById(id) > 0;
    }
}
