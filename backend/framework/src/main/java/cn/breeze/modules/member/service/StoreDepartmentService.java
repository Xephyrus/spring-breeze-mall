package cn.breeze.modules.member.service;

import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.member.entity.dos.StoreDepartment;
import cn.breeze.modules.member.entity.vo.StoreDepartmentVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.List;

/**
 * 店铺部门业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:43 下午
 */
public interface StoreDepartmentService {

    /**
     * 按主键查询部门。
     *
     * @param id 主键
     * @return 部门，不存在时返回 null
     */
    StoreDepartment getById(String id);

    /**
     * 新增部门。
     *
     * @param storeDepartment 部门
     * @return 是否成功
     */
    boolean save(StoreDepartment storeDepartment);

    /**
     * 获取部门树
     *
     * @param initWrapper
     * @return
     */
    List<StoreDepartmentVO> tree(QueryWrapper<StoreDepartment> initWrapper);

    /**
     * 获取店铺部门树（由 service 内部构造查询条件）
     *
     * @param entity 查询参数
     * @param searchVO 查询条件
     * @return 树结构结果
     */
    List<StoreDepartmentVO> tree(StoreDepartment entity, SearchVO searchVO);

    /**
     * 删除部门
     *
     * @param ids
     */
    void deleteByIds(List<String> ids);

    /**
     * 更新店铺部门
     *
     * @param storeDepartment 店铺部门
     * @return
     */
    Boolean update(StoreDepartment storeDepartment);
}
