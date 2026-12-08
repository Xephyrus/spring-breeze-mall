package cn.lili.modules.order.order.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.modules.order.order.entity.dos.OrderItem;
import cn.lili.modules.order.order.entity.enums.CommentStatusEnum;
import cn.lili.modules.order.order.mapper.OrderItemMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 评价抢占的条件更新。
 *
 * <p>评价创建是「查状态 → 写评价 → 改状态」，li_member_evaluation 没有 order_item_sn 唯一约束。
 * 用户手点评价和系统自动好评并发时，两边都会通过状态检查、各写一条评价。
 * `markCommentFinished` 把「未评价 → 已评价」做成条件更新，抢不到的一方回滚。
 *
 * @author Bulishi
 */
@SuppressWarnings("unchecked")
class OrderItemCommentCasTest {

    private OrderItemServiceImpl orderItemService;
    private OrderItemMapper orderItemMapper;

    @BeforeAll
    static void initMybatisEntityCache() {
        TableInfoBuilder.init();
    }

    private static final class TableInfoBuilder {
        static void init() {
            MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
            TableInfoHelper.initTableInfo(assistant, OrderItem.class);
        }
    }

    @BeforeEach
    void setUp() {
        orderItemService = new OrderItemServiceImpl(null);
        orderItemMapper = mock(OrderItemMapper.class);
        ReflectionTestUtils.setField(orderItemService, "baseMapper", orderItemMapper);
        ReflectionTestUtils.setField(
                orderItemService,
                "orderItemRepository",
                new cn.lili.modules.order.order.repository.OrderItemRepository(orderItemMapper));
    }

    @Test
    @DisplayName("抢到「未评价 → 已评价」时返回 true")
    void markSucceedsWhenUnfinished() {
        when(orderItemMapper.update(any(), any(Wrapper.class))).thenReturn(1);

        assertTrue(orderItemService.markCommentFinished("OI-1"));

        ArgumentCaptor<Wrapper<OrderItem>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(orderItemMapper).update(any(), captor.capture());
        String sql = captor.getValue().getSqlSegment();
        assertTrue(sql.contains("comment_status"), "条件更新必须带上评价状态: " + sql);
    }

    @Test
    @DisplayName("已被其他请求抢先评价时返回 false")
    void markFailsWhenAlreadyFinished() {
        when(orderItemMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        assertFalse(orderItemService.markCommentFinished("OI-1"));
    }

    @Test
    @DisplayName("条件更新使用未评价状态作为前置条件")
    void casUsesUnfinishedStatus() {
        when(orderItemMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        orderItemService.markCommentFinished("OI-1");

        ArgumentCaptor<Wrapper<OrderItem>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(orderItemMapper).update(any(), captor.capture());
        Wrapper<OrderItem> wrapper = captor.getValue();
        // 触发参数填充后再看绑定值
        String sql = wrapper.getSqlSegment();
        String params =
                wrapper instanceof com.baomidou.mybatisplus.core.conditions.AbstractWrapper<?, ?, ?> abstractWrapper
                        ? String.valueOf(abstractWrapper.getParamNameValuePairs())
                        : "";
        assertTrue(
                String.valueOf(wrapper).contains(CommentStatusEnum.UNFINISHED.name())
                        || params.contains(CommentStatusEnum.UNFINISHED.name()),
                "前置条件应为未评价: " + sql + " " + params);
    }
}
