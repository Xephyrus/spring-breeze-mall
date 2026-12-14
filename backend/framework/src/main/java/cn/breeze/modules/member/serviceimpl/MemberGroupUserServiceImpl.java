package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.MemberGroupUser;
import cn.breeze.modules.member.repository.MemberGroupUserRepository;
import cn.breeze.modules.member.service.MemberGroupUserService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberGroupUserServiceImpl implements MemberGroupUserService {

    private final MemberGroupUserRepository memberGroupUserRepository;

    @Override
    public List<String> listMemberIdsByGroup(String groupId) {
        return memberGroupUserRepository.listMemberIdsByGroup(groupId);
    }

    @Override
    public List<MemberGroupUser> listByMemberIds(java.util.Collection<String> memberIds) {
        return memberGroupUserRepository.listByMemberIds(memberIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateGroupUsers(String groupId, List<String> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return true;
        }
        List<MemberGroupUser> exists = memberGroupUserRepository.listByMemberIds(memberIds);
        List<String> existingMemberIds = new ArrayList<>();
        for (MemberGroupUser e : exists) {
            existingMemberIds.add(e.getMemberId());
        }
        List<MemberGroupUser> toAdd = new ArrayList<>();
        for (String memberId : memberIds) {
            if (existingMemberIds.contains(memberId)) {
                continue;
            }
            MemberGroupUser rel = new MemberGroupUser();
            rel.setGroupId(groupId);
            rel.setMemberId(memberId);
            toAdd.add(rel);
        }
        if (toAdd.isEmpty()) {
            return true;
        }
        return memberGroupUserRepository.saveBatch(toAdd);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserGroups(String memberId, List<String> groupIds) {
        memberGroupUserRepository.deleteByMemberId(memberId);
        if (groupIds == null || groupIds.isEmpty()) {
            return true;
        }
        List<MemberGroupUser> list = new ArrayList<>();
        for (String groupId : groupIds) {
            MemberGroupUser rel = new MemberGroupUser();
            rel.setGroupId(groupId);
            rel.setMemberId(memberId);
            list.add(rel);
        }
        return memberGroupUserRepository.saveBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUsersGroups(List<String> memberIds, List<String> groupIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return true;
        }
        // 一次删除、一次插入：整批客户在一个事务里完成，
        // 不会出现前端 N 个并发请求各开事务、互相抢行锁的死锁。
        memberGroupUserRepository.deleteByMemberIds(memberIds);
        if (groupIds == null || groupIds.isEmpty()) {
            return true;
        }
        List<MemberGroupUser> list = new ArrayList<>();
        for (String memberId : memberIds) {
            for (String groupId : groupIds) {
                MemberGroupUser rel = new MemberGroupUser();
                rel.setGroupId(groupId);
                rel.setMemberId(memberId);
                list.add(rel);
            }
        }
        return memberGroupUserRepository.saveBatch(list);
    }

    @Override
    public long countByGroupId(String groupId) {
        return memberGroupUserRepository.countByGroupId(groupId);
    }

    @Override
    public IPage<MemberGroupUser> pageByGroupId(String groupId, PageVO pageVO) {
        return memberGroupUserRepository.pageByGroupId(PageUtil.initPage(pageVO), groupId);
    }

    @Override
    public boolean removeByGroupAndMember(String groupId, String memberId) {
        return memberGroupUserRepository.deleteByGroupAndMember(groupId, memberId) > 0;
    }
}
