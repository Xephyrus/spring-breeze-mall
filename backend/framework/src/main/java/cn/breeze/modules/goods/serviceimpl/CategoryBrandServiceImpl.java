package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.goods.entity.dos.CategoryBrand;
import cn.breeze.modules.goods.entity.vos.CategoryBrandVO;
import cn.breeze.modules.goods.service.CategoryBrandService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 规格项业务层实现
 *
 * @author pikachu
 * @since 2020-02-18 16:18:56
 */
@Service
@lombok.RequiredArgsConstructor
public class CategoryBrandServiceImpl implements CategoryBrandService {

    private final cn.breeze.modules.goods.repository.CategoryBrandRepository categoryBrandRepository;

    @Override
    public List<CategoryBrandVO> getCategoryBrandList(String categoryId) {
        return categoryBrandRepository.listCategoryBrandVO(categoryId);
    }

    @Override
    public void deleteByCategoryId(String categoryId) {
        categoryBrandRepository.deleteByCategoryId(categoryId);
    }

    @Override
    public List<Category> getBrandCategoryList(String brandId) {
        return categoryBrandRepository.listBrandCategories(brandId);
    }

    @Override
    public void deleteByBrandId(String brandId) {
        categoryBrandRepository.deleteByBrandId(brandId);
    }

    @Override
    public List<CategoryBrand> getCategoryBrandListByBrandId(List<String> brandId) {
        return categoryBrandRepository.listByBrandIds(brandId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCategoryBrandList(String categoryId, List<String> brandIds) {
        // 删除分类品牌绑定信息
        this.deleteByCategoryId(categoryId);
        // 绑定品牌信息
        if (!brandIds.isEmpty()) {
            List<CategoryBrand> categoryBrands = new ArrayList<>();
            for (String brandId : brandIds) {
                categoryBrands.add(new CategoryBrand(categoryId, brandId));
            }
            categoryBrandRepository.saveBatch(categoryBrands);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBrandCategoryList(String brandId, List<String> categoryIds) {
        this.deleteByBrandId(brandId);
        if (!categoryIds.isEmpty()) {
            List<CategoryBrand> categoryBrands = new ArrayList<>();
            for (String categoryId : categoryIds) {
                categoryBrands.add(new CategoryBrand(categoryId, brandId));
            }
            categoryBrandRepository.saveBatch(categoryBrands);
        }
    }
}
