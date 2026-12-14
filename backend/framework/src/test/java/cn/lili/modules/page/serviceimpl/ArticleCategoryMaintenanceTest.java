package cn.lili.modules.page.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.cache.Cache;
import cn.lili.cache.CachePrefix;
import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.modules.page.entity.dos.ArticleCategory;
import cn.lili.modules.page.entity.enums.ArticleCategoryEnum;
import cn.lili.modules.page.entity.vos.ArticleCategoryVO;
import cn.lili.modules.page.repository.ArticleCategoryRepository;
import cn.lili.modules.page.service.ArticleService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * 文章分类维护的校验与返回值。
 *
 * <p>补的是「管理端点了没反应 / 点了报 500」的几处：
 *
 * <ul>
 *   <li>新增时前端把子分类的 level 传成 0 —— 分类树按 `level == 0` 认根节点，子分类会挂到根上；
 *   <li>同级重名没有校验（更新时有，新增时没有，且更新时的重名判断是**全局**的，
 *       导致两个不同一级分类下不能有同名子分类）；
 *   <li>更新成功却返回 null（返回的是重名查询的中间结果）；
 *   <li>删除不存在的分类直接 NPE（`getById(id).getType()`），前端只看到 500。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@SuppressWarnings("unchecked")
class ArticleCategoryMaintenanceTest {

    @Mock
    private Cache<Object> cache;

    @Mock
    private ArticleService articleService;

    @Mock
    private ArticleCategoryRepository articleCategoryRepository;

    @Spy
    @InjectMocks
    private ArticleCategoryServiceImpl service;

    private ArticleCategory category(String id, String parentId, Integer level, Integer sort) {
        ArticleCategory category = new ArticleCategory();
        category.setId(id);
        category.setParentId(parentId);
        category.setLevel(level);
        category.setSort(sort);
        category.setArticleCategoryName("分类" + id);
        category.setType(ArticleCategoryEnum.OTHER.name());
        return category;
    }

    @DisplayName("新增子分类：层级由父级推导，忽略前端传来的 0")
    @Test
    void saveDerivesLevelFromParent() {
        when(articleCategoryRepository.findById("p1")).thenReturn(Optional.of(category("p1", "0", 0, 1)));
        when(articleCategoryRepository.findDuplicate(anyString(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(articleCategoryRepository.insert(any(ArticleCategory.class))).thenReturn(true);

        ArticleCategory input = category("c1", "p1", 0, 1);
        ArticleCategory saved = service.saveArticleCategory(input);

        assertThat(saved.getLevel()).isEqualTo(1);
        assertThat(saved.getParentId()).isEqualTo("p1");
    }

    @DisplayName("新增：父分类不存在时拒绝")
    @Test
    void saveRejectsMissingParent() {
        when(articleCategoryRepository.findById("missing")).thenReturn(Optional.empty());

        ArticleCategory input = category("c1", "missing", 0, 1);

        assertThatThrownBy(() -> service.saveArticleCategory(input))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.ARTICLE_CATEGORY_PARENT_NOT_EXIST);
    }

    @DisplayName("新增：二级分类下不能再挂子分类")
    @Test
    void saveRejectsThirdLevel() {
        when(articleCategoryRepository.findById("p2")).thenReturn(Optional.of(category("p2", "p1", 1, 1)));

        ArticleCategory input = category("c1", "p2", 0, 1);

        assertThatThrownBy(() -> service.saveArticleCategory(input))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.ARTICLE_CATEGORY_BEYOND_TWO);
    }

    @DisplayName("新增：同一父级下重名被拒绝")
    @Test
    void saveRejectsDuplicateNameUnderSameParent() {
        when(articleCategoryRepository.findById("p1")).thenReturn(Optional.of(category("p1", "0", 0, 1)));
        when(articleCategoryRepository.findDuplicate(anyString(), anyString(), any()))
                .thenReturn(Optional.of(category("dup", "p1", 1, 1)));

        ArticleCategory input = category("c1", "p1", 0, 1);

        assertThatThrownBy(() -> service.saveArticleCategory(input))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.ARTICLE_CATEGORY_NAME_EXIST);
        verify(articleCategoryRepository, never()).insert(any(ArticleCategory.class));
    }

