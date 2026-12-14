package cn.breeze.modules.im.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.im.entity.dos.ImMessage;
import cn.breeze.modules.im.entity.dos.ImTalk;
import cn.breeze.modules.im.mapper.ImMessageMapper;
import cn.breeze.modules.im.mapper.ImTalkMapper;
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
 * 客服会话的「双向匹配」语义测试。
 *
 * <p>会话与历史消息都是「两人一条」，所以条件里必然出现 `(A且B) 或 (B且A)` 这种成组结构。
 * 一旦把括号展平，后果不是查不到，而是**串会话**——用户看到别人的聊天记录。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class ImRepositoryTest {

    private final ImMessageMapper messageMapper = mock(ImMessageMapper.class);
    private final ImTalkMapper talkMapper = mock(ImTalkMapper.class);
    private final ImMessageRepository messageRepository = new ImMessageRepository(messageMapper);
    private final ImTalkRepository talkRepository = new ImTalkRepository(talkMapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, ImMessage.class);
        TableInfoHelper.initTableInfo(assistant, ImTalk.class);
    }

    /**
     * 历史消息必须是「我发给对方」**或**「对方发给我」，且成组。
     *
     * <p>断言：SQL 里出现 OR、出现分组括号、两个方向的四个参数都在。
     */
    @Test
    void historyMatchesBothDirections() {
        when(messageMapper.selectList(any())).thenReturn(List.of());

        messageRepository.listHistoryBetween("ME", "OTHER");

        AbstractWrapper<ImMessage, ?, ?> wrapper = capturedList(messageMapper);
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("OR").contains("(");
        // 两个方向各需一处 to_user 与 from_user；少于 2 就是漏了某个方向
        assertThat(countOf(sql, "to_user")).isEqualTo(2);
        assertThat(countOf(sql, "from_user")).isEqualTo(2);
        assertThat(wrapper.getParamNameValuePairs().values()).contains("ME", "OTHER", "ME", "OTHER");
        assertThat(sql).contains("ORDER BY");
    }

    /**
     * 会话查找同理：两个方向都要匹配，否则同一对用户会开出两条会话，
     * 表现为「消息发出去对方看不到」。
     */
    @Test
    void findTalkMatchesBothDirections() {
        when(talkMapper.selectOne(any())).thenReturn(null);

        talkRepository.findBetween("SELF", "PEER");

        AbstractWrapper<ImTalk, ?, ?> wrapper = capturedSelectOne(talkMapper);
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("user_id1").contains("user_id2").contains("OR").contains("(");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("SELF", "PEER");
    }

    /**
     * 会话列表按「参与人包含我」过滤；按昵称搜索时**排除自己那一侧**。
     *
     * <p>不排除的话，搜自己的昵称会把自己的会话全搜出来，看起来像搜到了别人。
     */
    @Test
    void talkListExcludesSelfSideOnNameSearch() {
        when(talkMapper.selectList(any())).thenReturn(List.of());

        talkRepository.listByParticipant("ME", "张三");

        AbstractWrapper<ImTalk, ?, ?> wrapper = capturedList(talkMapper);
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("user_id1").contains("user_id2").contains("OR");
        assertThat(sql).contains("<>").contains("LIKE");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("ME", "%张三%");
        assertThat(sql).contains("ORDER BY");
    }

    /** 昵称为空时不生成模糊条件（管理端默认列表）。 */
    @Test
    void talkListSkipsNameFilterWhenBlank() {
        when(talkMapper.selectList(any())).thenReturn(List.of());

        talkRepository.listByParticipant("ME", "");

        AbstractWrapper<ImTalk, ?, ?> wrapper = capturedList(talkMapper);
        assertThat(wrapper.getSqlSegment()).doesNotContain("LIKE");
    }

    /** 更新最后一条消息必须写 3 个字段（内容、时间、类型），会话列表排序依赖它。 */
    @SuppressWarnings("unchecked")
    @Test
    void updateLastMessageWritesAllThreeFields() {
        when(talkMapper.update(any(), any())).thenReturn(1);
        Date time = new Date();

        talkRepository.updateLastMessage("T1", "你好", time, "TEXT");

        ArgumentCaptor<Wrapper<ImTalk>> captor =
                (ArgumentCaptor<Wrapper<ImTalk>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(talkMapper).update(any(), captor.capture());
        AbstractWrapper<ImTalk, ?, ?> wrapper = (AbstractWrapper<ImTalk, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("id");
        assertThat(wrapper.getSqlSet())
                .contains("last_talk_message")
                .contains("last_talk_time")
                .contains("last_message_type");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("T1", "你好", time, "TEXT");
    }

    /** 标已读必须限定 `to_user`：只按会话标会把别人收到的消息也标成已读。 */
    @SuppressWarnings("unchecked")
    @Test
    void markReadScopesToRecipient() {
        when(messageMapper.update(any(), any())).thenReturn(2);

        messageRepository.markRead("T1", "ME");

        ArgumentCaptor<Wrapper<ImMessage>> captor =
                (ArgumentCaptor<Wrapper<ImMessage>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(messageMapper).update(any(), captor.capture());
        AbstractWrapper<ImMessage, ?, ?> wrapper = (AbstractWrapper<ImMessage, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment()).contains("talk_id").contains("to_user");
        assertThat(wrapper.getSqlSet()).contains("is_read");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("T1", "ME", true);
    }

    private static int countOf(String text, String needle) {
        int count = 0;
        int index = text.indexOf(needle);
        while (index >= 0) {
            count++;
            index = text.indexOf(needle, index + needle.length());
        }
        return count;
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> capturedList(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectList(captor.capture());
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private <T> AbstractWrapper<T, ?, ?> capturedSelectOne(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper) {
        ArgumentCaptor<Wrapper<T>> captor =
                (ArgumentCaptor<Wrapper<T>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture());
        return (AbstractWrapper<T, ?, ?>) captor.getValue();
    }
}
