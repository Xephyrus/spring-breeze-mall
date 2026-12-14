package cn.breeze.modules.search.repository;

import cn.breeze.modules.search.entity.dos.CustomWords;
import cn.breeze.modules.search.entity.dos.HotWordsHistory;
import cn.breeze.modules.search.mapper.CustomWordsMapper;
import cn.breeze.modules.search.mapper.HotWordsHistoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 搜索词库数据访问（自定义分词 + 热词历史）。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * <p>注意：`GoodsSearchServiceImpl` 里的 `QueryWrapper<GoodsSkuDTO>` **不在**这里收口——
 * 那是「搜索参数 → 联表 SQL」的构造器，属 query-support。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class SearchWordRepository {

    private final CustomWordsMapper customWordsMapper;
    private final HotWordsHistoryMapper hotWordsHistoryMapper;

    /**
     * 查已启用的自定义分词（部署分词词典时用）。
     *
     * <p>`disabled` 列语义是反的：1 表示**启用**。这里保留原实现的取值，不做"修正"——
     * 改语义会让已部署的词典立刻失效。
     *
     * @param enabledFlag 启用标记（原实现取 1）
     * @return 分词列表
     */
    public List<CustomWords> listEnabled(int enabledFlag) {
        return customWordsMapper.selectList(
                new LambdaQueryWrapper<CustomWords>().eq(CustomWords::getDisabled, enabledFlag));
    }

    /**
     * 按分词名查（新增前的重名判断）。
     *
     * @param name 分词名
     * @return 分词（不存在时为空）
     */
    public Optional<CustomWords> findByName(String name) {
        return Optional.ofNullable(customWordsMapper.selectOne(
                new LambdaQueryWrapper<CustomWords>().eq(CustomWords::getName, name), false));
    }

    /**
     * 按分词名删除（重名但未启用时先清掉旧的）。
     *
     * @param name 分词名
     * @return 影响行数
     */
    public int deleteByName(String name) {
        return customWordsMapper.delete(new LambdaQueryWrapper<CustomWords>().eq(CustomWords::getName, name));
    }

    /**
     * 按分词名批量删除（批量删词）。
     *
     * @param names 分词名集合
     * @return 影响行数
     */
    public int deleteByNames(Collection<String> names) {
        if (names == null || names.isEmpty()) {
            return 0;
        }
        return customWordsMapper.delete(new LambdaQueryWrapper<CustomWords>().in(CustomWords::getName, names));
    }

    /**
     * 分词分页（名称模糊）。
     *
     * @param page  分页参数
     * @param words 名称模糊条件
     * @return 分页结果
     */
    public IPage<CustomWords> pageByNameLike(IPage<CustomWords> page, String words) {
        return customWordsMapper.selectPage(
                page, new LambdaQueryWrapper<CustomWords>().like(CustomWords::getName, words));
    }

    /**
     * 判断分词是否已存在。
     *
     * @param words 分词名
     * @return 是否存在
     */
    public boolean existsByName(String words) {
        return customWordsMapper.selectCount(new LambdaQueryWrapper<CustomWords>().eq(CustomWords::getName, words)) > 0;
    }

    /**
     * 按时间区间查热词历史（按天汇总用）。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 热词历史列表
     */
    public List<HotWordsHistory> listByCreateTimeBetween(Date start, Date end) {
        QueryWrapper<HotWordsHistory> wrapper = new QueryWrapper<>();
        wrapper.between("create_time", start, end);
        return hotWordsHistoryMapper.selectList(wrapper);
    }
}
