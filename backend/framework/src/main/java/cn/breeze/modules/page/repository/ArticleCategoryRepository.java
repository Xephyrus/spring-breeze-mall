package cn.breeze.modules.page.repository;

import cn.breeze.modules.page.entity.dos.ArticleCategory;
import cn.breeze.modules.page.mapper.ArticleCategoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 文章分类数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class ArticleCategoryRepository {

    private final ArticleCategoryMapper articleCategoryMapper;

    /**
     * 新增文章分类。
     *
     * @param category 文章分类
     * @return 是否成功
     */
    public boolean insert(ArticleCategory category) {
        return articleCategoryMapper.insert(category) > 0;
    }

    /**
     * 按主键查询文章分类。
     *
     * @param id 主键
     * @return 文章分类（不存在时为空）
     */
    public Optional<ArticleCategory> findById(String id) {
        return Optional.ofNullable(articleCategoryMapper.selectById(id));
    }

    /**
     * 按主键更新文章分类。
     *
     * @param category 文章分类
     * @return 是否成功
     */
    public boolean updateById(ArticleCategory category) {
        return articleCategoryMapper.updateById(category) > 0;
    }

    /**
     * 按主键删除文章分类。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return articleCategoryMapper.deleteById(id) > 0;
    }

    /**
     * 统计直属子分类数（删除分类前的占用校验）。
     *
     * @param parentId 父分类 ID
     * @return 数量
     */
    public long countByParentId(String parentId) {
        return articleCategoryMapper.selectCount(
                new LambdaQueryWrapper<ArticleCategory>().eq(ArticleCategory::getParentId, parentId));
    }

    /**
     * 查询全部文章分类。
     *
     * @return 文章分类列表
     */
    public List<ArticleCategory> listAll() {
        return articleCategoryMapper.selectList(null);
    }

    /**
     * 查同一父级下的同名分类（编辑时排除自身）。
     *
     * @param name      分类名称
     * @param parentId  父分类 ID
     * @param excludeId 需要排除的主键，可为空
     * @return 同名分类（不存在时为空）
     */
    public Optional<ArticleCategory> findDuplicate(String name, String parentId, String excludeId) {
        return Optional.ofNullable(articleCategoryMapper.selectOne(new LambdaQueryWrapper<ArticleCategory>()
                .eq(ArticleCategory::getArticleCategoryName, name)
                .eq(ArticleCategory::getParentId, parentId)
                .ne(excludeId != null, ArticleCategory::getId, excludeId)));
    }
}
