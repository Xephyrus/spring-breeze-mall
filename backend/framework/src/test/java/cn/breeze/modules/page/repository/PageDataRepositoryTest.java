package cn.breeze.modules.page.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.modules.page.entity.dos.PageData;
import cn.breeze.modules.page.entity.enums.PageEnum;
import cn.breeze.modules.page.entity.vos.PageDataListVO;
import cn.breeze.modules.page.entity.vos.PageDataVO;
import cn.breeze.modules.page.mapper.PageDataMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 页面装修的条件边界测试。
 *
 * <p>平台页面 `num` 为空、店铺页面才有值：关闭/统计时「按归属过滤」与
 * 「不按归属过滤」是两种语义，混用会把别家店铺的页面一起关掉。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@SuppressWarnings("unchecked")
class PageDataRepositoryTest {

    private final PageDataMapper mapper = mock(PageDataMapper.class);
    private final PageDataRepository repository = new PageDataRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, PageData.class);
    }

    /** 平台页面（num 为空）关闭时只按类型+端过滤。 */
    @Test
    void closePublishedPagesWithoutNumLeavesOwnershipUnfiltered() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.closePublishedPages(PageEnum.INDEX.name(), "PC", null);

        AbstractWrapper<PageData, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment())
                .contains("page_type")
                .contains("page_client_type")
                .doesNotContain("num");
        assertThat(wrapper.getSqlSet()).contains("page_show");
        assertThat(wrapper.getParamNameValuePairs().values())
                .contains(PageEnum.INDEX.name(), "PC", SwitchEnum.CLOSE.name());
    }

    /** 店铺页面关闭时必须同时限定归属，否则别的店铺同类型页面会被关掉。 */
    @Test
    void closePublishedPagesWithNumScopesToStore() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.closePublishedPages(PageEnum.STORE.name(), "H5", "S1");

        AbstractWrapper<PageData, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).contains("page_type").contains("num");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1");
    }

    /** 平台发布时关闭同类型平台页（num IS NULL），不能按店铺归属去匹配。 */
    @Test
    void closePublishedPagesForOwnerMatchesPlatformNullNum() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.closePublishedPagesForOwner(PageEnum.INDEX.name(), "H5", null, true);

        AbstractWrapper<PageData, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).contains("num").containsIgnoringCase("is null");
    }

    /** 店铺发布时关闭同类型本店页，按 num = 店铺 ID 匹配。 */
    @Test
    void closePublishedPagesForOwnerMatchesStoreNum() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.closePublishedPagesForOwner(PageEnum.STORE.name(), "PC", "S1", false);

        AbstractWrapper<PageData, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).contains("num");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1");
    }

    /** 类型为空时不加该条件（更新时的入参允许缺字段）。 */
    @Test
    void closePublishedPagesForOwnerSkipsBlankTypeAndClient() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.closePublishedPagesForOwner(null, "", "S1", false);

        AbstractWrapper<PageData, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).doesNotContain("page_type").doesNotContain("page_client_type");
    }

    /** 发布要求只开当前页。 */
    @Test
    void openByIdTurnsPageShowOpen() {
        when(mapper.update(any(), any())).thenReturn(1);

        repository.openById("P1");

        AbstractWrapper<PageData, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).contains("id");
        assertThat(wrapper.getSqlSet()).contains("page_show");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("P1", SwitchEnum.OPEN.name());
    }

    /** 统计同类型同端页面数：为空的条件不参与。 */
    @Test
    void countByTypeAndClientSkipsNullFilters() {
        when(mapper.selectCount(any())).thenReturn(2L);

        long count = repository.countByTypeAndClient(PageEnum.INDEX.name(), null, null);

        assertThat(count).isEqualTo(2L);
        ArgumentCaptor<Wrapper<PageData>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectCount(captor.capture());
        AbstractWrapper<PageData, ?, ?> wrapper = (AbstractWrapper<PageData, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("page_type").doesNotContain("num");
    }

    /** 统计同类型同端页面数：限定归属时带上 num。 */
    @Test
    void countByTypeAndClientIncludesNumWhenPresent() {
        when(mapper.selectCount(any())).thenReturn(1L);

        repository.countByTypeAndClient(PageEnum.STORE.name(), "PC", "S1");

        ArgumentCaptor<Wrapper<PageData>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectCount(captor.capture());
        AbstractWrapper<PageData, ?, ?> wrapper = (AbstractWrapper<PageData, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("num");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1");
    }

    /** 买家端只取已发布页面。 */
    @Test
    void findPublishedFiltersPageShowOpen() {
        PageDataVO vo = new PageDataVO();
        when(mapper.getPageData(any())).thenReturn(vo);

        PageDataVO result = repository.findPublished(PageEnum.INDEX.name(), null, "H5");

        assertThat(result).isSameAs(vo);
        ArgumentCaptor<Wrapper<PageDataVO>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).getPageData(captor.capture());
        AbstractWrapper<PageDataVO, ?, ?> wrapper = (AbstractWrapper<PageDataVO, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment())
                .contains("page_type")
                .contains("page_show")
                .contains("page_client_type")
                .doesNotContain("num");
        assertThat(wrapper.getParamNameValuePairs().values())
                .contains(PageEnum.INDEX.name(), SwitchEnum.OPEN.name(), "H5");
    }

    /** 管理端分页：三个筛选都可空。 */
    @Test
    void pageListSkipsNullFilters() {
        Page<PageDataListVO> page = new Page<>(1, 10);
        when(mapper.getPageDataList(any(), any())).thenReturn(page);

        repository.pageList(page, null, null, null);

        ArgumentCaptor<Wrapper<PageDataListVO>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).getPageDataList(eq(page), captor.capture());
        AbstractWrapper<PageDataListVO, ?, ?> wrapper = (AbstractWrapper<PageDataListVO, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).doesNotContain("page_type").doesNotContain("num");
    }

    /** 店铺越权校验：必须同时带店铺与主键、页面类型为 STORE。 */
    @Test
    void findStorePageScopesToStore() {
        PageData data = new PageData();
        when(mapper.selectOne(any())).thenReturn(data);

        assertThat(repository.findStorePage("S1", "P1")).contains(data);

        ArgumentCaptor<Wrapper<PageData>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture());
        AbstractWrapper<PageData, ?, ?> wrapper = (AbstractWrapper<PageData, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment())
                .contains("page_type")
                .contains("num")
                .contains("id");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1", "P1", PageEnum.STORE.name());
    }

    /** 平台角色不按归属过滤，且多行不抛异常。 */
    @Test
    void findOwnedPageForPlatformSkipsOwnership() {
        when(mapper.selectOne(any(), eq(false))).thenReturn(new PageData());

        repository.findOwnedPage("P1", false, null);

        ArgumentCaptor<Wrapper<PageData>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture(), eq(false));
        AbstractWrapper<PageData, ?, ?> wrapper = (AbstractWrapper<PageData, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("id").doesNotContain("page_type");
    }

    /** 店铺角色只能看到本店页面。 */
    @Test
    void findOwnedPageForStoreScopesToStore() {
        when(mapper.selectOne(any(), eq(false))).thenReturn(new PageData());

        repository.findOwnedPage("P1", true, "S1");

        ArgumentCaptor<Wrapper<PageData>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture(), eq(false));
        AbstractWrapper<PageData, ?, ?> wrapper = (AbstractWrapper<PageData, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("page_type").contains("num");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("S1");
    }

    /** 基础 CRUD 委托。 */
    @Test
    void crudDelegatesToMapper() {
        PageData data = new PageData();
        when(mapper.insert(any(PageData.class))).thenReturn(1);
        when(mapper.updateById(any(PageData.class))).thenReturn(1);
        when(mapper.deleteById("P1")).thenReturn(1);
        when(mapper.selectById("P1")).thenReturn(data);

        assertThat(repository.insert(data)).isTrue();
        assertThat(repository.updateById(data)).isTrue();
        assertThat(repository.deleteById("P1")).isTrue();
        assertThat(repository.findById("P1")).contains(data);
        assertThat(repository.findById("missing")).isEmpty();
    }

    /** 按名称查专题页必须限制类型为 SPECIAL。 */
    @Test
    void findSpecialByNameScopesToSpecialType() {
        when(mapper.selectOne(any())).thenReturn(new PageData());

        assertThat(repository.findSpecialByName("双十一")).isPresent();

        ArgumentCaptor<Wrapper<PageData>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture());
        AbstractWrapper<PageData, ?, ?> wrapper = (AbstractWrapper<PageData, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("page_type").contains("name");
        assertThat(wrapper.getParamNameValuePairs().values()).contains(PageEnum.SPECIAL.name(), "双十一");
    }

    /** 上层传入 QueryWrapper 时原样转发。 */
    @Test
    void pageListForwardsCallerWrapper() {
        Page<PageDataListVO> page = new Page<>(1, 10);
        when(mapper.getPageDataList(any(), any())).thenReturn(page);

        assertThat(repository.pageList(page, "INDEX", null, "PC")).isSameAs(page);
    }

    private AbstractWrapper<PageData, ?, ?> capturedUpdate() {
        ArgumentCaptor<Wrapper<PageData>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(any(), captor.capture());
        return (AbstractWrapper<PageData, ?, ?>) captor.getValue();
    }
}
