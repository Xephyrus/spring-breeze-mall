package cn.lili.modules.goods.serviceimpl;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.utils.Strings;
import cn.lili.modules.goods.entity.dos.CategorySpecification;
import cn.lili.modules.goods.entity.dos.Specification;
import cn.lili.modules.goods.entity.dos.SpecificationValue;
import cn.lili.modules.goods.entity.dto.SpecificationDTO;
import cn.lili.modules.goods.entity.dto.SpecificationSearchDTO;
import cn.lili.modules.goods.entity.vo.SpecificationVO;
import cn.lili.modules.goods.mapper.SpecificationMapper;
import cn.lili.modules.goods.mapper.SpecificationValueMapper;
import cn.lili.modules.goods.service.CategorySpecificationService;
import cn.lili.modules.goods.service.SpecificationService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品规格业务层实现
 *
 * @author Bulbasaur
 * @since 2020-02-23 9:14:33
 */
@Service
@RequiredArgsConstructor
public class SpecificationServiceImpl extends ServiceImpl<SpecificationMapper, Specification>
        implements SpecificationService {

    private final SpecificationValueMapper specificationValueMapper;

    private final CategorySpecificationService categorySpecificationService;

    @Override
    public IPage<SpecificationVO> page(SpecificationSearchDTO specificationSearchDTO) {
        LambdaQueryWrapper<Specification> queryWrapper = new LambdaQueryWrapper<>();
        if (Strings.isNotBlank(specificationSearchDTO.getSpecName())) {
            queryWrapper.like(Specification::getSpecName, specificationSearchDTO.getSpecName());
        }
        queryWrapper.orderByDesc(Specification::getCreateTime);

        IPage<Specification> specificationPage = this.page(PageUtil.initPage(specificationSearchDTO), queryWrapper);

        // 规格值与类目关联按当前页规格 id 批量取，避免每行再查两次库
        List<String> specificationIds = specificationPage.getRecords().stream()
                .map(Specification::getId)
                .filter(Objects::nonNull)
                .toList();
        Map<String, List<String>> valueMap = this.loadValueMap(specificationIds);
        Map<String, List<String>> categoryMap = this.loadCategoryMap(specificationIds);

        List<SpecificationVO> records = new ArrayList<>();
        for (Specification specification : specificationPage.getRecords()) {
            SpecificationVO specificationVO = new SpecificationVO();
            specificationVO.setId(specification.getId());
            specificationVO.setSpecName(specification.getSpecName());
            specificationVO.setValues(valueMap.getOrDefault(specification.getId(), Collections.emptyList()));
            specificationVO.setCategoryIds(categoryMap.getOrDefault(specification.getId(), Collections.emptyList()));
            records.add(specificationVO);
        }
        return PageUtil.convertPage(specificationPage, records);
    }

    @Override
    public SpecificationVO detail(String id) {
        Specification specification = this.getById(id);
        if (specification == null) {
            return null;
        }
        List<String> specificationIds = Collections.singletonList(id);
        SpecificationVO specificationVO = new SpecificationVO();
        specificationVO.setId(specification.getId());
        specificationVO.setSpecName(specification.getSpecName());
        specificationVO.setValues(this.loadValueMap(specificationIds).getOrDefault(id, Collections.emptyList()));
        specificationVO.setCategoryIds(
                this.loadCategoryMap(specificationIds).getOrDefault(id, Collections.emptyList()));
        return specificationVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(SpecificationDTO specificationDTO) {
        Specification specification = new Specification();
        specification.setSpecName(specificationDTO.getSpecName());
        if (!this.save(specification)) {
            return false;
        }

        this.saveSpecificationValues(specification.getId(), specificationDTO.getValues());
        // 新建时允许多次绑定前先有规格，再回到分类里关联；只有显式传了分类才写关联
        if (specificationDTO.getCategoryIds() != null
                && !specificationDTO.getCategoryIds().isEmpty()) {
            this.saveCategorySpecification(specification.getId(), specificationDTO.getCategoryIds());
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(SpecificationDTO specificationDTO) {
        if (Strings.isBlank(specificationDTO.getId()) || this.getById(specificationDTO.getId()) == null) {
            throw new ServiceException(ResultCode.SPEC_UPDATE_ERROR);
        }

        Specification specification = new Specification();
        specification.setId(specificationDTO.getId());
        specification.setSpecName(specificationDTO.getSpecName());
        if (!this.updateById(specification)) {
            throw new ServiceException(ResultCode.SPEC_UPDATE_ERROR);
        }

        // 规格值没有稳定的业务主键，编辑时整体重建最省心
        specificationValueMapper.delete(new LambdaQueryWrapper<SpecificationValue>()
                .eq(SpecificationValue::getSpecificationId, specificationDTO.getId()));
        this.saveSpecificationValues(specificationDTO.getId(), specificationDTO.getValues());

        // 未传 categoryIds 表示本次不调整类目关联，避免编辑名称时误清空已有绑定
        if (specificationDTO.getCategoryIds() != null
                && !specificationDTO.getCategoryIds().isEmpty()) {
            categorySpecificationService.remove(new LambdaQueryWrapper<CategorySpecification>()
                    .eq(CategorySpecification::getSpecificationId, specificationDTO.getId()));
            this.saveCategorySpecification(specificationDTO.getId(), specificationDTO.getCategoryIds());
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean remove(String id) {
        if (Strings.isBlank(id)) {
            return false;
        }
        // 先清关联再删主表，避免留下指向不存在规格的孤儿数据
        specificationValueMapper.delete(
                new LambdaQueryWrapper<SpecificationValue>().eq(SpecificationValue::getSpecificationId, id));
        categorySpecificationService.remove(
                new LambdaQueryWrapper<CategorySpecification>().eq(CategorySpecification::getSpecificationId, id));
        return this.removeById(id);
    }

    /**
     * 写入规格值，空白值不落库，sortOrder 按提交顺序递增
     *
     * @param specificationId 规格ID
     * @param values          规格值列表
     */
    private void saveSpecificationValues(String specificationId, List<String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        int sortOrder = 0;
        for (String value : values) {
            if (Strings.isBlank(value)) {
                continue;
            }
            SpecificationValue specificationValue = new SpecificationValue();
            specificationValue.setSpecificationId(specificationId);
            specificationValue.setSpecValue(value.trim());
            specificationValue.setSortOrder(sortOrder++);
            specificationValueMapper.insert(specificationValue);
        }
    }

    /**
     * 批量写入分类与规格的关联
     *
     * @param specificationId 规格ID
     * @param categoryIds     分类ID列表
     */
    private void saveCategorySpecification(String specificationId, List<String> categoryIds) {
        List<CategorySpecification> relations = new ArrayList<>();
        for (String categoryId : categoryIds) {
            if (Strings.isBlank(categoryId)) {
                continue;
            }
            relations.add(new CategorySpecification(categoryId, specificationId));
        }
        if (!relations.isEmpty()) {
            categorySpecificationService.saveBatch(relations);
        }
    }

    /**
     * 按规格 id 批量装载规格值，保持 sortOrder 顺序
     *
     * @param specificationIds 规格ID列表
     * @return 规格ID -> 规格值列表
     */
    private Map<String, List<String>> loadValueMap(List<String> specificationIds) {
        Map<String, List<String>> valueMap = new HashMap<>();
        if (specificationIds == null || specificationIds.isEmpty()) {
            return valueMap;
        }
        List<SpecificationValue> values =
                specificationValueMapper.selectList(new LambdaQueryWrapper<SpecificationValue>()
                        .in(SpecificationValue::getSpecificationId, specificationIds)
                        .orderByAsc(SpecificationValue::getSortOrder));
        for (SpecificationValue value : values) {
            valueMap.computeIfAbsent(value.getSpecificationId(), key -> new ArrayList<>())
                    .add(value.getSpecValue());
        }
        return valueMap;
    }

    /**
     * 按规格 id 批量装载类目关联
     *
     * @param specificationIds 规格ID列表
     * @return 规格ID -> 分类ID列表
     */
    private Map<String, List<String>> loadCategoryMap(List<String> specificationIds) {
        Map<String, List<String>> categoryMap = new HashMap<>();
        if (specificationIds == null || specificationIds.isEmpty()) {
            return categoryMap;
        }
        List<CategorySpecification> relations =
                categorySpecificationService.list(new LambdaQueryWrapper<CategorySpecification>()
                        .in(CategorySpecification::getSpecificationId, specificationIds));
        for (CategorySpecification relation : relations) {
            categoryMap
                    .computeIfAbsent(relation.getSpecificationId(), key -> new ArrayList<>())
                    .add(relation.getCategoryId());
        }
        return categoryMap;
    }
}
