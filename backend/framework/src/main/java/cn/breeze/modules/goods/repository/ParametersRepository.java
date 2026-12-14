package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.Parameters;
import cn.breeze.modules.goods.mapper.ParametersMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品参数数据访问。
 *
 * <p>参数按分类挂在模板下；「按主键集合取参数」用于把分类参数模板展开成商品参数。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class ParametersRepository {

    private final ParametersMapper parametersMapper;

    /**
     * 参数分页（条件由搜索 DTO 提供）。
     *
     * @param page  分页参数
     * @param probe 查询条件载体
     * @return 分页结果
     */
    public IPage<Parameters> pageMatching(
            IPage<Parameters> page, cn.breeze.modules.goods.entity.dto.GoodsParamsSearchDTO probe) {
        QueryWrapper<Parameters> wrapper = new QueryWrapper<>();
        // 搜索 DTO 的字段是 paramName（对应参数名）
        if (probe.getParamName() != null && !probe.getParamName().isEmpty()) {
            wrapper.like("name", probe.getParamName());
        }
        return parametersMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查询参数。
     *
     * @param id 主键
     * @return 参数（不存在时为空）
     */
    public Optional<Parameters> findById(String id) {
        return Optional.ofNullable(parametersMapper.selectById(id));
    }

    /**
     * 新增参数。
     *
     * @param parameters 参数
     * @return 是否成功
     */
    public boolean insert(Parameters parameters) {
        return parametersMapper.insert(parameters) > 0;
    }

    /**
     * 按主键更新参数。
     *
     * @param parameters 参数
     * @return 是否成功
     */
    public boolean updateById(Parameters parameters) {
        return parametersMapper.updateById(parameters) > 0;
    }

    /**
     * 按主键集合批量查询参数。
     *
     * @param ids 主键集合
     * @return 参数列表
     */
    public List<Parameters> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return parametersMapper.selectByIds(ids);
    }

    /**
     * 按主键删除参数。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return parametersMapper.deleteById(id) > 0;
    }
}
