package cn.breeze.modules.store.entity.vos;

import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 店铺经营范围
 * @author Bulbasaur
 * @since 2020/12/11 16:18
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class StoreManagementCategoryVO implements Serializable {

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

    @Schema(description = "已选择")
    private Boolean selected;

    public StoreManagementCategoryVO(Category category) {
        StoreConvertMapper.INSTANCE.copyCategory(category, this);
    }
}
