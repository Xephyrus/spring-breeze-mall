package cn.lili.modules.goods.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.lili.common.exception.ServiceException;
import cn.lili.modules.goods.entity.dos.CategorySpecification;
import cn.lili.modules.goods.entity.dos.Specification;
import cn.lili.modules.goods.entity.dos.SpecificationValue;
import cn.lili.modules.goods.entity.dto.SpecificationDTO;
import cn.lili.modules.goods.entity.vo.SpecificationVO;
import cn.lili.modules.goods.mapper.SpecificationMapper;
import cn.lili.modules.goods.mapper.SpecificationValueMapper;
import cn.lili.modules.goods.service.CategorySpecificationService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 商品规格服务单元测试
 *
 * <p>覆盖的是「保存/编辑/删除」这类会连带写规格值与类目关联的逻辑：
 * 它们出错的后果是脏数据（孤儿规格值、误清空类目绑定），而编译期发现不了。
 *
 * @author Bulbasaur
 * @since 2026-12-03
 */
// MyBatis-Plus 的泛型在运行时擦除，mock BaseMapper 无法避免 unchecked。
@SuppressWarnings("unchecked")
public class SpecificationServiceImplTest {

    private SpecificationServiceImpl specificationService;

    private SpecificationMapper specificationMapper;

    private SpecificationValueMapper specificationValueMapper;

    private CategorySpecificationService categorySpecificationService;

    private cn.lili.modules.goods.mapper.CategorySpecificationMapper categorySpecificationMapper;

    @BeforeEach
    void setUp() {
        specificationMapper = mock(SpecificationMapper.class);
        specificationValueMapper = mock(SpecificationValueMapper.class);
        categorySpecificationService = mock(CategorySpecificationService.class);
        categorySpecificationMapper = mock(cn.lili.modules.goods.mapper.CategorySpecificationMapper.class);

        specificationService = new SpecificationServiceImpl(
                null,
                categorySpecificationService,
                new cn.lili.modules.goods.repository.SpecificationRepository(specificationMapper),
                new cn.lili.modules.goods.repository.SpecificationValueRepository(specificationValueMapper),
                new cn.lili.modules.goods.repository.CategorySpecificationRepository(categorySpecificationMapper));
        ReflectionTestUtils.setField(specificationService, "baseMapper", specificationMapper);
        ReflectionTestUtils.setField(specificationService, "specificationValueMapper", specificationValueMapper);
        ReflectionTestUtils.setField(
                specificationService, "categorySpecificationService", categorySpecificationService);

        // 模拟 MyBatis-Plus 插入后回填主键（真实环境由 IdWorker 完成）
        when(specificationMapper.insert(any(Specification.class))).thenAnswer(invocation -> {
            Specification entity = invocation.getArgument(0);
            entity.setId("spec-1");
            return 1;
        });
    }

    private SpecificationDTO dto(String id, String specName, List<String> values, List<String> categoryIds) {
        SpecificationDTO dto = new SpecificationDTO();
        dto.setId(id);
        dto.setSpecName(specName);
        dto.setValues(values);
        dto.setCategoryIds(categoryIds);
        return dto;
    }

    private List<SpecificationValue> capturedValues(int expectedCount) {
        ArgumentCaptor<SpecificationValue> captor = ArgumentCaptor.forClass(SpecificationValue.class);
        verify(specificationValueMapper, times(expectedCount)).insert(captor.capture());
        return new ArrayList<>(captor.getAllValues());
    }

    @Test
    @DisplayName("新增：规格值去除首尾空格、跳过空白项，sortOrder 按提交顺序递增")
    void saveTrimsValuesAndSkipsBlanks() {
        specificationService.save(dto(null, "颜色", Arrays.asList("红色", "  ", " 蓝色 "), null));

        List<SpecificationValue> values = capturedValues(2);
        assertEquals("红色", values.get(0).getSpecValue());
        assertEquals(0, values.get(0).getSortOrder());
        assertEquals("蓝色", values.get(1).getSpecValue());
        assertEquals(1, values.get(1).getSortOrder());
        // 规格值必须挂在刚插入的主表 id 上，否则会变成孤儿数据
        assertEquals("spec-1", values.get(0).getSpecificationId());
    }

    @Test
    @DisplayName("新增：不传 categoryIds 时不写类目关联")
    void saveWithoutCategoriesDoesNotBind() {
        specificationService.save(dto(null, "颜色", Collections.singletonList("红色"), null));

        verifyNoInteractions(categorySpecificationService);
    }

