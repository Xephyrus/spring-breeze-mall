package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.modules.goods.entity.dos.CategorySpecification;
import cn.breeze.modules.goods.service.CategorySpecificationService;
import org.springframework.stereotype.Service;

/**
 * 商品分类规格业务层实现
 *
 * @author pikachu
 * @since 2020-02-23 15:18:56
 */
@Service
@lombok.RequiredArgsConstructor
public class CategorySpecificationServiceImpl implements CategorySpecificationService {

    private final cn.breeze.modules.goods.repository.CategorySpecificationRepository categorySpecificationRepository;

    @Override
    public boolean saveBatch(java.util.List<CategorySpecification> list) {
        return categorySpecificationRepository.saveBatch(list);
    }

    @Override
    public void deleteByCategoryId(String categoryId) {
        categorySpecificationRepository.deleteByCategoryId(categoryId);
    }
}
