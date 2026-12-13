package cn.lili.modules.goods.serviceimpl;

import cn.lili.modules.goods.entity.dos.CategorySpecification;
import cn.lili.modules.goods.service.CategorySpecificationService;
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

    private final cn.lili.modules.goods.repository.CategorySpecificationRepository categorySpecificationRepository;

    @Override
    public boolean saveBatch(java.util.List<CategorySpecification> list) {
        return categorySpecificationRepository.saveBatch(list);
    }

    @Override
    public void deleteByCategoryId(String categoryId) {
        categorySpecificationRepository.deleteByCategoryId(categoryId);
    }
}
