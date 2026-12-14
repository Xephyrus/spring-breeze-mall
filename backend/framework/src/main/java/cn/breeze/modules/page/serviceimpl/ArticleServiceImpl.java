package cn.breeze.modules.page.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.sensitive.SensitiveWordsHelper;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.page.convert.PageConvertMapper;
import cn.breeze.modules.page.entity.dos.Article;
import cn.breeze.modules.page.entity.dto.ArticleSearchParams;
import cn.breeze.modules.page.entity.enums.ArticleEnum;
import cn.breeze.modules.page.entity.vos.ArticleVO;
import cn.breeze.modules.page.repository.ArticleRepository;
import cn.breeze.modules.page.service.ArticleService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 文章业务层实现
 *
 * @author Chopper
 * @since 2020/11/18 11:40 上午
 */
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;

    @Override
    public boolean save(Article entity) {
        // 过滤文章敏感词
        entity.setTitle(SensitiveWordsHelper.filter(SensitiveFilterScene.ARTICLE, entity.getTitle()));
        entity.setContent(SensitiveWordsHelper.filter(SensitiveFilterScene.ARTICLE, entity.getContent()));
        return articleRepository.insert(entity);
    }

    @Override
    public Article getById(String id) {
        return articleRepository.findById(id).orElse(null);
    }

    @Override
    public IPage<ArticleVO> managerArticlePage(ArticleSearchParams articleSearchParams) {
        articleSearchParams.setSort("a.sort");
        return articleRepository.pageVO(PageUtil.initPage(articleSearchParams), articleSearchParams.queryWrapper());
    }

    @Override
    public IPage<ArticleVO> articlePage(ArticleSearchParams articleSearchParams) {
        articleSearchParams.setSort("a.sort");
        QueryWrapper<ArticleVO> queryWrapper = articleSearchParams.queryWrapper();
        queryWrapper.eq("open_status", true);
        return articleRepository.pageVO(PageUtil.initPage(articleSearchParams), queryWrapper);
    }

    @Override
    public List<Article> list(String categoryId) {

        return articleRepository.listByCategory(categoryId);
    }

    @Override
    public Article updateArticle(Article article) {
        // 过滤文章敏感词
        article.setTitle(SensitiveWordsHelper.filter(SensitiveFilterScene.ARTICLE, article.getTitle()));
        article.setContent(SensitiveWordsHelper.filter(SensitiveFilterScene.ARTICLE, article.getContent()));
        Article oldArticle = articleRepository.findById(article.getId()).orElse(null);
        PageConvertMapper.INSTANCE.copyArticle(article, oldArticle);
        articleRepository.updateById(oldArticle);
        return oldArticle;
    }

    @Override
    public void customRemove(String id) {
        // 判断是否为默认文章
        Article article = articleRepository.findById(id).orElse(null);
        if (article != null && article.getType().equals(ArticleEnum.OTHER.name())) {
            articleRepository.deleteById(id);
        } else {
            throw new ServiceException(ResultCode.ARTICLE_NO_DELETION);
        }
    }

    @Override
    public Article customGet(String id) {
        return articleRepository.findById(id).orElse(null);
    }

    @Override
    public Article customGetByType(String type) {
        if (!Strings.equals(type, ArticleEnum.OTHER.name())) {
            return articleRepository.findByType(type).orElse(null);
        }
        return null;
    }

    @Override
    public Boolean updateArticleStatus(String id, boolean status) {
        Article article = articleRepository.findById(id).orElse(null);
        article.setOpenStatus(status);
        return articleRepository.updateById(article);
    }

    @Override
    public boolean hasArticleInCategory(String categoryId) {
        return articleRepository.countByCategoryId(categoryId) > 0;
    }

    @Override
    public Article updateArticleType(Article article) {
        Article oldArticle = articleRepository.findById(article.getId()).orElse(null);
        PageConvertMapper.INSTANCE.copyArticle(article, oldArticle);
        articleRepository.updateById(oldArticle);
        return oldArticle;
    }
}
