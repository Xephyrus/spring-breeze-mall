package cn.breeze.modules.statistics.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.statistics.entity.dos.PlatformViewData;
import cn.breeze.modules.statistics.mapper.PlatformViewMapper;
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
 * 平台流量 Repository：时间区间与店铺归属条件、批量落库。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@SuppressWarnings({"unchecked", "rawtypes"})
class PlatformViewRepositoryTest {

    private final PlatformViewMapper mapper = mock(PlatformViewMapper.class);
    private final PlatformViewRepository repository = new PlatformViewRepository(mapper);

    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, PlatformViewData.class);
    }

    @Test
    void listByDateRangeScopesToStoreOrPlatform() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.listByDateRange(new Date(1), new Date(2), null);
        ArgumentCaptor<Wrapper> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectList(captor.capture());
        AbstractWrapper wrapper = (AbstractWrapper) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("date").contains("store_id");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("-1");

        repository.listByDateRange(new Date(1), new Date(2), "store-1");
        verify(mapper, org.mockito.Mockito.times(2)).selectList(captor.capture());
        AbstractWrapper wrapper2 = (AbstractWrapper) captor.getValue();
        assertThat(wrapper2.getSqlSegment()).contains("store_id");
        assertThat(wrapper2.getParamNameValuePairs().values()).contains("store-1");
    }

    @Test
    void countUvUsesStoreOrPlatformMinusOne() {
        when(mapper.count(any())).thenReturn(7);
        assertThat(repository.countUv(new Date(1), new Date(2), "")).isEqualTo(7);
        ArgumentCaptor<com.baomidou.mybatisplus.core.conditions.query.QueryWrapper> captor =
                ArgumentCaptor.forClass(com.baomidou.mybatisplus.core.conditions.query.QueryWrapper.class);
        verify(mapper).count(captor.capture());
        assertThat(captor.getValue().getSqlSegment()).contains("store_id");
        assertThat(captor.getValue().getParamNameValuePairs().values()).contains(-1);

        assertThat(repository.countUv(new Date(1), new Date(2), "store-1")).isEqualTo(7);
        verify(mapper, org.mockito.Mockito.times(2)).count(captor.capture());
        assertThat(captor.getValue().getSqlSegment()).contains("store_id");
        assertThat(captor.getValue().getParamNameValuePairs().values()).contains("store-1");
    }

    @Test
    void saveBatchHandlesEmptyAndInsertsRows() {
        assertThat(repository.saveBatch(null)).isTrue();
        assertThat(repository.saveBatch(List.of())).isTrue();

        PlatformViewData d1 = new PlatformViewData();
        PlatformViewData d2 = new PlatformViewData();
        when(mapper.insert(d1)).thenReturn(1);
        when(mapper.insert(d2)).thenReturn(1);
        assertThat(repository.saveBatch(List.of(d1, d2))).isTrue();
    }
}