    @Test
    @DisplayName("新增：传了 categoryIds 时按 (分类, 规格) 写入关联")
    void saveWithCategoriesBindsRelations() {
        specificationService.save(dto(null, "颜色", Collections.singletonList("红色"), Arrays.asList("c1", "c2")));

        ArgumentCaptor<List<CategorySpecification>> captor = ArgumentCaptor.forClass(List.class);
        verify(categorySpecificationService).saveBatch(captor.capture());
        List<CategorySpecification> relations = captor.getValue();
        assertEquals(2, relations.size());
        assertEquals("c1", relations.get(0).getCategoryId());
        assertEquals("spec-1", relations.get(0).getSpecificationId());
    }

    @Test
    @DisplayName("新增：主表插入失败时返回 false，且不再写规格值")
    void saveReturnsFalseWhenMainInsertFails() {
        when(specificationMapper.insert(any(Specification.class))).thenReturn(0);

        boolean saved = specificationService.save(dto(null, "颜色", Collections.singletonList("红色"), null));

        assertFalse(saved);
        verifyNoInteractions(specificationValueMapper);
    }

    @Test
    @DisplayName("编辑：规格不存在时抛业务异常，而不是静默更新到空行")
    void updateRejectsUnknownId() {
        when(specificationMapper.selectById("missing")).thenReturn(null);

        assertThrows(
                ServiceException.class,
                () -> specificationService.update(dto("missing", "颜色", Collections.singletonList("红色"), null)));
    }

    @Test
    @DisplayName("编辑：id 为空时抛业务异常")
    void updateRejectsBlankId() {
        assertThrows(
                ServiceException.class,
                () -> specificationService.update(dto("", "颜色", Collections.singletonList("红色"), null)));
    }

    @Test
    @DisplayName("编辑：先删旧规格值再整体重建（规格值没有稳定业务主键）")
    void updateRebuildsValues() {
        when(specificationMapper.selectById("spec-1")).thenReturn(new Specification());
        when(specificationMapper.updateById(any(Specification.class))).thenReturn(1);

        specificationService.update(dto("spec-1", "颜色", Arrays.asList("红色", "蓝色"), null));

        verify(specificationValueMapper).delete(any());
        List<SpecificationValue> values = capturedValues(2);
        assertEquals("红色", values.get(0).getSpecValue());
        assertEquals("蓝色", values.get(1).getSpecValue());
    }

    @Test
    @DisplayName("编辑：不传 categoryIds 时保留原类目关联（只改名称不该清空绑定）")
    void updateKeepsCategoriesWhenNotProvided() {
        when(specificationMapper.selectById("spec-1")).thenReturn(new Specification());
        when(specificationMapper.updateById(any(Specification.class))).thenReturn(1);

        specificationService.update(dto("spec-1", "颜色", Collections.singletonList("红色"), null));

        verify(categorySpecificationMapper, never()).delete(any());
        verify(categorySpecificationService, never()).saveBatch(any());
    }

    @Test
    @DisplayName("编辑：传了 categoryIds 时先删旧关联再重建")
    void updateRebuildsCategoriesWhenProvided() {
        when(specificationMapper.selectById("spec-1")).thenReturn(new Specification());
        when(specificationMapper.updateById(any(Specification.class))).thenReturn(1);

        specificationService.update(
                dto("spec-1", "颜色", Collections.singletonList("红色"), Collections.singletonList("c9")));

        verify(categorySpecificationMapper).delete(any());
        ArgumentCaptor<List<CategorySpecification>> captor = ArgumentCaptor.forClass(List.class);
        verify(categorySpecificationService).saveBatch(captor.capture());
        assertEquals("c9", captor.getValue().get(0).getCategoryId());
    }

    @Test
    @DisplayName("编辑：主表更新失败时抛业务异常，不留下半套规格值")
    void updateThrowsWhenMainUpdateFails() {
        when(specificationMapper.selectById("spec-1")).thenReturn(new Specification());
        when(specificationMapper.updateById(any(Specification.class))).thenReturn(0);

        assertThrows(
                ServiceException.class,
                () -> specificationService.update(dto("spec-1", "颜色", Collections.singletonList("红色"), null)));
        verifyNoInteractions(specificationValueMapper);
    }

    @Test
    @DisplayName("删除：先清规格值与类目关联，再删主表，避免留下孤儿数据")
    void removeCleansRelationsFirst() {
        when(specificationMapper.deleteById("spec-1")).thenReturn(1);

        boolean removed = specificationService.remove("spec-1");

        assertTrue(removed);
        verify(specificationValueMapper).delete(any());
        verify(categorySpecificationMapper).delete(any());
        verify(specificationMapper).deleteById("spec-1");
    }

