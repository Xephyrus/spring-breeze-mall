package cn.breeze.modules.file.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.file.entity.File;
import cn.breeze.modules.file.entity.dto.FileOwnerDTO;
import cn.breeze.modules.file.mapper.FileMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 文件 Repository：查询条件集中在数据访问层之后，越权范围与筛选条件仍然生效。
 *
 * <p>回归背景：这些条件原来散在 `FileServiceImpl` 里，收进 `FileRepository` 后必须保证
 * 「客户/商家只能删自己的文件」这类范围条件没有被漏掉。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
class FileRepositoryTest {

    private FileMapper fileMapper;
    private FileRepository repository;

    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, File.class);
    }

    @BeforeEach
    void setUp() {
        fileMapper = mock(FileMapper.class);
        repository = new FileRepository(fileMapper);
    }

    private String capturedSqlSegment() {
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Wrapper<File>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(fileMapper).selectList(captor.capture());
        return captor.getValue().getSqlSegment();
    }

    @Test
    void listOwnedByIdsScopesToOwnerWhenGiven() {
        when(fileMapper.selectList(any())).thenReturn(List.of());

        repository.listOwnedByIds(List.of("f1", "f2"), "MEMBER", "m1");

        String sql = capturedSqlSegment();
        assertThat(sql).contains("user_enums").contains("owner_id");
    }

    @Test
    void listOwnedByIdsSkipsOwnerConditionForManager() {
        when(fileMapper.selectList(any())).thenReturn(List.of());

        repository.listOwnedByIds(List.of("f1"), "MANAGER", null);

        String sql = capturedSqlSegment();
        assertThat(sql).contains("user_enums");
        assertThat(sql).doesNotContain("owner_id");
    }

    @Test
    void listOwnedByIdsReturnsEmptyWithoutQuerying() {
        assertThat(repository.listOwnedByIds(List.of(), "MEMBER", "m1")).isEmpty();
        verify(fileMapper, org.mockito.Mockito.never()).selectList(any());
    }

    @Test
    void pageForOwnerAlwaysFiltersByUserEnums() {
        when(fileMapper.selectPage(any(), any())).thenReturn(null);

        FileOwnerDTO query = new FileOwnerDTO();
        query.setUserEnums("STORE");
        query.setFileCategory("IMAGE");
        repository.pageForOwner(query);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Wrapper<File>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(fileMapper).selectPage(any(), captor.capture());
        String sql = captor.getValue().getSqlSegment();
        assertThat(sql).contains("user_enums").contains("file_category");
    }
}