    @DisplayName("新增：一级分类（parentId 为空）归到根，不查父级")
    @Test
    void saveTreatsBlankParentAsRoot() {
        when(articleCategoryRepository.findDuplicate(anyString(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(articleCategoryRepository.insert(any(ArticleCategory.class))).thenReturn(true);

        ArticleCategory input = category("r1", null, 5, 1);
        ArticleCategory saved = service.saveArticleCategory(input);

        assertThat(saved.getParentId()).isEqualTo("0");
        assertThat(saved.getLevel()).isZero();
    }

    @DisplayName("更新：成功时返回更新后的对象，而不是 null")
    @Test
    void updateReturnsUpdatedCategory() {
        ArticleCategory exist = category("c1", "0", 0, 1);
        when(articleCategoryRepository.findById("c1")).thenReturn(Optional.of(exist));
        when(articleCategoryRepository.findDuplicate(anyString(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(articleCategoryRepository.updateById(any(ArticleCategory.class))).thenReturn(true);

        ArticleCategory input = category("c1", "0", 0, 2);
        ArticleCategory updated = service.updateArticleCategory(input);

        assertThat(updated).isNotNull();
        assertThat(updated.getSort()).isEqualTo(2);
        verify(cache).remove(CachePrefix.ARTICLE_CATEGORY.getPrefix());
    }

    @DisplayName("更新：分类不存在时给出业务错误")
    @Test
    void updateRejectsMissingCategory() {
        when(articleCategoryRepository.findById(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateArticleCategory(category("none", "0", 0, 1)))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.ARTICLE_CATEGORY_NOT_EXIST);
    }

    @DisplayName("更新：默认分类的类型不允许被改写")
    @Test
    void updateKeepsDefaultCategoryType() {
        ArticleCategory exist = category("c1", "0", 0, 1);
        exist.setType(ArticleCategoryEnum.ANNOUNCEMENT.name());
        when(articleCategoryRepository.findById("c1")).thenReturn(Optional.of(exist));
        when(articleCategoryRepository.findDuplicate(anyString(), anyString(), any()))
                .thenReturn(Optional.empty());
        when(articleCategoryRepository.updateById(any(ArticleCategory.class))).thenReturn(true);

        ArticleCategory input = category("c1", "0", 0, 1);
        input.setType(ArticleCategoryEnum.OTHER.name());
        service.updateArticleCategory(input);

        assertThat(input.getType()).isEqualTo(ArticleCategoryEnum.ANNOUNCEMENT.name());
    }

    @DisplayName("删除：分类不存在时给业务错误，不是 NullPointerException")
    @Test
    void deleteRejectsMissingCategoryWithoutNpe() {
        when(articleCategoryRepository.findById("none")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteById("none"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.ARTICLE_CATEGORY_NOT_EXIST);
    }

    @DisplayName("删除：有子分类时拒绝，且不触发删除")
    @Test
    void deleteRejectsCategoryWithChildren() {
        when(articleCategoryRepository.findById("c1")).thenReturn(Optional.of(category("c1", "0", 0, 1)));
        when(articleCategoryRepository.countByParentId("c1")).thenReturn(2L);

        assertThatThrownBy(() -> service.deleteById("c1"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.ARTICLE_CATEGORY_DELETE_ERROR);
        verify(articleCategoryRepository, never()).deleteById("c1");
    }

    @DisplayName("分类树：二级分类也按 sort 升序（原先取数据库顺序）")
    @Test
    void childrenAreSortedBySort() {
        when(articleCategoryRepository.listAll())
                .thenReturn(List.of(
                        category("root", "0", 0, 1), category("c2", "root", 1, 2), category("c1", "root", 1, 1)));

        List<ArticleCategoryVO> tree = service.allChildren();

        assertThat(tree).hasSize(1);
        assertThat(tree.get(0).getChildren().stream()
                        .map(ArticleCategoryVO::getId)
                        .toList())
                .containsExactly("c1", "c2");
    }
}
