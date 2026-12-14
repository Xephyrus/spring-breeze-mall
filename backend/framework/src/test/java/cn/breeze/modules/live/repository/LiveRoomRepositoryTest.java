package cn.breeze.modules.live.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.live.entity.dos.LiveRoom;
import cn.breeze.modules.live.mapper.LiveRoomMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 直播间开播/关播的条件更新（CAS）断言。
 *
 * <p>两个操作都会被并发触发：观众端反复点、主播端重复提交、定时任务补扫。
 * 条件写错的后果分别是——开播守卫失效会**重复推送开播通知**；
 * 关播守卫失效会**重复切断推流**并把统计值写两遍。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class LiveRoomRepositoryTest {

    private final LiveRoomMapper mapper = mock(LiveRoomMapper.class);
    private final LiveRoomRepository repository = new LiveRoomRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, LiveRoom.class);
    }

    /**
     * 开播守卫是 `status != LIVING`（不是 `= NEW`）：已结束的直播间也允许重新开播。
     *
     * <p>写成 `= NEW` 会让「结束后再开一次」失败，主播侧表现为「点了开播没反应」。
     */
    @Test
    void markLivingGuardsNotLiving() {
        when(mapper.update(any(), any())).thenReturn(1);

        assertThat(repository.markLiving("L1", "LIVING")).isTrue();

        AbstractWrapper<LiveRoom, ?, ?> wrapper = captured();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("id").contains("live_status").contains("<>");
        assertThat(wrapper.getSqlSet()).contains("live_status");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("L1", "LIVING");
    }

    /** 开播抢不到（返回 0）时必须如实返回 false，调用方据此不推消息。 */
    @Test
    void markLivingReturnsFalseWhenLost() {
        when(mapper.update(any(), any())).thenReturn(0);

        assertThat(repository.markLiving("L1", "LIVING")).isFalse();
    }

    /**
     * 关播守卫是 `status = LIVING`，且状态与四项统计值必须在**同一条 SQL** 里落库。
     *
     * <p>分两步写会留下「状态已结束但观看人数还是旧值」的窗口，前端立刻拉取就会看到 0。
     */
    @Test
    void markEndedWritesStatusAndStatsTogether() {
        when(mapper.update(any(), any())).thenReturn(1);
        Date endTime = new Date();

        assertThat(repository.markEnded("L1", "LIVING", "ENDED", endTime, 100L, 20, 300))
                .isTrue();

        AbstractWrapper<LiveRoom, ?, ?> wrapper = captured();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("live_status").contains("=");
        String set = wrapper.getSqlSet();
        assertThat(set)
                .contains("live_status")
                .contains("end_time")
                .contains("actual_view_number")
                .contains("comment_people_number")
                .contains("total_comments");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("L1", "LIVING", "ENDED", endTime, 100L, 20, 300);
    }

    /** 关播抢不到（返回 0）时必须如实返回 false，调用方据此不切流、不发消息。 */
    @Test
    void markEndedReturnsFalseWhenLost() {
        when(mapper.update(any(), any())).thenReturn(0);

        assertThat(repository.markEnded("L1", "LIVING", "ENDED", new Date(), 0L, 0, 0))
                .isFalse();
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<LiveRoom, ?, ?> captured() {
        ArgumentCaptor<Wrapper<LiveRoom>> captor =
                (ArgumentCaptor<Wrapper<LiveRoom>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(any(), captor.capture());
        return (AbstractWrapper<LiveRoom, ?, ?>) captor.getValue();
    }
}
