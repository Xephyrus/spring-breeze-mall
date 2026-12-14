package cn.breeze.modules.store.repository;

import cn.breeze.modules.store.entity.dos.FreightTemplate;
import cn.breeze.modules.store.mapper.FreightTemplateMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 运费模板数据访问。
 *
 * <p>模板与店铺是强绑定：所有查询都带 {@code storeId}，删除也要求同时匹配店铺，
 * 避免越权删别人店的模板。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class FreightTemplateRepository {

    private final FreightTemplateMapper freightTemplateMapper;

    /**
     * 查店铺的全部运费模板。
     *
     * @param storeId 店铺主键
     * @return 模板列表
     */
    /**
     * 按主键查询运费模板。
     *
     * @param id 主键
     * @return 模板（不存在时为空）
     */
    public java.util.Optional<FreightTemplate> findById(String id) {
        return java.util.Optional.ofNullable(freightTemplateMapper.selectById(id));
    }

    /**
     * 新增运费模板。
     *
     * @param freightTemplate 模板
     * @return 是否成功
     */
    public boolean insert(FreightTemplate freightTemplate) {
        return freightTemplateMapper.insert(freightTemplate) > 0;
    }

    /**
     * 按主键更新运费模板。
     *
     * @param freightTemplate 模板
     * @return 是否成功
     */
    public boolean updateById(FreightTemplate freightTemplate) {
        return freightTemplateMapper.updateById(freightTemplate) > 0;
    }

    public List<FreightTemplate> listByStoreId(String storeId) {
        return freightTemplateMapper.selectList(
                new LambdaQueryWrapper<FreightTemplate>().eq(FreightTemplate::getStoreId, storeId));
    }

    /**
     * 店铺运费模板分页。
     *
     * @param page    分页参数
     * @param storeId 店铺主键
     * @return 分页结果
     */
    public IPage<FreightTemplate> pageByStoreId(IPage<FreightTemplate> page, String storeId) {
        return freightTemplateMapper.selectPage(
                page, new LambdaQueryWrapper<FreightTemplate>().eq(FreightTemplate::getStoreId, storeId));
    }

    /**
     * 按「店铺 + 主键」删除模板（店铺端越权保护）。
     *
     * @param storeId 店铺主键
     * @param id      模板主键
     * @return 影响行数
     */
    public int deleteByStoreIdAndId(String storeId, String id) {
        return freightTemplateMapper.delete(new LambdaQueryWrapper<FreightTemplate>()
                .eq(FreightTemplate::getStoreId, storeId)
                .eq(FreightTemplate::getId, id));
    }
}
