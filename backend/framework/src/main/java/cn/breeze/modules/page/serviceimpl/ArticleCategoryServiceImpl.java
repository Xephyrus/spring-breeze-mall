package cn.breeze.modules.page.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.sensitive.SensitiveWordsHelper;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.modules.page.entity.dos.ArticleCategory;
import cn.breeze.modules.page.entity.enums.ArticleCategoryEnum;
import cn.breeze.modules.page.entity.vos.ArticleCategoryVO;
import cn.breeze.modules.page.repository.ArticleCategoryRepository;
import cn.breeze.modules.page.service.ArticleCategoryService;
import cn.breeze.modules.page.service.ArticleService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 文章分类业务层实现
 *
 * @author pikachu
 * @since 2020-05-5 15:10:16
 */
@Service
@RequiredArgsConstructor
public class ArticleCategoryServiceImpl implements ArticleCategoryService {

    /**
     * 缓存
     */
    private final Cache<Object> cache;
    /**
     * 文章
     */
    private final ArticleService articleService;

    private final ArticleCategoryRepository articleCategoryRepository;
    /**
     * 顶级父分类ID
     */
    private static final String ROOT_PARENT_ID = "0";
    /**
     * 最大分类等级
     */
    private static final int MAX_LEVEL = 2;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleCategory saveArticleCategory(ArticleCategory articleCategory) {
        // 过滤文章分类名称敏感词
        articleCategory.setArticleCategoryName(
                SensitiveWordsHelper.filter(SensitiveFilterScene.ARTICLE, articleCategory.getArticleCategoryName()));
        String parentKey = resolveParentKey(articleCategory.getParentId());
        // 层级由父级推导，不信任前端传值：前端若把子分类的 level 传成 0，
        // 分类树会把它当成一级分类挂到根上（见 initCategory 按 level==0 判定根节点）。
        int level = resolveLevel(parentKey);
        articleCategory.setParentId(parentKey);
        articleCategory.setLevel(level);
        // 同级重名校验：同一父级下不允许重名，不同父级下允许（如两个一级分类下都有「公告」）
        assertNameAvailable(articleCategory.getArticleCategoryName(), parentKey, null);
        articleCategory.setType(ArticleCategoryEnum.OTHER.name());
        articleCategoryRepository.insert(articleCategory);
        // 清除文章分类缓存
        this.clearCache();
        return articleCategory;
    }

    @Override
    public ArticleCategory updateArticleCategory(ArticleCategory articleCategory) {
        ArticleCategory exist =
                articleCategoryRepository.findById(articleCategory.getId()).orElse(null);
        if (exist == null) {
            throw new ServiceException(ResultCode.ARTICLE_CATEGORY_NOT_EXIST);
        }
        // 过滤文章分类名称敏感词
        articleCategory.setArticleCategoryName(
                SensitiveWordsHelper.filter(SensitiveFilterScene.ARTICLE, articleCategory.getArticleCategoryName()));
        String parentKey = resolveParentKey(articleCategory.getParentId());
        int level = resolveLevel(parentKey);
        articleCategory.setParentId(parentKey);
        articleCategory.setLevel(level);
        assertNameAvailable(articleCategory.getArticleCategoryName(), parentKey, articleCategory.getId());
        // 默认分类（公告/帮助等）的类型不允许被改写，否则会绕过「默认分类不可删除」的保护
        articleCategory.setType(exist.getType());
        if (articleCategoryRepository.updateById(articleCategory)) {
            // 清除文章分类
            this.clearCache();
            // 返回更新后的对象：原先返回的是「重名查询」的中间结果，正常路径下是 null
            return articleCategory;
        }
        return null;
    }

    @Override
    public boolean deleteById(String id) {
        ArticleCategory exist = articleCategoryRepository.findById(id).orElse(null);
        if (exist == null) {
            // 原实现直接 exist.getType() 会 NPE，前端只看到 500
            throw new ServiceException(ResultCode.ARTICLE_CATEGORY_NOT_EXIST);
        }

        // 查看文章分类下是否有分类
        if (articleCategoryRepository.countByParentId(id) > 0) {
            throw new ServiceException(ResultCode.ARTICLE_CATEGORY_DELETE_ERROR);
        }

        // 查看文章分类下是否有文章
        if (articleService.hasArticleInCategory(id)) {
            throw new ServiceException(ResultCode.ARTICLE_CATEGORY_HAS_ARTICLE);
        }
        // 判断是否为默认的分类（类型枚举应取文章分类枚举，而不是文章类型枚举）
        if (!ArticleCategoryEnum.OTHER.name().equals(exist.getType())) {
            throw new ServiceException(ResultCode.ARTICLE_CATEGORY_NO_DELETION);
        }

        // 清除文章分类缓存
        this.clearCache();
        // 删除文章分类
        return articleCategoryRepository.deleteById(id);
    }

