package cn.breeze.modules.goods.service;

import cn.breeze.modules.goods.entity.dos.Brand;
import cn.breeze.modules.goods.entity.dto.BrandPageDTO;
import cn.breeze.modules.goods.entity.vos.BrandVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Map;

/**
 * 商品品牌业务层
 *
 * @author pikachu
 * @since 2020-02-18 16:18:56
 */
public interface BrandService {

    /**
     * 按主键查询品牌。
     *
     * @param id 主键
     * @return 品牌，不存在时返回 null
     */
    Brand getById(String id);

    /**
     * 按主键集合批量查询品牌。
     *
     * @param ids 主键集合
     * @return 品牌列表
     */
    java.util.List<Brand> listByIds(java.util.Collection<String> ids);

    /**
     * 按主键更新品牌。
     *
     * @param brand 品牌
     * @return 是否成功
     */
    boolean updateById(Brand brand);

    /**
     * 根据条件分页获取品牌列表
     *
     * @param page 条件参数
     * @return 品牌列表
     */
    IPage<Brand> getBrandsByPage(BrandPageDTO page);

    /**
     * 删除品牌
     *
     * @param ids 品牌id
     */
    void deleteBrands(List<String> ids);

    /**
     * 根据分类ID获取品牌列表
     *
     * @param categoryId 分类ID
     * @return 品牌列表
     */
    List<Brand> getBrandsByCategory(String categoryId);

    /**
     * 根据分类ID获取品牌列表
     *
     * @param categoryIds 分类ID
     * @return 品牌列表
     */
    List<Map<String, Object>> getBrandsMapsByCategory(List<String> categoryIds, String columns);

    /**
     * 添加品牌
     *
     * @param brandVO 品牌信息
     * @return 添加结果
     */
    boolean addBrand(BrandVO brandVO);

    /**
     * 更新品牌
     *
     * @param brandVO 品牌信息
     * @return 更新结果
     */
    boolean updateBrand(BrandVO brandVO);

    /**
     * 更新品牌是否可用
     *
     * @param brandId 品牌ID
     * @param disable 是否不可用
     * @return 更新结果
     */
    boolean brandDisable(String brandId, boolean disable);

    /**
     * 获取未删除的品牌列表
     *
     * @return 品牌列表
     */
    List<Brand> listNotDeleted();
}
