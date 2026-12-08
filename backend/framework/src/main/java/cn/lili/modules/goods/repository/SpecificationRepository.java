package cn.lili.modules.goods.repository;

import cn.lili.modules.goods.entity.dos.Specification;
import cn.lili.modules.goods.mapper.SpecificationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Specification 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class SpecificationRepository {

    private final SpecificationMapper specificationMapper;

    /**
     * 规格分页：名称支持模糊匹配，按创建时间倒序。
     *
     * @param page      分页参数
     * @param namePart  名称片段，为空表示不过滤
     * @return 分页结果
     */
    public IPage<Specification> pageByName(IPage<Specification> page, String namePart) {
        LambdaQueryWrapper<Specification> wrapper = new LambdaQueryWrapper<>();
        if (namePart != null && !namePart.isBlank()) {
            wrapper.like(Specification::getSpecName, namePart);
        }
        wrapper.orderByDesc(Specification::getCreateTime);
        return specificationMapper.selectPage(page, wrapper);
    }
}
