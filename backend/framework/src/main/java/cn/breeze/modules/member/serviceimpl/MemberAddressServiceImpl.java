package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.sensitive.SensitiveWordsHelper;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.MemberAddress;
import cn.breeze.modules.member.entity.enums.ExperienceRuleEnum;
import cn.breeze.modules.member.repository.MemberAddressRepository;
import cn.breeze.modules.member.service.MemberAddressService;
import cn.breeze.modules.member.service.MemberExperienceService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 收货地址业务层实现
 *
 * @author Chopper
 * @since 2020/11/18 9:44 上午
 */
@Service
@RequiredArgsConstructor
public class MemberAddressServiceImpl implements MemberAddressService {

    private final MemberExperienceService memberExperienceService;

    private final MemberAddressRepository memberAddressRepository;

    @Override
    public MemberAddress getById(String id) {
        return memberAddressRepository.findById(id).orElse(null);
    }

    @Override
    public IPage<MemberAddress> getAddressByMember(PageVO page, String memberId) {
        return memberAddressRepository.pageByMember(PageUtil.initPage(page), memberId);
    }

    @Override
    public MemberAddress getMemberAddress(String id) {
        AuthUser authUser = UserContext.getCurrentUser();
        if (Boolean.TRUE.equals(authUser.getIsSuper()) || UserEnums.MANAGER.equals(authUser.getRole())) {
            return memberAddressRepository.findById(id).orElse(null);
        } else {
            return memberAddressRepository
                    .findByIdAndMember(
                            id,
                            Objects.requireNonNull(UserContext.getCurrentUser()).getId())
                    .orElse(null);
        }
    }

    /**
     * 根据地址ID获取当前客户地址信息
     *
     * @return 当前客户的地址信息
     */
    @Override
    public MemberAddress getDefaultMemberAddress() {
        return memberAddressRepository
                .findDefaultByMember(
                        Objects.requireNonNull(UserContext.getCurrentUser()).getId())
                .orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberAddress saveMemberAddress(MemberAddress memberAddress) {
        // 过滤收货地址敏感词
        memberAddress.setName(SensitiveWordsHelper.filter(SensitiveFilterScene.MEMBER, memberAddress.getName()));
        memberAddress.setDetail(SensitiveWordsHelper.filter(SensitiveFilterScene.MEMBER, memberAddress.getDetail()));
        memberAddress.setAlias(SensitiveWordsHelper.filter(SensitiveFilterScene.MEMBER, memberAddress.getAlias()));
        // 判断当前地址是否为默认地址，如果为默认需要将其他的地址修改为非默认
        removeDefaultAddress(memberAddress);
        // 添加客户地址
        memberAddressRepository.insert(memberAddress);
        memberExperienceService.grantExperience(
                memberAddress.getMemberId(), ExperienceRuleEnum.ADD_ADDRESS, memberAddress.getId(), "添加收货地址赠送经验值");

        return memberAddress;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberAddress updateMemberAddress(MemberAddress memberAddress) {
        // 过滤收货地址敏感词
        memberAddress.setName(SensitiveWordsHelper.filter(SensitiveFilterScene.MEMBER, memberAddress.getName()));
        memberAddress.setDetail(SensitiveWordsHelper.filter(SensitiveFilterScene.MEMBER, memberAddress.getDetail()));
        memberAddress.setAlias(SensitiveWordsHelper.filter(SensitiveFilterScene.MEMBER, memberAddress.getAlias()));
        MemberAddress originalMemberAddress = this.getMemberAddress(memberAddress.getId());
        if (originalMemberAddress != null) {
            if (memberAddress.getIsDefault() == null) {
                memberAddress.setIsDefault(false);
            }
            // 判断当前地址是否为默认地址，如果为默认需要将其他的地址修改为非默认
            removeDefaultAddress(memberAddress);
            // 有主键即更新，否则新增（等价于原 saveOrUpdate 语义）
            if (memberAddress.getId() == null) {
                memberAddressRepository.insert(memberAddress);
            } else {
                memberAddressRepository.updateById(memberAddress);
            }
        }

        return memberAddress;
    }

    @Override
    public boolean removeMemberAddress(String id) {
        return memberAddressRepository.deleteById(id) > 0;
    }

    /**
     * 修改客户默认收件地址
     *
     * @param memberAddress 收件地址
     */
    private void removeDefaultAddress(MemberAddress memberAddress) {
        // 如果不是默认地址不需要处理
        if (Boolean.TRUE.equals(memberAddress.getIsDefault())) {
            // 将客户的地址修改为非默认地址
            memberAddressRepository.clearDefaultForMember(memberAddress.getMemberId());
        }
    }
}