    @Test
    @DisplayName("删除：id 为空直接返回 false，不做任何删除")
    void removeWithBlankIdDoesNothing() {
        assertFalse(specificationService.remove(" "));
        verifyNoInteractions(specificationValueMapper, categorySpecificationService);
    }

    @Test
    @DisplayName("详情：规格不存在时返回 null")
    void detailReturnsNullWhenMissing() {
        when(specificationMapper.selectById("missing")).thenReturn(null);

        assertNull(specificationService.detail("missing"));
    }

    @Test
    @DisplayName("详情：组装规格名、规格值与类目 id")
    void detailAssemblesValuesAndCategories() {
        Specification specification = new Specification();
        specification.setId("spec-1");
        specification.setSpecName("颜色");
        when(specificationMapper.selectById("spec-1")).thenReturn(specification);

        SpecificationValue value = new SpecificationValue();
        value.setSpecificationId("spec-1");
        value.setSpecValue("红色");
        when(specificationValueMapper.selectList(any())).thenReturn(Collections.singletonList(value));

        CategorySpecification relation = new CategorySpecification("c1", "spec-1");
        when(categorySpecificationMapper.selectList(any())).thenReturn(Collections.singletonList(relation));

        SpecificationVO vo = specificationService.detail("spec-1");

        assertNotNull(vo);
        assertEquals("颜色", vo.getSpecName());
        assertEquals(Collections.singletonList("红色"), vo.getValues());
        assertEquals(Collections.singletonList("c1"), vo.getCategoryIds());
    }

    @Test
    @DisplayName("详情：没有规格值/关联时给空列表而不是 null，前端不必判空")
    void detailFallsBackToEmptyLists() {
        Specification specification = new Specification();
        specification.setId("spec-2");
        when(specificationMapper.selectById("spec-2")).thenReturn(specification);
        when(specificationValueMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(categorySpecificationMapper.selectList(any())).thenReturn(Collections.emptyList());

        SpecificationVO vo = specificationService.detail("spec-2");

        assertNotNull(vo);
        assertTrue(vo.getValues().isEmpty());
        assertTrue(vo.getCategoryIds().isEmpty());
    }

    @Test
    @DisplayName("新增：规格名会被带上主表（不依赖前端回填）")
    void saveKeepsSpecName() {
        specificationService.save(dto(null, "尺寸", Collections.singletonList("L"), null));

        ArgumentCaptor<Specification> captor = ArgumentCaptor.forClass(Specification.class);
        verify(specificationMapper).insert(captor.capture());
        assertEquals("尺寸", captor.getValue().getSpecName());
        assertNotNull(captor.getValue().getId());
    }

    @Test
    @DisplayName("新增：values 为 null 时不写规格值，但主表仍然保存成功")
    void saveWithoutValuesStillSavesMainRecord() {
        boolean saved = specificationService.save(dto(null, "空规格", null, null));

        assertTrue(saved);
        verify(specificationValueMapper, never()).insert(any(SpecificationValue.class));
        verify(specificationValueMapper, never()).delete(any());
    }

    @Test
    @DisplayName("新增：categoryIds 里有空白项时跳过，不产生无效关联")
    void saveSkipsBlankCategoryIds() {
        specificationService.save(dto(null, "颜色", Collections.singletonList("红色"), Arrays.asList("c1", " ")));

        ArgumentCaptor<List<CategorySpecification>> captor = ArgumentCaptor.forClass(List.class);
        verify(categorySpecificationService).saveBatch(captor.capture());
        assertEquals(1, captor.getValue().size());
        assertEquals("c1", captor.getValue().get(0).getCategoryId());
    }

    @Test
    @DisplayName("新增：规格名为空串时直接拼 SQL 也不该被静默放过（由 @Valid 拦截，服务层保持现状）")
    void saveWithBlankNameIsStoredAsIs() {
        // 说明：必填校验在 Controller 的 @Valid 上，服务层不做二次校验，这里锁定现状避免悄悄改动契约
        specificationService.save(dto(null, "", Collections.singletonList("红色"), null));

        ArgumentCaptor<Specification> captor = ArgumentCaptor.forClass(Specification.class);
        verify(specificationMapper).insert(captor.capture());
        assertEquals("", captor.getValue().getSpecName());
        verify(specificationValueMapper, never()).delete(any());
    }
}
