package cn.breeze.modules.member.serviceimpl;

import cn.breeze.modules.member.entity.dos.StoreClerkRole;
import cn.breeze.modules.member.service.StoreClerkRoleService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户权限业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 3:52 下午
 */
@Service
@Transactional(rollbackFor = Exception.class)
@lombok.RequiredArgsConstructor
public class StoreClerkRoleServiceImpl implements StoreClerkRoleService {

    private final cn.breeze.modules.member.repository.StoreClerkRoleRepository storeClerkRoleRepository;

    @Override
    public boolean saveBatch(List<StoreClerkRole> storeClerkRoles) {
        return storeClerkRoleRepository.saveBatch(storeClerkRoles);
    }

    @Override
    public List<StoreClerkRole> listByUserId(String clerkId) {
        return storeClerkRoleRepository.listByClerkId(clerkId);
    }

    @Override
    public List<String> listId(String clerkId) {
        List<StoreClerkRole> userRoleList = this.listByUserId(clerkId);
        List<String> strings = new ArrayList<>();
        userRoleList.forEach(item -> strings.add(item.getRoleId()));
        return strings;
    }

    @Override
    public void updateClerkRole(String clerkId, List<StoreClerkRole> storeClerkRoles) {
        // 删除旧关联再写新关联（同一个事务里，避免中途失败留下空权限）
        storeClerkRoleRepository.deleteByClerkId(clerkId);
        storeClerkRoleRepository.saveBatch(storeClerkRoles);
    }
}
