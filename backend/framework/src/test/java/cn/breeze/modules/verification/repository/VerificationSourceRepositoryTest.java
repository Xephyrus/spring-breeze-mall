package cn.breeze.modules.verification.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.system.mapper.VerificationSourceMapper;
import cn.breeze.modules.verification.entity.dos.VerificationSource;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 验证码资源仓库的委托与边界测试。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
class VerificationSourceRepositoryTest {

    private final VerificationSourceMapper mapper = mock(VerificationSourceMapper.class);
    private final VerificationSourceRepository repository = new VerificationSourceRepository(mapper);

    /** 初始化拼图缓存需要全部资源，不加任何过滤。 */
    @Test
    void listAllReadsEverySource() {
        List<VerificationSource> sources = List.of(new VerificationSource());
        when(mapper.selectList(null)).thenReturn(sources);

        assertThat(repository.listAll()).isSameAs(sources);
    }

    /** 分页条件由上层传入，仓库原样转发。 */
    @Test
    void pageMatchingDelegatesToMapper() {
        Page<VerificationSource> page = new Page<>(1, 10);
        when(mapper.selectPage(any(), any())).thenReturn(page);

        IPage<VerificationSource> result =
                repository.pageMatching(page, new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>());

        assertThat(result).isSameAs(page);
        verify(mapper).selectPage(any(), any());
    }

    /** 按主键查询：命中返回信息，未命中返回空。 */
    @Test
    void findByIdReturnsEmptyWhenMissing() {
        VerificationSource source = new VerificationSource();
        when(mapper.selectById("V1")).thenReturn(source);

        assertThat(repository.findById("V1")).contains(source);
        assertThat(repository.findById("missing")).isEmpty();
    }

    /** 增改删委托 mapper，返回值按影响行数判断。 */
    @Test
    void writeOperationsReportAffectedRows() {
        VerificationSource source = new VerificationSource();
        source.setId("V1");
        when(mapper.insert(any(VerificationSource.class))).thenReturn(1);
        when(mapper.updateById(any(VerificationSource.class))).thenReturn(1);
        when(mapper.deleteByIds(List.of("V1"))).thenReturn(1);

        assertThat(repository.insert(source)).isTrue();
        assertThat(repository.updateById(source)).isTrue();
        assertThat(repository.removeByIds(List.of("V1"))).isTrue();
    }

    /** 批量删除空集合不触发 SQL，避免生成非法 IN ()。 */
    @Test
    void removeByIdsWithEmptyCollectionSkipsMapper() {
        assertThat(repository.removeByIds(List.of())).isFalse();
        assertThat(repository.removeByIds(null)).isFalse();
        verify(mapper, org.mockito.Mockito.never()).deleteByIds(any(java.util.Collection.class));
    }

    /** 写入失败（影响行数为 0）返回 false。 */
    @Test
    void writeOperationsReturnFalseWhenNothingAffected() {
        VerificationSource source = new VerificationSource();
        when(mapper.insert(any(VerificationSource.class))).thenReturn(0);
        when(mapper.updateById(any(VerificationSource.class))).thenReturn(0);
        when(mapper.deleteByIds(List.of("V1"))).thenReturn(0);

        assertThat(repository.insert(source)).isFalse();
        assertThat(repository.updateById(source)).isFalse();
        assertThat(repository.removeByIds(List.of("V1"))).isFalse();
    }

    @SuppressWarnings("unchecked")
    private static Class<Wrapper<VerificationSource>> wrapperType() {
        return (Class<Wrapper<VerificationSource>>) (Class<?>) Wrapper.class;
    }
}
