package cn.breeze.modules.member.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.Clerk;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.StoreClerkRole;
import cn.breeze.modules.member.entity.dos.StoreRole;
import cn.breeze.modules.member.entity.dto.ClerkAddDTO;
import cn.breeze.modules.member.entity.dto.ClerkEditDTO;
import cn.breeze.modules.member.entity.dto.ClerkQueryDTO;
import cn.breeze.modules.member.entity.vo.ClerkVO;
import cn.breeze.modules.member.repository.ClerkRepository;
import cn.breeze.modules.member.repository.StoreClerkRoleRepository;
import cn.breeze.modules.member.repository.StoreRoleRepository;
import cn.breeze.modules.member.service.*;
import cn.breeze.modules.member.support.MemberAccountSupport;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 店员业务实现
 * 部门服务不反向依赖员工服务，部门读取通过正常服务注入完成。
 * 会员查询、密码重置和开店状态维护复用独立账号组件，避免反向依赖会员业务服务。
 *
 * @author wget
 * @title: ClerkServiceImpl
 * @projectName breeze
 * @date 2021/12/28 8:13 下午
 */
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class ClerkServiceImpl implements ClerkService {

    private final StoreRoleService storeRoleService;
    private final StoreDepartmentService storeDepartmentService;
    private final MemberAccountSupport memberAccounts;
    private final StoreClerkRoleService storeClerkRoleService;
    private final Cache<Object> cache;

    private final ClerkRepository clerkRepository;

    @Override
    public Clerk getById(String id) {
        return clerkRepository.findById(id).orElse(null);
    }

    @Override
    public Clerk getByMemberId(String memberId) {
        return clerkRepository.findByMemberId(memberId).orElse(null);
    }

    @Override
    public boolean saveBatch(java.util.List<Clerk> clerks) {
        return clerkRepository.saveBatch(clerks);
    }

    private final StoreRoleRepository storeRoleRepository;

    private final StoreClerkRoleRepository storeClerkRoleRepository;

    @Override
    public IPage<ClerkVO> clerkForPageByStore(PageVO page, ClerkQueryDTO clerkQueryDTO) {
        QueryWrapper<ClerkVO> clerkVOQueryWrapper = new QueryWrapper<>();
        clerkVOQueryWrapper.eq("breeze_clerk.store_id", clerkQueryDTO.getStoreId());
        clerkVOQueryWrapper.eq(
                StringUtils.isNotEmpty(clerkQueryDTO.getDepartmentId()),
                "breeze_clerk.department_id",
                clerkQueryDTO.getDepartmentId());
        clerkVOQueryWrapper.like(
                StringUtils.isNotEmpty(clerkQueryDTO.getClerkName()),
                "breeze_clerk.clerk_name",
                clerkQueryDTO.getClerkName());
        clerkVOQueryWrapper.like(
                StringUtils.isNotEmpty(clerkQueryDTO.getMobile()), "m.mobile", clerkQueryDTO.getMobile());

        return clerkRepository.pageClerkVO(PageUtil.initPage(page), clerkVOQueryWrapper);
    }

    @Override
    public IPage<ClerkVO> clerkForPage(PageVO page, ClerkQueryDTO clerkQueryDTO) {

        QueryWrapper<ClerkVO> clerkVOQueryWrapper = new QueryWrapper<>();
        clerkVOQueryWrapper.eq(
                "breeze_clerk.store_id", UserContext.getCurrentUser().getStoreId());
        clerkVOQueryWrapper.eq(
                StringUtils.isNotEmpty(clerkQueryDTO.getDepartmentId()),
                "breeze_clerk.department_id",
                clerkQueryDTO.getDepartmentId());
        clerkVOQueryWrapper.like(
                StringUtils.isNotEmpty(clerkQueryDTO.getClerkName()),
                "breeze_clerk.clerk_name",
                clerkQueryDTO.getClerkName());
        clerkVOQueryWrapper.like(
                StringUtils.isNotEmpty(clerkQueryDTO.getMobile()), "m.mobile", clerkQueryDTO.getMobile());

        return clerkRepository.pageClerkVO(PageUtil.initPage(page), clerkVOQueryWrapper);

        /*Page<Clerk> clerkPage = page(initPage, initWrapper);
        if (clerkPage.getRecords().size() > 0) {
            List<StoreRole> roles = storeRoleService.list(new QueryWrapper<StoreRole>()                    .eq("store_id", UserContext.getCurrentUser().getStoreId()));

            List<StoreDepartment> departments = storeDepartmentService.list(new QueryWrapper<StoreDepartment>()
                    .eq("store_id", UserContext.getCurrentUser().getStoreId()));

            List<String> memberIds = new ArrayList<>();
            clerkPage.getRecords().forEach(clerk -> {
                memberIds.add(clerk.getMemberId());
            });
            List<Member> members = memberService.list(new QueryWrapper<Member>().in("id", memberIds));

            List<ClerkVO> result = new ArrayList<>();

            clerkPage.getRecords().forEach(clerk -> {
                ClerkVO clerkVO = new ClerkVO(clerk);
                if (!Strings.isEmpty(clerk.getDepartmentId())) {
                    try {
                        clerkVO.setDepartmentTitle(
                                departments.stream().filter
                                        (department -> department.getId().equals(clerk.getDepartmentId()))
                                        .collect(Collectors.toList())
                                        .get(0)
                                        .getTitle()
                        );
                    } catch (Exception e) {
                        log.error("填充部门信息异常", e);
                    }
                }
                clerkVO.setMobile(
                        members.stream().filter
                                (member -> member.getId().equals(clerk.getMemberId()))
                                .collect(Collectors.toList())
                                .get(0)
                                .getMobile()
                );
                if (!StringUtils.isEmpty(clerk.getRoleIds())) {
                    try {
                        List<String> memberRoles = Arrays.asList(clerk.getRoleIds().split(","));
                        clerkVO.setRoles(
                                roles.stream().filter
                                        (role -> memberRoles.contains(role.getId()))
                                        .collect(Collectors.toList())
                        );
                    } catch (Exception e) {
                        log.error("填充部门信息异常", e);
                    }
                }
                result.add(clerkVO);
            });
            Page<ClerkVO> pageResult = new Page(clerkPage.getCurrent(), clerkPage.getSize(), clerkPage.getTotal());
            pageResult.setRecords(result);
            return pageResult;
        }
        return new Page<ClerkVO>();*/
    }

    @Override
    public ClerkVO get(String id) {
        Clerk clerk = clerkRepository.findById(id).orElse(null);
        if (clerk == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser != null && UserEnums.STORE.equals(currentUser.getRole())) {
            if (!currentUser.getStoreId().equals(clerk.getStoreId())) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
        }
        ClerkVO clerkVO = new ClerkVO(clerk);
        // 手机号码
        clerkVO.setMobile(memberAccounts.getById(clerk.getMemberId()).getMobile());
        if (!Strings.isEmpty(clerk.getDepartmentId())) {
            clerkVO.setDepartmentTitle(
                    storeDepartmentService.getById(clerk.getDepartmentId()).getTitle());
        }
        if (!StringUtils.isEmpty(clerk.getRoleIds())) {
            List<String> memberRoles = Arrays.asList(clerk.getRoleIds().split(","));
            List<StoreRole> roles = storeRoleRepository.listByStoreId(
                    UserContext.getCurrentUser().getStoreId());
            clerkVO.setRoles(roles.stream()
                    .filter(role -> memberRoles.contains(role.getId()))
                    .map(MemberConvertMapper.INSTANCE::toStoreRoleVO)
                    .collect(Collectors.toList()));
        }
        return clerkVO;
    }

    @Override
    public Clerk updateClerk(ClerkEditDTO clerkEditDTO) {
        Clerk clerk = clerkRepository.findById(clerkEditDTO.getId()).orElse(null);
        if (clerk != null) {
            // 编辑店主限制
            if (Boolean.TRUE.equals(clerk.getShopkeeper())) {
                throw new ServiceException(ResultCode.CANT_EDIT_CLERK_SHOPKEEPER);
            }

            // 校验当前店员是否是当前店铺的
            if (!clerk.getStoreId().equals(UserContext.getCurrentUser().getStoreId())) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
            if (Boolean.TRUE.equals(clerkEditDTO.getIsSuper())) {
                clerk.setRoleIds("");
            } else {
                // 角色赋值
                if (!clerkEditDTO.getRoles().isEmpty()) {
                    clerk.setRoleIds(Strings.join(",", clerkEditDTO.getRoles()));
                    // 添加店员用户角色
                    List<StoreClerkRole> storeClerkRoleList = new ArrayList<>();

                    clerkEditDTO
                            .getRoles()
                            .forEach(a -> storeClerkRoleList.add(StoreClerkRole.builder()
                                    .clerkId(clerk.getId())
                                    .roleId(a)
                                    .build()));

                    storeClerkRoleService.saveBatch(storeClerkRoleList);
                } else {
                    clerk.setRoleIds("");
                    storeClerkRoleRepository.deleteByClerkId(clerk.getId());
                }
            }

            // 部门校验
            if (Strings.isNotEmpty(clerkEditDTO.getDepartmentId())) {
                if (storeDepartmentService.getById(clerkEditDTO.getDepartmentId()) != null) {
                    clerk.setDepartmentId(clerkEditDTO.getDepartmentId());
                } else {
                    throw new ServiceException(ResultCode.PERMISSION_NOT_FOUND_ERROR);
                }
            } else {
                clerk.setDepartmentId("");
            }

            cache.vagueDel(CachePrefix.PERMISSION_LIST.getPrefix(UserEnums.STORE) + clerk.getMemberId());
            cache.vagueDel(CachePrefix.STORE_USER_MENU.getPrefix() + clerk.getMemberId());
            clerk.setIsSuper(clerkEditDTO.getIsSuper());
            clerkRepository.updateById(clerk);
            return clerk;
        }
        throw new ServiceException(ResultCode.CLERK_NOT_FOUND_ERROR);
    }

    @Override
    public Clerk saveClerk(ClerkAddDTO clerkAddDTO) {
        Clerk clerk = new Clerk(clerkAddDTO);
        clerk.setShopkeeper(clerkAddDTO.getShopkeeper());
        clerk.setIsSuper(clerkAddDTO.getIsSuper());
        // 校验此客户是否已经是店员
        Clerk temp = this.getClerkByMemberId(clerkAddDTO.getMemberId());

        // 店员信息不为空
        if (temp != null && !temp.getStoreId().equals(clerkAddDTO.getStoreId())) {
            throw new ServiceException(ResultCode.CLERK_USER_ERROR);
        }
        if (temp != null) {
            throw new ServiceException(ResultCode.CLERK_ALREADY_EXIT_ERROR);
        }
        // 部门校验
        if (Strings.isNotEmpty(clerkAddDTO.getDepartmentId())
                && storeDepartmentService.getById(clerkAddDTO.getDepartmentId()) == null) {
            throw new ServiceException(ResultCode.PERMISSION_NOT_FOUND_ERROR);
        }
        // 角色校验
        if (clerkAddDTO.getRoles() != null && !clerkAddDTO.getRoles().isEmpty()) {
            List<StoreRole> storeRoles = storeRoleService.list(clerkAddDTO.getRoles());
            if (storeRoles.size() != clerkAddDTO.getRoles().size()) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
        }

        clerkRepository.insert(clerk);

        // 判断用户角色权限不为超级客户且权限路径不为空
        if (Boolean.FALSE.equals(clerkAddDTO.getIsSuper()) && clerkAddDTO.getRoles() != null) {
            // 添加店员用户角色
            List<StoreClerkRole> storeClerkRoleList = new ArrayList<>();

            clerkAddDTO
                    .getRoles()
                    .forEach(a -> storeClerkRoleList.add(StoreClerkRole.builder()
                            .clerkId(clerk.getId())
                            .roleId(a)
                            .build()));

            storeClerkRoleService.saveBatch(storeClerkRoleList);
        }

        return clerk;
    }

    @Override
    public Clerk getClerkByMemberId(String memberId) {
        return clerkRepository.findByMemberId(memberId).orElse(null);
    }

    @Override
    public void resetPassword(List<String> ids) {
        List<Clerk> clerks = clerkRepository.listByIdsAndStore(
                ids, UserContext.getCurrentUser().getStoreId());
        // 校验要重置的店员是否是当前店铺的店员
        if (clerks.size() != ids.size()) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        // 店员密码就是客户密码所以要组织客户修改密码参数信息
        List<String> memberIds = new ArrayList<>();
        clerks.forEach(clerk -> {
            // 如果是店主无法重置密码
            if (Boolean.TRUE.equals(clerk.getShopkeeper())) {
                throw new ServiceException(ResultCode.CLERK_SUPPER);
            }
            memberIds.add(clerk.getMemberId());
        });
        memberAccounts.resetPassword(memberIds);
    }

    @Override
    public void deleteClerk(List<String> ids) {
        List<Clerk> clerks = clerkRepository.listByIdsAndStore(
                ids, UserContext.getCurrentUser().getStoreId());
        if (!clerks.isEmpty()) {
            // 校验要重置的店员是否是当前店铺的店员
            if (clerks.size() != ids.size()) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
            // 删除店员
            clerkRepository.deleteByIds(ids);
            // 更改客户为为拥有店铺
            List<String> memberIds = new ArrayList<>();
            clerks.forEach(clerk -> {
                // 无法删除当前登录的店员
                if (UserContext.getCurrentUser().getClerkId().equals(clerk.getId())) {
                    throw new ServiceException(ResultCode.CLERK_CURRENT_SUPPER);
                }
                // 无法删除店主
                if (Boolean.TRUE.equals(clerk.getShopkeeper())) {
                    throw new ServiceException(ResultCode.CLERK_SUPPER);
                }
                memberIds.add(clerk.getMemberId());
            });
            memberAccounts.updateHaveShop(false, null, memberIds);
        }
    }

    @Override
    public Member checkClerk(String mobile) {
        // 校验是否已经是客户
        Member member = memberAccounts.findByMobile(mobile);
        if (member != null) {
            // 校验要添加的客户是否已经是店主
            if (Boolean.TRUE.equals(member.getHaveStore())) {
                throw new ServiceException(ResultCode.STORE_APPLY_DOUBLE_ERROR);
            }
            // 校验客户的有效性
            if (Boolean.FALSE.equals(member.getDisabled())) {
                throw new ServiceException(ResultCode.USER_STATUS_ERROR);
            }
            // 校验此客户是否已经是店员
            Clerk clerk = this.getClerkByMemberId(member.getId());
            if (clerk != null
                    && !clerk.getStoreId().equals(UserContext.getCurrentUser().getStoreId())) {
                throw new ServiceException(ResultCode.CLERK_USER_ERROR);
            }
            if (clerk != null
                    && clerk.getStoreId().equals(UserContext.getCurrentUser().getStoreId())) {
                throw new ServiceException(ResultCode.CLERK_ALREADY_EXIT_ERROR);
            }
            return member;
        }
        return new Member();
    }

    @Override
    public void disable(String id, Boolean status) {
        Clerk clerk = clerkRepository.findById(id).orElse(null);
        if (clerk == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser != null && UserEnums.STORE.equals(currentUser.getRole())) {
            if (!currentUser.getStoreId().equals(clerk.getStoreId())) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
        }
        // 店主无法禁用
        if (Boolean.TRUE.equals(clerk.getShopkeeper()) && Boolean.TRUE.equals(clerk.getStatus())) {
            throw new ServiceException(ResultCode.CLERK_SUPPER);
        }
        clerk.setStatus(status);
        clerkRepository.updateById(clerk);
    }
}
