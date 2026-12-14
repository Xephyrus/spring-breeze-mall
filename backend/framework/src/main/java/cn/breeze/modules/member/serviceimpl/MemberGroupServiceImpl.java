package cn.breeze.modules.member.serviceimpl;

import cn.breeze.modules.member.entity.dos.MemberGroup;
import cn.breeze.modules.member.repository.MemberGroupRepository;
import cn.breeze.modules.member.service.MemberGroupService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 会员分组业务层实现。
 *
 * <p>原来是 12 行的空类：唯一作用是给调用方提供 {@code IService} 的通用 CRUD。
 * 现在只暴露分组真正需要的 6 个方法，数据访问走 {@link MemberGroupRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Service
@RequiredArgsConstructor
public class MemberGroupServiceImpl implements MemberGroupService {

    private final MemberGroupRepository memberGroupRepository;

    @Override
    public List<MemberGroup> list() {
        return memberGroupRepository.listAll();
    }

    @Override
    public IPage<MemberGroup> page(IPage<MemberGroup> page) {
        return memberGroupRepository.page(page);
    }

    @Override
    public MemberGroup getById(String id) {
        return memberGroupRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(MemberGroup memberGroup) {
        return memberGroupRepository.insert(memberGroup);
    }

    @Override
    public boolean updateById(MemberGroup memberGroup) {
        return memberGroupRepository.updateById(memberGroup);
    }

    @Override
    public boolean removeById(String id) {
        return memberGroupRepository.deleteById(id);
    }
}
