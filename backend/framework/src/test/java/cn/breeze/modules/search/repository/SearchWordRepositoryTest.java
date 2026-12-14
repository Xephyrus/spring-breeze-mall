package cn.breeze.modules.search.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.search.entity.dos.CustomWords;
import cn.breeze.modules.search.entity.dos.HotWordsHistory;
import cn.breeze.modules.search.mapper.CustomWordsMapper;
import cn.breeze.modules.search.mapper.HotWordsHistoryMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * {@link SearchWordRepository} 的分词词典条件断言。
 *
 * <p>这域有一个容易"修错"的地方：`custom_words.disabled` 的取值是反的——
 * **1 表示启用**。看着像 bug，但改成 0 会让线上已部署的分词词典立刻失效
 * （部署接口返回空词典 → 搜索分词退化成单字切分）。
 *
 * <p>所以这里断言的是「传给 SQL 的值就是 1」，把这个反直觉的约定钉住。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class SearchWordRepositoryTest {

    private final CustomWordsMapper customWordsMapper = mock(CustomWordsMapper.class);
    private final HotWordsHistoryMapper hotWordsHistoryMapper = mock(HotWordsHistoryMapper.class);
    private final SearchWordRepository repository = new SearchWordRepository(customWordsMapper, hotWordsHistoryMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, CustomWords.class);
        TableInfoHelper.initTableInfo(assistant, HotWordsHistory.class);
    }

    /**
     * 部署词典只取 `disabled = 1` 的词。
     *
     * <p>`disabled` 语义是反的（1 = 启用），改这个值等于让线上词典瞬间清空。
     */
    @Test
    void listEnabledUsesInvertedFlag() {
        when(customWordsMapper.selectList(any())).thenReturn(List.of());

        repository.listEnabled(1);

        AbstractWrapper<CustomWords, ?, ?> wrapper = capturedList(customWordsMapper);
        assertThat(wrapper.getSqlSegment()).contains("disabled");
        assertThat(wrapper.getParamNameValuePairs().values()).contains(1);
    }

    /** 分词重名判断用精确匹配（不是模糊），否则"苹果"会命中"苹果手机"。 */
    @SuppressWarnings("unchecked")
    @Test
    void findByNameMatchesExactly() {
        when(customWordsMapper.selectOne(any(), any(Boolean.class))).thenReturn(null);

        repository.findByName("苹果");

        ArgumentCaptor<Wrapper<CustomWords>> captor =
                (ArgumentCaptor<Wrapper<CustomWords>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(customWordsMapper).selectOne(captor.capture(), any(Boolean.class));
        AbstractWrapper<CustomWords, ?, ?> wrapper = (AbstractWrapper<CustomWords, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("name").doesNotContain("LIKE");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("苹果");
    }

    /** 批量删词用 IN，且空集合不生成 `IN ()`。 */
    @Test
    void deleteByNamesUsesInAndSkipsEmpty() {
        when(customWordsMapper.delete(any())).thenReturn(2);

        assertThat(repository.deleteByNames(List.of("苹果", "香蕉"))).isEqualTo(2);
        AbstractWrapper<CustomWords, ?, ?> wrapper = capturedDelete(customWordsMapper);
        assertThat(wrapper.getSqlSegment()).contains("name").contains("IN");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("苹果", "香蕉");

        assertThat(repository.deleteByNames(List.of())).isZero();
    }

    /** 分页按名称模糊，且模糊值带通配符。 */
    @SuppressWarnings("unchecked")
    @Test
    void pageByNameLikeUsesLike() {
        when(customWordsMapper.selectPage(any(), any())).thenReturn(null);

        repository.pageByNameLike(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10), "手机");

        ArgumentCaptor<Wrapper<CustomWords>> captor =
                (ArgumentCaptor<Wrapper<CustomWords>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(customWordsMapper).selectPage(any(), captor.capture());
        AbstractWrapper<CustomWords, ?, ?> wrapper = (AbstractWrapper<CustomWords, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("name").contains("LIKE");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("%手机%");
    }

    /** 热词历史按时间区间查（按天汇总）。 */
    @SuppressWarnings("unchecked")
    @Test
    void hotWordsHistoryFiltersByTimeRange() {
        when(hotWordsHistoryMapper.selectList(any())).thenReturn(List.of());
        Date start = new Date(1000L);
        Date end = new Date(2000L);

        repository.listByCreateTimeBetween(start, end);

        ArgumentCaptor<Wrapper<HotWordsHistory>> captor =
                (ArgumentCaptor<Wrapper<HotWordsHistory>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(hotWordsHistoryMapper).selectList(captor.capture());
        AbstractWrapper<HotWordsHistory, ?, ?> wrapper = (AbstractWrapper<HotWordsHistory, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("create_time").contains("BETWEEN");
        assertThat(wrapper.getParamNameValuePairs().values()).contains(start, end);
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> capturedList(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectList(captor.capture());
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> capturedDelete(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).delete(captor.capture());
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }
}
