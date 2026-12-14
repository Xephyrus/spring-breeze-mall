package cn.breeze.modules.permission.service;

import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.permission.entity.dos.Department;
import cn.breeze.modules.permission.entity.vo.DepartmentVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.List;

/**
 * 部门业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:43 下午
 */
public interface DepartmentService {

    /**
     * 查询全部部门。
     *
     * @return 部门列表
     */
    List<Department> list();

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 部门，不存在时返回 null
     */
    Department getById(String id);

    /**
     * 新增部门。
     *
     * @param department 部门
     * @return 是否成功
     */
    boolean save(Department department);

    /**
     * 按主键更新。
     *
     * @param department 部门
     * @return 是否成功
     */
    boolean updateById(Department department);

    /**
     * 获取部门树
     *
     * @param initWrapper
     * @return
     */
    List<DepartmentVO> tree(QueryWrapper<Department> initWrapper);

    /**
     * 获取部门树（由 service 内部构造查询条件）
     *
     * @param entity 查询参数
     * @param searchVO 查询条件
     * @return 树结构结果
     */
    List<DepartmentVO> tree(Department entity, SearchVO searchVO);

    /**
     * 删除部门
     *
     * @param ids
     */
    void deleteByIds(List<String> ids);
}
