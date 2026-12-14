package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.BasePromotions;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;

/**
 * 促销实体通用数据访问（由各具体促销 Repository 继承）。
 *
 * <p>对应原先 {@code ServiceImpl} 提供的 {@code save/saveOrUpdate/list/page/count/update/remove}
 * 等能力，业务层只依赖具体 Repository，不直接接触 Mapper。
 *
 * @param <T> 促销实体类型
 * @author Bulbasaur
 * @since 2026-12-15
 */
public class PromotionRepository<T extends BasePromotions> {

    private final BaseMapper<T> baseMapper;

    /**
     * 构造器。
     *
     * @param baseMapper 促销实体的 Mapper
     */
    public PromotionRepository(BaseMapper<T> baseMapper) {
        this.baseMapper = baseMapper;
    }

    /**
     * 新增促销。
     *
     * @param promotion 促销实体
     * @return 是否成功
     */
    public boolean save(T promotion) {
        return baseMapper.insert(promotion) > 0;
    }

    /**
     * 新增或更新促销（主键为空或库中不存在则新增，否则更新）。
     *
     * @param promotion 促销实体
     * @return 是否成功
     */
    public boolean saveOrUpdate(T promotion) {
        String id = promotion.getId();
        if (id == null || id.isEmpty() || baseMapper.selectById(id) == null) {
            return baseMapper.insert(promotion) > 0;
        }
        return baseMapper.updateById(promotion) > 0;
    }

    /**
     * 按主键更新促销。
     *
     * @param promotion 促销实体
     * @return 是否成功
     */
    public boolean updateById(T promotion) {
        return baseMapper.updateById(promotion) > 0;
    }

    /**
     * 按条件更新促销。
     *
     * @param updateWrapper 更新条件
     * @return 是否至少更新一行
     */
    public boolean update(Wrapper<T> updateWrapper) {
        return baseMapper.update(null, updateWrapper) > 0;
    }

    /**
     * 按主键查询促销。
     *
     * @param id 主键
     * @return 促销实体，不存在时返回 null
     */
    public T getById(String id) {
        return baseMapper.selectById(id);
    }

    /**
     * 按条件查询促销列表。
     *
     * @param queryWrapper 查询条件
     * @return 促销列表
     */
    public List<T> list(Wrapper<T> queryWrapper) {
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 查询全部促销。
     *
     * @return 促销列表
     */
    public List<T> list() {
        return baseMapper.selectList(null);
    }

    /**
     * 按主键集合查询促销。
     *
     * @param ids 主键集合
     * @return 促销列表
     */
    public List<T> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return baseMapper.selectByIds(ids);
    }

    /**
     * 分页查询促销。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    public IPage<T> page(IPage<T> page, Wrapper<T> queryWrapper) {
        return baseMapper.selectPage(page, queryWrapper);
    }

    /**
     * 按条件统计促销数量。
     *
     * @param queryWrapper 查询条件
     * @return 数量
     */
    public long count(Wrapper<T> queryWrapper) {
        return baseMapper.selectCount(queryWrapper);
    }

    /**
     * 按条件查单条促销（多条时抛异常）。
     *
     * @param queryWrapper 查询条件
     * @return 促销实体，不存在时返回 null
     */
    public T getOne(Wrapper<T> queryWrapper) {
        return baseMapper.selectOne(queryWrapper);
    }

    /**
     * 按条件查单条促销。
     *
     * @param queryWrapper 查询条件
     * @param throwEx      多条记录时是否抛异常
     * @return 促销实体，不存在时返回 null
     */
    public T getOne(Wrapper<T> queryWrapper, boolean throwEx) {
        return baseMapper.selectOne(queryWrapper, throwEx);
    }

    /**
     * 批量新增促销。
     *
     * @param promotions 促销列表
     * @return 是否全部成功
     */
    public boolean saveBatch(Collection<T> promotions) {
        if (promotions == null || promotions.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (T promotion : promotions) {
            inserted += baseMapper.insert(promotion);
        }
        return inserted == promotions.size();
    }

    /**
     * 按条件删除促销。
     *
     * @param queryWrapper 删除条件
     * @return 是否至少删除一行
     */
    public boolean remove(Wrapper<T> queryWrapper) {
        return baseMapper.delete(queryWrapper) > 0;
    }

    /**
     * 按主键集合删除促销。
     *
     * @param ids 主键集合
     * @return 是否至少删除一行
     */
    public boolean removeByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
