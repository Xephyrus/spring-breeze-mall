package cn.lili.modules.goods.serviceimpl;

import cn.lili.modules.goods.entity.dos.CategoryParameter;
import cn.lili.modules.goods.mapper.CategoryParameterMapper;
import cn.lili.modules.goods.repository.CategoryParameterRepository;
import cn.lili.modules.goods.service.CategoryParameterService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 分类参数业务层实现
 *
 * @author Bulbasaur
 * @since 2020/12/10 10:05 上午
 */
@Service
@RequiredArgsConstructor
public class CategoryParameterServiceImpl extends ServiceImpl<CategoryParameterMapper, CategoryParameter>
        implements CategoryParameterService {

    private final CategoryParameterRepository categoryParameterRepository;

    @Override
    public List<CategoryParameter> getCategoryParamList(String categoryId) {
        return categoryParameterRepository.listByCategoryId(categoryId);
    }

    @Override
    public List<CategoryParameter> getCategoryParamListByParameterId(String parameterId) {
        return categoryParameterRepository.listByParameterId(parameterId);
    }

    @Override
    public void deleteByCategoryId(String categoryId) {
        categoryParameterRepository.deleteByCategoryId(categoryId);
    }

    @Override
    public void deleteByParameterId(String parameterId) {
        categoryParameterRepository.deleteByParameterId(parameterId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCategoryParameterList(String parameterId, List<String> categoryIds) {
        this.deleteByParameterId(parameterId);
        if (categoryIds != null && !categoryIds.isEmpty()) {
            List<CategoryParameter> relations = new ArrayList<>();
            for (String categoryId : categoryIds) {
                relations.add(new CategoryParameter(categoryId, parameterId));
            }
            this.saveBatch(relations);
        }
    }
}
