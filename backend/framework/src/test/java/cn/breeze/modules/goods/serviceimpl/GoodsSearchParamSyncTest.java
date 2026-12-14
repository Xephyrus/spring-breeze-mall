package cn.breeze.modules.goods.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import cn.breeze.modules.goods.entity.dos.GoodsSearchParam;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * syncByGoodsId：先 DELETE 再 INSERT；解析为空时只 DELETE。
 *
 * @author Mike
 * @date 2026-09-03
 */
// Mockito/MyBatis-Plus 的泛型在运行时擦除，这里的 unchecked 告警无法在不改变语义前提下消除。
@SuppressWarnings("unchecked")
class GoodsSearchParamSyncTest {

    private final cn.breeze.modules.goods.repository.GoodsSearchParamRepository searchParamRepository =
            mock(cn.breeze.modules.goods.repository.GoodsSearchParamRepository.class);

    /**
     * 验证参数同步先删除旧记录再插入解析出的索引参数。
     */
    @Test
    void syncByGoodsIdDeletesThenInsertsParsedIndexedRows() {
        GoodsSearchParamServiceImpl service = spy(new GoodsSearchParamServiceImpl(
                null, searchParamRepository, null, null, null, mock(PlatformTransactionManager.class)));
        doReturn(1).when(searchParamRepository).deleteByGoodsId(any());
        doReturn(true).when(searchParamRepository).saveBatch(anyList());

        String json = """
                [{"paramName":"内存","paramValue":"8G","isIndex":1,"sort":1},{"paramName":"产地","paramValue":"广东","isIndex":0}]
                """;
        service.syncByGoodsId("goods-1", json);

        InOrder inOrder = inOrder(searchParamRepository);
        inOrder.verify(searchParamRepository).deleteByGoodsId(any());
        ArgumentCaptor<List<GoodsSearchParam>> captor = ArgumentCaptor.forClass(List.class);
        inOrder.verify(searchParamRepository).saveBatch(captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        GoodsSearchParam row = captor.getValue().get(0);
        assertThat(row.getGoodsId()).isEqualTo("goods-1");
        assertThat(row.getParamName()).isEqualTo("内存");
        assertThat(row.getParamValue()).isEqualTo("8G");
        assertThat(row.getParamSort()).isEqualTo(1);
    }

    /**
     * 验证参数解析结果为空时只删除旧倒排记录。
     */
    @Test
    void syncByGoodsIdOnlyDeletesWhenParseResultIsEmpty() {
        GoodsSearchParamServiceImpl service = spy(new GoodsSearchParamServiceImpl(
                null, searchParamRepository, null, null, null, mock(PlatformTransactionManager.class)));
        doReturn(1).when(searchParamRepository).deleteByGoodsId(any());

        service.syncByGoodsId("goods-empty", "[]");

        verify(searchParamRepository).deleteByGoodsId(any());
        verify(searchParamRepository, never()).saveBatch(anyList());
    }

    /**
     * 验证所有参数均不参与索引时只删除旧倒排记录。
     */
    @Test
    void syncByGoodsIdOnlyDeletesWhenIndexedFilterDropsAll() {
        GoodsSearchParamServiceImpl service = spy(new GoodsSearchParamServiceImpl(
                null, searchParamRepository, null, null, null, mock(PlatformTransactionManager.class)));
        doReturn(1).when(searchParamRepository).deleteByGoodsId(any());

        String json = """
                [{"paramName":"产地","paramValue":"广东","isIndex":0}]
                """;
        service.syncByGoodsId("goods-no-index", json);

        verify(searchParamRepository).deleteByGoodsId(any());
        verify(searchParamRepository, never()).saveBatch(anyList());
    }
}
