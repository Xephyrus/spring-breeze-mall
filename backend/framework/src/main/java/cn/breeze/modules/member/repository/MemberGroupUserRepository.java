package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberGroupUser;
import cn.breeze.modules.member.mapper.MemberGroupUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * MemberGroupUser 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberGroupUserRepository {

    private final MemberGroupUserMapper memberGroupUserMapper;

    /**
     * 按会员集合查已存在的分组关联（批量加组时排重）。
     *
     * @param memberIds 会员主键集合
     * @return 关联列表
     */
    public List<MemberGroupUser> listByMemberIds(Collection<String> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }
        return memberGroupUserMapper.selectList(
                new LambdaQueryWrapper<MemberGroupUser>().in(MemberGroupUser::getMemberId, memberIds));
    }

    /**
     * 清空某会员的全部分组关联。
     *
     * @param memberId 会员主键
     * @return 影响行数
     */
    public int deleteByMemberId(String memberId) {
        return memberGroupUserMapper.delete(
                new LambdaQueryWrapper<MemberGroupUser>().eq(MemberGroupUser::getMemberId, memberId));
    }

    /**
     * 批量清空会员的分组关联。
     *
     * @param memberIds 会员主键集合
     * @return 影响行数
     */
    public int deleteByMemberIds(Collection<String> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return 0;
        }
        return memberGroupUserMapper.delete(
                new LambdaQueryWrapper<MemberGroupUser>().in(MemberGroupUser::getMemberId, memberIds));
    }

    /**
     * 统计分组下会员数。
     *
     * @param groupId 分组主键
     * @return 会员数
     */
    public long countByGroupId(String groupId) {
        return memberGroupUserMapper.selectCount(
                new LambdaQueryWrapper<MemberGroupUser>().eq(MemberGroupUser::getGroupId, groupId));
    }

    /**
     * 按分组分页查关联。
     *
     * @param page    分页参数
     * @param groupId 分组主键
     * @return 分页结果
     */
    public IPage<MemberGroupUser> pageByGroupId(IPage<MemberGroupUser> page, String groupId) {
        return memberGroupUserMapper.selectPage(
                page, new LambdaQueryWrapper<MemberGroupUser>().eq(MemberGroupUser::getGroupId, groupId));
    }

    /**
     * 按分组 + 会员删除关联。
     *
     * @param groupId  分组主键
     * @param memberId 会员主键
     * @return 影响行数
     */
    public int deleteByGroupAndMember(String groupId, String memberId) {
        return memberGroupUserMapper.delete(new LambdaQueryWrapper<MemberGroupUser>()
                .eq(MemberGroupUser::getGroupId, groupId)
                .eq(MemberGroupUser::getMemberId, memberId));
    }

    /**
     * 查分组下的会员 ID（只取 member_id 列）。
     *
     * @param groupId 分组 ID
     * @return 会员 ID 列表
     */
    public java.util.List<String> listMemberIdsByGroup(String groupId) {
        return memberGroupUserMapper
                .selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MemberGroupUser>()
                        .select(MemberGroupUser::getMemberId)
                        .eq(MemberGroupUser::getGroupId, groupId)
                        .eq(MemberGroupUser::getDeleteFlag, false))
                .stream()
                .map(MemberGroupUser::getMemberId)
                .toList();
    }

    /**
     * 批量保存会员-分组关联。
     *
     * @param list 关联列表
     * @return 是否全部成功
     */
    public boolean saveBatch(java.util.List<MemberGroupUser> list) {
        if (list == null || list.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (MemberGroupUser item : list) {
            inserted += memberGroupUserMapper.insert(item);
        }
        return inserted == list.size();
    }
}
