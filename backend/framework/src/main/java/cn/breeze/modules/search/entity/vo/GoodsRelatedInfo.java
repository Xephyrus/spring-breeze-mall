package cn.breeze.modules.search.entity.vo;

import cn.breeze.modules.search.entity.dto.ParamOptions;
import cn.breeze.modules.search.entity.dto.SelectorOptions;
import java.util.List;
import lombok.Data;

/**
 * 搜索相关商品品牌名称，分类名称及属性
 *
 * @author paulG
 * @since 2020/10/20
 **/
@Data
public class GoodsRelatedInfo {

    /**
     * 分类集合
     */
    List<SelectorOptions> categories;

    /**
     * 品牌集合
     */
    List<SelectorOptions> brands;

    /**
     * 参数集合
     */
    List<ParamOptions> paramOptions;
}
