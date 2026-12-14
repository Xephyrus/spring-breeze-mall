package cn.breeze.modules.store.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.store.entity.dos.FreightTemplate;
import cn.breeze.modules.store.entity.dos.FreightTemplateChild;
import cn.breeze.modules.store.mapper.FreightTemplateChildMapper;
import cn.breeze.modules.store.mapper.FreightTemplateMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 运费模板与模板子项的条件断言。
 *
 * <p>重点是**越权保护**：模板属于店铺，删除必须同时匹配店铺与主键。
 * 只按主键删的话，店铺 A 可以删掉店铺 B 的模板——运费规则被清空，下单直接算错钱。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class FreightTemplateRepositoryTest {

    private final FreightTemplateMapper mapper = mock(FreightTemplateMapper.class);
    private final FreightTemplateChildMapper childMapper = mock(FreightTemplateChildMapper.class);
    private final FreightTemplateRepository repository = new FreightTemplateRepository(mapper);
    private final FreightTemplateChildRepository childRepository = new FreightTemplateChildRepository(childMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, FreightTemplate.class);
        TableInfoHelper.initTableInfo(assistant, FreightTemplateChild.class);
    }

    /** 列表查询必须限定店铺，否则店铺端会看到别家的模板。 */
    @Test
    void listByStoreIdFiltersByStore() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.listByStoreId("S1");

        AbstractWrapper<FreightTemplate, ?, ?> wrapper = capturedList();
        assertThat(wrapper.getSqlSegment()).contains("store_id");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1");
    }

    /**
     * 删除必须同时匹配店铺与主键。
     *
     * <p>少了店铺条件就是越权：任何店铺都能按 id 删掉别人的运费模板。
     */
    @Test
    void deleteRequiresBothStoreAndId() {
        when(mapper.delete(any())).thenReturn(1);

        repository.deleteByStoreIdAndId("S1", "T1");

        AbstractWrapper<FreightTemplate, ?, ?> wrapper = capturedDelete();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("store_id").contains("id");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1", "T1");
    }

    /** 分页查询同样限定店铺。 */
    @SuppressWarnings("unchecked")
    @Test
    void pageByStoreIdFiltersByStore() {
        when(mapper.selectPage(any(), any())).thenReturn(null);

        repository.pageByStoreId(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10), "S1");

        ArgumentCaptor<Wrapper<FreightTemplate>> captor =
                (ArgumentCaptor<Wrapper<FreightTemplate>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectPage(any(), captor.capture());
        AbstractWrapper<FreightTemplate, ?, ?> wrapper = (AbstractWrapper<FreightTemplate, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("store_id");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1");
    }

    /** 子项按模板主键查（模板删除时要能一起清掉，避免孤儿行）。 */
    @Test
    void childListFiltersByTemplateId() {
        when(childMapper.selectList(any())).thenReturn(List.of());

        childRepository.listByTemplateId("T1");

        AbstractWrapper<FreightTemplateChild, ?, ?> wrapper = capturedChildList();
        assertThat(wrapper.getSqlSegment()).contains("freight_template_id");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("T1");
    }

    /** 子项删除按模板主键整批删，不需要逐行传 id。 */
    @Test
    void childDeleteFiltersByTemplateId() {
        when(childMapper.delete(any())).thenReturn(3);

        assertThat(childRepository.deleteByTemplateId("T1")).isEqualTo(3);

        AbstractWrapper<FreightTemplateChild, ?, ?> wrapper = capturedChildDelete();
        assertThat(wrapper.getSqlSegment()).contains("freight_template_id");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("T1");
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<FreightTemplate, ?, ?> capturedList() {
        ArgumentCaptor<Wrapper<FreightTemplate>> captor =
                (ArgumentCaptor<Wrapper<FreightTemplate>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectList(captor.capture());
        return (AbstractWrapper<FreightTemplate, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<FreightTemplate, ?, ?> capturedDelete() {
        ArgumentCaptor<Wrapper<FreightTemplate>> captor =
                (ArgumentCaptor<Wrapper<FreightTemplate>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).delete(captor.capture());
        return (AbstractWrapper<FreightTemplate, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<FreightTemplateChild, ?, ?> capturedChildList() {
        ArgumentCaptor<Wrapper<FreightTemplateChild>> captor = (ArgumentCaptor<Wrapper<FreightTemplateChild>>)
                (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(childMapper).selectList(captor.capture());
        return (AbstractWrapper<FreightTemplateChild, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<FreightTemplateChild, ?, ?> capturedChildDelete() {
        ArgumentCaptor<Wrapper<FreightTemplateChild>> captor = (ArgumentCaptor<Wrapper<FreightTemplateChild>>)
                (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(childMapper).delete(captor.capture());
        return (AbstractWrapper<FreightTemplateChild, ?, ?>) captor.getValue();
    }
}
