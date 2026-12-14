package cn.breeze.modules.goods.service;

import cn.breeze.modules.goods.entity.dos.CategorySpecification;

/**
 * 商品分类规格业务层
 *
 * @author pikachu
 * @since 2020-02-26 16:18:56
 */
public interface CategorySpecificationService {

    /**
     * 批量保存分类-规格关联。
     *
     * @param list 关联列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<CategorySpecification> list);

    /**
     * 通过分类ID删除关联规格
     *
     * @param categoryId 分类ID
     */
    void deleteByCategoryId(String categoryId);
}
