package cn.breeze.modules.message.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.message.entity.dos.NoticeMessage;
import cn.breeze.modules.message.mapper.NoticeMessageTemplateMapper;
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
 * {@link NoticeMessageRepository} 的 `or` 分组语义测试。
 *
 * <p>这个域的历史数据迁移大量使用「场景码命中 **或** 标题模糊命中」。
 * 这些 `or` 一旦被"整理"成连续条件，删除范围会放大——把本该保留的模板一起删掉，
 * 结果是用户收不到通知、商家收不到订单提醒，而且**没有任何报错**。
 *
 * <p>所以断言的是生成的 SQL 里 `OR` / 分组括号是否存在，而不是"删除方法被调用了"。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class NoticeMessageRepositoryTest {

    private final NoticeMessageTemplateMapper mapper = mock(NoticeMessageTemplateMapper.class);
    private final NoticeMessageRepository repository = new NoticeMessageRepository(mapper);

    /** MyBatis-Plus 的 Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, NoticeMessage.class);
    }

    /**
     * 「场景码 = X 或 标题 like Y」必须同时出现两个条件与 OR。
     *
     * <p>只保留一个条件的话：要么漏删历史数据、要么把同标题的其它模板误删。
     */
    @Test
    void deleteBySceneCodeOrNodeLikeKeepsBothBranches() {
        when(mapper.delete(any())).thenReturn(2);

        repository.deleteBySceneCodeOrNodeLike("ORDER_EVALUATION", "订单评价");

        AbstractWrapper<NoticeMessage, ?, ?> wrapper = capturedDelete();
        String sql = wrapper.getSqlSegment();
        assertThat(sql)
                .contains("scene_code")
                .contains("OR")
                .contains("notice_node")
                .contains("LIKE");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("ORDER_EVALUATION", "%订单评价%");
    }

    /**
     * 「类型 + 分组内的 or」必须保留分组括号。
     *
     * <p>拆开分组后 `type = MEMBER` 会只作用于组内第一行，后续 `or` 分支脱离类型限制，
     * 删除范围放大到其它类型。
     */
    @Test
    void deleteByTypeAndSceneCodesOrNodesKeepsGrouping() {
        when(mapper.delete(any())).thenReturn(3);

        repository.deleteByTypeAndSceneCodesOrNodes(
                "MEMBER", List.of("ORDER_CREATE_SUCCESS", "ORDER_PAY_SUCCESS"), List.of("订单提交成功通知"));

        AbstractWrapper<NoticeMessage, ?, ?> wrapper = capturedDelete();
        String sql = wrapper.getSqlSegment();
        assertThat(sql).contains("type").contains("AND").contains("(").contains("OR");
        assertThat(wrapper.getParamNameValuePairs().values())
                .contains("MEMBER", "ORDER_CREATE_SUCCESS", "ORDER_PAY_SUCCESS", "订单提交成功通知");
    }

    /** 多条「标题 like」的规则（规则 9）必须每条都以 OR 连接。 */
    @Test
    void deleteBySceneCodeOrNodeLikesJoinsEveryKeywordWithOr() {
        when(mapper.delete(any())).thenReturn(1);

        repository.deleteBySceneCodeOrNodeLikes("WALLET_WITHDRAWAL_CREATE", List.of("提现申请提交成功", "余额提现申请提交成功"));

        AbstractWrapper<NoticeMessage, ?, ?> wrapper = capturedDelete();
        String sql = wrapper.getSqlSegment();
        assertThat(sql.split("OR", -1).length - 1).isGreaterThanOrEqualTo(2);
        assertThat(wrapper.getParamNameValuePairs().values())
                .contains("WALLET_WITHDRAWAL_CREATE", "%提现申请提交成功%", "%余额提现申请提交成功%");
    }

    /** 按「场景码或标题」解析模板：必须带 LIMIT 1 且容忍多条（不抛异常）。 */
    @SuppressWarnings("unchecked")
    @Test
    void findBySceneCodeOrNodeToleratesDuplicateRows() {
        when(mapper.selectOne(any(), any(Boolean.class))).thenReturn(null);

        repository.findBySceneCodeOrNode("AFTER_SALE_AUDIT", "售后审核通知");

        ArgumentCaptor<Wrapper<NoticeMessage>> captor =
                (ArgumentCaptor<Wrapper<NoticeMessage>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture(), any(Boolean.class));
        AbstractWrapper<NoticeMessage, ?, ?> wrapper = (AbstractWrapper<NoticeMessage, ?, ?>) captor.getValue();
        assertThat(wrapper.getSqlSegment())
                .contains("scene_code")
                .contains("OR")
                .contains("notice_node");
        assertThat(wrapper.getCustomSqlSegment()).contains("LIMIT 1");
    }

    /** 平台端统一关闭只写 notice_status，不动短信与公众号状态。 */
    @Test
    void closeByTypeTouchesOnlyNoticeStatus() {
        when(mapper.update(any(), any())).thenReturn(4);

        repository.closeByType("PLATFORM", "CLOSE");

        AbstractWrapper<NoticeMessage, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).contains("type");
        assertThat(wrapper.getSqlSet())
                .contains("notice_status")
                .doesNotContain("sms_status")
                .doesNotContain("notice_node");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("PLATFORM", "CLOSE");
    }

    /** 类型为空时不生成类型条件（否则管理端只能看到某一类模板）。 */
    @SuppressWarnings("unchecked")
    @Test
    void pageByTypeSkipsFilterWhenBlank() {
        when(mapper.selectPage(any(), any())).thenReturn(null);

        repository.pageByType(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10), "");

        ArgumentCaptor<Wrapper<NoticeMessage>> captor =
                (ArgumentCaptor<Wrapper<NoticeMessage>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectPage(any(), captor.capture());
        assertThat(captor.getValue().getSqlSegment()).doesNotContain("type");
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<NoticeMessage, ?, ?> capturedDelete() {
        ArgumentCaptor<Wrapper<NoticeMessage>> captor =
                (ArgumentCaptor<Wrapper<NoticeMessage>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).delete(captor.capture());
        return (AbstractWrapper<NoticeMessage, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private AbstractWrapper<NoticeMessage, ?, ?> capturedUpdate() {
        ArgumentCaptor<Wrapper<NoticeMessage>> captor =
                (ArgumentCaptor<Wrapper<NoticeMessage>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(any(), captor.capture());
        return (AbstractWrapper<NoticeMessage, ?, ?>) captor.getValue();
    }
}
