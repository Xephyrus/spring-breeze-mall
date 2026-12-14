package cn.breeze.modules.goods.entity.vos;

import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.Brand;
import cn.breeze.modules.goods.entity.dos.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 分类VO
 *
 * @author paulG
 * @since 2020/12/1
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CategoryVO implements Serializable {

    private String name;
    private String parentId;
    private Integer level;
    private BigDecimal sortOrder;
    private Double commissionRate;
    private String image;
    private Boolean supportChannel;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 3775766246075838410L;

    @Schema(description = "父节点名称")
    private String parentTitle;

    @Schema(description = "子分类列表")
    private List<CategoryVO> children;

    @Schema(description = "分类关联的品牌列表")
    private List<Brand> brandList;

    public CategoryVO(Category category) {
        GoodsConvertMapper.INSTANCE.copyCategory(category, this);
    }

    public CategoryVO(
            String id,
            String createBy,
            Date createTime,
            String updateBy,
            Date updateTime,
            Boolean deleteFlag,
            String name,
            String parentId,
            Integer level,
            BigDecimal sortOrder,
            Double commissionRate,
            String image,
            Boolean supportChannel) {}

    public List<CategoryVO> getChildren() {

        if (children != null) {
            children.sort(new Comparator<CategoryVO>() {
                @Override
                public int compare(CategoryVO o1, CategoryVO o2) {
                    return o1.getSortOrder().compareTo(o2.getSortOrder());
                }
            });
            return children;
        }
        return null;
    }
}
