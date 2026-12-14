package cn.breeze.modules.store.repository;

import cn.breeze.modules.store.entity.dos.FreightTemplateChild;
import cn.breeze.modules.store.mapper.FreightTemplateChildMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 运费模板子项（按地区计费的明细行）数据访问。
 *
 * <p>子项没有独立生命周期：模板删除时必须一起删，否则会留下孤儿行。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class FreightTemplateChildRepository {

    private final FreightTemplateChildMapper freightTemplateChildMapper;

    /**
     * 查模板下的全部计费明细。
     *
     * @param freightTemplateId 模板主键
     * @return 子项列表
     */
    /**
     * 批量写入配送子模板。
     *
     * @param children 子模板列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<FreightTemplateChild> children) {
        if (children == null || children.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (FreightTemplateChild child : children) {
            inserted += freightTemplateChildMapper.insert(child);
        }
        return inserted == children.size();
    }

    public List<FreightTemplateChild> listByTemplateId(String freightTemplateId) {
        return freightTemplateChildMapper.selectList(new LambdaQueryWrapper<FreightTemplateChild>()
                .eq(FreightTemplateChild::getFreightTemplateId, freightTemplateId));
    }

    /**
     * 删除模板下的全部计费明细。
     *
     * @param freightTemplateId 模板主键
     * @return 影响行数
     */
    public int deleteByTemplateId(String freightTemplateId) {
        return freightTemplateChildMapper.delete(new LambdaQueryWrapper<FreightTemplateChild>()
                .eq(FreightTemplateChild::getFreightTemplateId, freightTemplateId));
    }
}
