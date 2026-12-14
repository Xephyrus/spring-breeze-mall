package cn.breeze.modules.promotion.entity.dto.search;

import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.Strings;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 砍价活动商品查询通用类
 *
 * @author qiuqiu
 * @date 2020/8/21
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class BargainActivityGoodsParams extends BasePromotionsSearchParams implements Serializable {

    private static final long serialVersionUID = 1344104067705714289L;

    @Schema(description = "活动商品")
    private String goodsName;

    @Schema(description = "skuId")
    private String skuId;

    @Override
    public <T> QueryWrapper<T> queryWrapper() {
        QueryWrapper<T> queryWrapper = super.queryWrapper();

        if (Strings.isNotEmpty(goodsName)) {
            queryWrapper.like("goods_name", goodsName);
        }
        if (UserContext.getCurrentUser() != null
                && UserContext.getCurrentUser().getRole().equals(UserEnums.MEMBER)) {
            queryWrapper.gt("stock", 0);
        }
        queryWrapper.eq("delete_flag", false);
        return queryWrapper;
    }
}
