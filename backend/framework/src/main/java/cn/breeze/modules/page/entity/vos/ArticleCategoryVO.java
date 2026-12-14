package cn.breeze.modules.page.entity.vos;

import cn.breeze.modules.page.convert.PageConvertMapper;
import cn.breeze.modules.page.entity.dos.ArticleCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文章分类VO
 *
 * @author Chopper
 * @since 2021-03-26 11:32
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ArticleCategoryVO implements Serializable {

    private String articleCategoryName;
    private String parentId;
    private Integer sort;
    private Integer level;
    private String type;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    @Schema(description = "子菜单")
    private List<ArticleCategoryVO> children = new ArrayList<>();

    public ArticleCategoryVO() {}

    public ArticleCategoryVO(ArticleCategory articleCategory) {
        PageConvertMapper.INSTANCE.copyArticleCategory(articleCategory, this);
    }

    public List<ArticleCategoryVO> getChildren() {
        if (children != null) {
            children.sort(new Comparator<ArticleCategoryVO>() {
                @Override
                public int compare(ArticleCategoryVO o1, ArticleCategoryVO o2) {
                    return o1.getSort().compareTo(o2.getSort());
                }
            });
            return children;
        }
        return null;
    }
}
