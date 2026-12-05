package cn.lili.modules.store.entity.vos;

import cn.lili.modules.goods.entity.dos.Category;
import cn.lili.modules.store.convert.StoreConvertMapper;
import io.swagger.v3.oas.annotations.media.Schema;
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
public class StoreManagementCategoryVO extends Category {

    @Schema(description = "已选择")
    private Boolean selected;

    public StoreManagementCategoryVO(Category category) {
        StoreConvertMapper.INSTANCE.copyCategory(category, this);
    }
}
