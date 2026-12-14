package cn.breeze.modules.system.repository;

import cn.breeze.modules.system.entity.dos.SensitiveWords;
import cn.breeze.modules.system.mapper.SensitiveWordsMapper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 敏感词数据访问。
 *
 * <p>敏感词同样是小字典表，刷新缓存时全量读取是刻意的。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Repository
@RequiredArgsConstructor
public class SensitiveWordsRepository {

    private final SensitiveWordsMapper sensitiveWordsMapper;

    /**
     * 查询全部敏感词。
     *
     * @return 敏感词列表
     */
    public List<SensitiveWords> listAll() {
        return sensitiveWordsMapper.selectList(null);
    }

    /**
     * 分页查询。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<SensitiveWords> page(
            com.baomidou.mybatisplus.core.metadata.IPage<SensitiveWords> page) {
        return sensitiveWordsMapper.selectPage(page, null);
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 记录（不存在时为空）
     */
    public Optional<SensitiveWords> findById(String id) {
        return Optional.ofNullable(sensitiveWordsMapper.selectById(id));
    }

    /**
     * 新增。
     *
     * @param sensitiveWords 记录
     * @return 是否成功
     */
    public boolean insert(SensitiveWords sensitiveWords) {
        return sensitiveWordsMapper.insert(sensitiveWords) > 0;
    }

    /**
     * 按主键更新。
     *
     * @param sensitiveWords 记录
     * @return 是否成功
     */
    public boolean updateById(SensitiveWords sensitiveWords) {
        return sensitiveWordsMapper.updateById(sensitiveWords) > 0;
    }

    /**
     * 按主键集合批量删除。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return sensitiveWordsMapper.deleteByIds(ids);
    }
}