    @Override
    public ArticleCategory getById(String id) {
        return articleCategoryRepository.findById(id).orElse(null);
    }

    @Override
    public List<ArticleCategoryVO> allChildren() {
        // 从缓存取所有的分类
        List<ArticleCategoryVO> articleCategories = cache.get(CachePrefix.ARTICLE_CATEGORY.getPrefix());
        if (articleCategories == null) {
            // 调用初始化分类缓存方法
            articleCategories = initCategory();
        }
        return articleCategories;
    }

    /**
     * 解析父级 ID：空值一律归到顶级，避免出现「父级为 null 的孤儿分类」。
     *
     * @param parentId 原始父级 ID
     * @return 规范化后的父级 ID
     */
    private String resolveParentKey(String parentId) {
        return StringUtils.isEmpty(parentId) ? ROOT_PARENT_ID : parentId;
    }

    /**
     * 根据父级推导分类层级并校验层级上限。
     *
     * @param parentKey 规范化后的父级 ID
     * @return 分类层级（顶级为 0）
     */
    private int resolveLevel(String parentKey) {
        if (ROOT_PARENT_ID.equals(parentKey)) {
            return 0;
        }
        ArticleCategory parent = articleCategoryRepository.findById(parentKey).orElse(null);
        if (parent == null) {
            throw new ServiceException(ResultCode.ARTICLE_CATEGORY_PARENT_NOT_EXIST);
        }
        int level = (parent.getLevel() == null ? 0 : parent.getLevel()) + 1;
        if (level >= MAX_LEVEL) {
            throw new ServiceException(ResultCode.ARTICLE_CATEGORY_BEYOND_TWO);
        }
        return level;
    }

    /**
     * 校验同一父级下分类名称是否重复。
     *
     * @param name      分类名称
     * @param parentKey 父级 ID
     * @param selfId    更新时排除自身
     */
    private void assertNameAvailable(String name, String parentKey, String selfId) {
        ArticleCategory duplicate =
                articleCategoryRepository.findDuplicate(name, parentKey, selfId).orElse(null);
        if (duplicate != null) {
            throw new ServiceException(ResultCode.ARTICLE_CATEGORY_NAME_EXIST);
        }
    }

    /**
     * 初始化所有文章分类
     *
     * @return 文章分类集合
     */
    private List<ArticleCategoryVO> initCategory() {
        List<ArticleCategory> articleCategories = articleCategoryRepository.listAll();
        List<ArticleCategoryVO> tree = new ArrayList<>();
        articleCategories.forEach(item -> {
            Integer level = item.getLevel();
            if (level == null || level == 0) {
                ArticleCategoryVO articleCategoryVO = new ArticleCategoryVO(item);
                initChild(articleCategoryVO, articleCategories);
                tree.add(articleCategoryVO);
            }
        });
        // 一级、二级菜单都按 sort 升序（下级原先没有排序，取的是数据库顺序）
        tree.sort(Comparator.comparing(ArticleCategoryVO::getSort, Comparator.nullsLast(Integer::compareTo)));
        cache.put(CachePrefix.ARTICLE_CATEGORY.getPrefix(), tree);

        return tree;
    }

    /**
     * 递归初始化子树
     * 父分类 ID 为空的历史记录不匹配任何父节点；顶级分类仍按层级规则保留。
     *
     * @param tree              树结构
     * @param articleCategories 数据库对象集合
     */
    private void initChild(ArticleCategoryVO tree, List<ArticleCategory> articleCategories) {
        if (articleCategories == null) {
            return;
        }
        articleCategories.stream()
                .filter(item -> tree.getId() != null && tree.getId().equals(item.getParentId()))
                .forEach(child -> {
                    ArticleCategoryVO childTree = new ArticleCategoryVO(child);
                    initChild(childTree, articleCategories);
                    tree.getChildren().add(childTree);
                });
        tree.getChildren()
                .sort(Comparator.comparing(ArticleCategoryVO::getSort, Comparator.nullsLast(Integer::compareTo)));
    }

    /**
     * 清除缓存中的文章分类
     */
    private void clearCache() {
        cache.remove(CachePrefix.ARTICLE_CATEGORY.getPrefix());
    }
}
