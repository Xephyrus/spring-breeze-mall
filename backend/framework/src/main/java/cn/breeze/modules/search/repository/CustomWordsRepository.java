package cn.breeze.modules.search.repository;

import cn.breeze.modules.search.entity.dos.CustomWords;
import cn.breeze.modules.search.mapper.CustomWordsMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 自定义分词数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.search.repository.SearchWordRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class CustomWordsRepository {

    private final CustomWordsMapper customWordsMapper;

    /**
     * 新增分词。
     *
     * @param customWords 分词
     * @return 是否成功
     */
    public boolean insert(CustomWords customWords) {
        return customWordsMapper.insert(customWords) > 0;
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 分词（不存在时为空）
     */
    public Optional<CustomWords> findById(String id) {
        return Optional.ofNullable(customWordsMapper.selectById(id));
    }

    /**
     * 按主键更新。
     *
     * @param customWords 分词
     * @return 是否成功
     */
    public boolean updateById(CustomWords customWords) {
        return customWordsMapper.updateById(customWords) > 0;
    }

    /**
     * 按主键删除。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return customWordsMapper.deleteById(id) > 0;
    }

    /**
     * 批量插入（忽略重复，SQL 见 mapper 上的注解）。
     *
     * @param customWordsList 分词列表
     * @return 实际插入行数
     */
    public long insertIgnoreBatch(List<CustomWords> customWordsList) {
        if (customWordsList == null || customWordsList.isEmpty()) {
            return 0L;
        }
        return customWordsMapper.insertIgnoreBatchAllColumn(customWordsList);
    }
}
