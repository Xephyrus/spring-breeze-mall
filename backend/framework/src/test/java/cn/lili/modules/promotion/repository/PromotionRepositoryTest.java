package cn.lili.modules.promotion.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.modules.promotion.entity.dos.Coupon;
import cn.lili.modules.promotion.mapper.CouponMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 通用促销 Repository：saveOrUpdate 语义、批量与条件读写。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@SuppressWarnings({"unchecked", "rawtypes"})
class PromotionRepositoryTest {

    private final CouponMapper mapper = mock(CouponMapper.class);
    private final PromotionRepository<Coupon> repository = new PromotionRepository<>(mapper);

    private Coupon coupon(String id) {
        Coupon coupon = new Coupon();
        coupon.setId(id);
        return coupon;
    }

    @Test
    void saveUpdateByIdAndGetByIdDelegate() {
        Coupon coupon = coupon("c1");
        when(mapper.insert(coupon)).thenReturn(1);
        when(mapper.updateById(coupon)).thenReturn(1);
        when(mapper.selectById("c1")).thenReturn(coupon);

        assertThat(repository.save(coupon)).isTrue();
        assertThat(repository.updateById(coupon)).isTrue();
        assertThat(repository.getById("c1")).isSameAs(coupon);
    }

    @Test
    void saveOrUpdateInsertsWhenMissingAndUpdatesWhenExisting() {
        Coupon created = coupon(null);
        when(mapper.insert(created)).thenReturn(1);
        assertThat(repository.saveOrUpdate(created)).isTrue();
        verify(mapper, never()).updateById(created);

        Coupon absentWithId = coupon("c2");
        when(mapper.selectById("c2")).thenReturn(null);
        when(mapper.insert(absentWithId)).thenReturn(1);
        assertThat(repository.saveOrUpdate(absentWithId)).isTrue();

        Coupon existing = coupon("c3");
        when(mapper.selectById("c3")).thenReturn(coupon("c3"));
        when(mapper.updateById(existing)).thenReturn(1);
        assertThat(repository.saveOrUpdate(existing)).isTrue();
        verify(mapper).updateById(existing);
    }

    @Test
    void listPageCountAndGetOneDelegate() {
        Wrapper<Coupon> wrapper = mock(Wrapper.class);
        Coupon row = coupon("c1");
        when(mapper.selectList(wrapper)).thenReturn(List.of(row));
        when(mapper.selectList(null)).thenReturn(List.of(row));
        assertThat(repository.list(wrapper)).containsExactly(row);
        assertThat(repository.list()).containsExactly(row);

        IPage<Coupon> page = new Page<>(1, 10);
        when(mapper.selectPage(page, wrapper)).thenReturn(page);
        assertThat(repository.page(page, wrapper)).isSameAs(page);

        when(mapper.selectCount(wrapper)).thenReturn(4L);
        assertThat(repository.count(wrapper)).isEqualTo(4L);

        when(mapper.selectOne(wrapper)).thenReturn(row);
        when(mapper.selectOne(wrapper, false)).thenReturn(row);
        assertThat(repository.getOne(wrapper)).isSameAs(row);
        assertThat(repository.getOne(wrapper, false)).isSameAs(row);

        assertThat(repository.listByIds(List.of())).isEmpty();
        when(mapper.selectByIds(List.of("c1"))).thenReturn(List.of(row));
        assertThat(repository.listByIds(List.of("c1"))).containsExactly(row);
    }

    @Test
    void batchWriteAndRemoveDelegate() {
        assertThat(repository.saveBatch(List.of())).isTrue();
        Coupon c1 = coupon("c1");
        Coupon c2 = coupon("c2");
        when(mapper.insert(c1)).thenReturn(1);
        when(mapper.insert(c2)).thenReturn(1);
        assertThat(repository.saveBatch(List.of(c1, c2))).isTrue();

        Wrapper<Coupon> wrapper = mock(Wrapper.class);
        when(mapper.update(isNull(), eq(wrapper))).thenReturn(1);
        assertThat(repository.update(wrapper)).isTrue();

        when(mapper.delete(wrapper)).thenReturn(1);
        assertThat(repository.remove(wrapper)).isTrue();

        assertThat(repository.removeByIds(List.of())).isFalse();
        when(mapper.deleteByIds(List.of("c1"))).thenReturn(1);
        assertThat(repository.removeByIds(List.of("c1"))).isTrue();
    }
}
