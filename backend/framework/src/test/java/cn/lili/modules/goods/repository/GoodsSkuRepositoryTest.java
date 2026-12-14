package cn.lili.modules.goods.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.modules.goods.entity.dos.GoodsSku;
import cn.lili.modules.goods.entity.dto.GoodsSkuDTO;
import cn.lili.modules.goods.mapper.GoodsSkuMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 商品 SKU Repository 的 CRUD/批量/分页委托测试。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@SuppressWarnings({"unchecked", "rawtypes"})
class GoodsSkuRepositoryTest {

    private final GoodsSkuMapper mapper = mock(GoodsSkuMapper.class);
    private final GoodsSkuRepository repository = new GoodsSkuRepository(mapper);

    private GoodsSku sku(String id) {
        GoodsSku sku = new GoodsSku();
        sku.setId(id);
        return sku;
    }

    @Test
    void findByIdAndCrudDelegatesToMapper() {
        GoodsSku sku = sku("s1");
        when(mapper.selectById("s1")).thenReturn(sku);
        assertThat(repository.findById("s1")).isPresent();
        assertThat(repository.findById("s1").get()).isSameAs(sku);
        when(mapper.selectById("missing")).thenReturn(null);
        assertThat(repository.findById("missing")).isEmpty();

        when(mapper.updateById(sku)).thenReturn(1);
        assertThat(repository.updateById(sku)).isTrue();
        when(mapper.updateById(sku)).thenReturn(0);
        assertThat(repository.updateById(sku)).isFalse();
    }

    @Test
    void saveBatchEmptyAndNonEmpty() {
        assertThat(repository.saveBatch(List.of())).isTrue();
        assertThat(repository.saveBatch(null)).isTrue();
        verify(mapper, never()).insert(any(GoodsSku.class));

        GoodsSku s1 = sku("s1");
        GoodsSku s2 = sku("s2");
        when(mapper.insert(s1)).thenReturn(1);
        when(mapper.insert(s2)).thenReturn(1);
        assertThat(repository.saveBatch(List.of(s1, s2))).isTrue();
    }

    @Test
    void updateBatchByIdAndSaveOrUpdateBatch() {
        assertThat(repository.updateBatchById(List.of())).isTrue();
        assertThat(repository.updateBatchById(null)).isTrue();

        GoodsSku existing = sku("s1");
        GoodsSku created = sku(null);
        when(mapper.updateById(existing)).thenReturn(1);
        when(mapper.insert(created)).thenReturn(1);
        assertThat(repository.saveOrUpdateBatch(List.of(existing, created))).isTrue();
        verify(mapper).updateById(existing);
        verify(mapper).insert(created);
    }

    @Test
    void queryMethodsDelegate() {
        Wrapper<GoodsSku> wrapper = mock(Wrapper.class);
        IPage<GoodsSku> page = new Page<>(1, 10);
        when(mapper.selectPage(page, wrapper)).thenReturn(page);
        assertThat(repository.pageMatching(page, wrapper)).isSameAs(page);

        List<GoodsSku> rows = List.of(sku("s1"));
        when(mapper.selectList(wrapper)).thenReturn(rows);
        assertThat(repository.listMatching(wrapper)).isSameAs(rows);

        assertThat(repository.listByIds(List.of())).isEmpty();
        assertThat(repository.listByIds(null)).isEmpty();
        when(mapper.selectByIds(List.of("s1"))).thenReturn(rows);
        assertThat(repository.listByIds(List.of("s1"))).isSameAs(rows);

        Wrapper<GoodsSkuDTO> dtoWrapper = mock(Wrapper.class);
        IPage<GoodsSkuDTO> dtoPage = new Page<>(1, 10);
        when(mapper.queryByParams(dtoPage, dtoWrapper)).thenReturn(dtoPage);
        assertThat(repository.queryByParams(dtoPage, dtoWrapper)).isSameAs(dtoPage);
    }

    @Test
    void listSkuIdsAndUpdateMatchingDelegate() {
        when(mapper.getGoodsSkuIdByGoodsId("g1")).thenReturn(List.of("s1", "s2"));
        assertThat(repository.listSkuIdsByGoodsId("g1")).containsExactly("s1", "s2");

        Wrapper<GoodsSku> wrapper = mock(Wrapper.class);
        when(mapper.update(org.mockito.ArgumentMatchers.<GoodsSku>isNull(), eq(wrapper)))
                .thenReturn(1);
        assertThat(repository.updateMatching(wrapper)).isTrue();
    }
}
