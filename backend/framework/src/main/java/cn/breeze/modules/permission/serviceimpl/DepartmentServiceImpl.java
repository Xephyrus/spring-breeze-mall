package cn.breeze.modules.permission.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.permission.convert.PermissionConvertMapper;
import cn.breeze.modules.permission.entity.dos.Department;
import cn.breeze.modules.permission.entity.vo.DepartmentVO;
import cn.breeze.modules.permission.mapper.AdminUserMapper;
import cn.breeze.modules.permission.repository.AdminUserRepository;
import cn.breeze.modules.permission.repository.DepartmentRepository;
import cn.breeze.modules.permission.service.DepartmentRoleService;
import cn.breeze.modules.permission.service.DepartmentService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 部门业务层实现
 * 删除前通过管理员存储检查部门占用，避免与管理员服务相互依赖。
 *
 * @author Chopper
 * @since 2020/11/17 3:47 下午
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final AdminUserMapper adminUserMapper;

    private final DepartmentRoleService departmentRoleService;

    private final DepartmentRepository departmentRepository;

    @Override
    public List<Department> list() {
        return departmentRepository.listAll();
    }

    @Override
    public Department getById(String id) {
        return departmentRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(Department department) {
        return departmentRepository.insert(department);
    }

    @Override
    public boolean updateById(Department department) {
        return departmentRepository.updateById(department);
    }

    private final AdminUserRepository adminUserRepository;

    /**
     * 部门下存在管理员时禁止删除，否则在同一事务内删除部门及部门角色关联。
     * 管理员占用查询沿用原有部门ID范围和存储层逻辑删除规则，保留角色服务的缓存失效处理。
     *
     * @param ids 待删除的部门主键列表
     * @throws ServiceException 部门下存在管理员时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIds(List<String> ids) {
        if (adminUserRepository.countByDepartmentIds(ids) > 0) {
            throw new ServiceException(ResultCode.PERMISSION_DEPARTMENT_DELETE_ERROR);
        }
        departmentRepository.deleteByIds(ids);
        departmentRoleService.deleteByDepartment(ids);
    }

    @Override
    public List<DepartmentVO> tree(QueryWrapper<Department> initWrapper) {
        try {
            List<Department> departments = departmentRepository.listByCondition(initWrapper);

            List<DepartmentVO> all = new ArrayList<>();
            departments.forEach(item -> all.add(new DepartmentVO(item)));

            List<DepartmentVO> tree = new ArrayList<>();
            all.forEach(item -> {
                if ("0".equals(item.getParentId())) {
                    initChild(item, all);
                    tree.add(item);
                }
            });

            return tree;
        } catch (Exception e) {
            log.error("部门业务错误", e);
            return null;
        }
    }

    @Override
    public List<DepartmentVO> tree(Department entity, SearchVO searchVO) {
        return tree(PageUtil.initWrapper(entity, searchVO));
    }

    /**
     * 递归初始化子树
     *
     * @param tree          树结构
     * @param departmentVOS 数据库对象集合
     */
    private void initChild(DepartmentVO tree, List<DepartmentVO> departmentVOS) {
        departmentVOS.stream()
                .filter(item -> (item.getParentId().equals(tree.getId())))
                .forEach(child -> {
                    DepartmentVO childTree = new DepartmentVO(PermissionConvertMapper.INSTANCE.toDepartment(child));
                    initChild(childTree, departmentVOS);
                    tree.getChildren().add(childTree);
                });
    }
}
