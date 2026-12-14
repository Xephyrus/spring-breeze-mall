package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberNotice;
import cn.breeze.modules.member.mapper.MemberNoticeMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 客户站内信数据访问。
 *
 * <p>「已读」的两个操作都是**批量条件更新**：按 id 集合或按会员把 `is_read` 置 true，
 * 不去逐条读出来改，避免站内信多时产生 N 次更新。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class MemberNoticeRepository {

    private final MemberNoticeMapper memberNoticeMapper;

    /**
     * 批量标记已读。
     *
     * @param ids 站内信主键
     * @return 是否成功
     */
    public boolean markReadByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        LambdaUpdateWrapper<MemberNotice> wrapper = Wrappers.<MemberNotice>lambdaUpdate()
                .in(MemberNotice::getId, ids)
                .set(MemberNotice::getIsRead, true);
        return memberNoticeMapper.update(null, wrapper) > 0;
    }

    /**
     * 把某个会员的全部站内信标记为已读。
     *
     * @param memberId 会员 ID
     * @return 是否成功
     */
    public boolean markAllRead(String memberId) {
        LambdaUpdateWrapper<MemberNotice> wrapper = Wrappers.<MemberNotice>lambdaUpdate()
                .eq(MemberNotice::getMemberId, memberId)
                .set(MemberNotice::getIsRead, true);
        return memberNoticeMapper.update(null, wrapper) > 0;
    }

    /**
     * 清空某个会员的站内信。
     *
     * @param memberId 会员 ID
     * @return 是否成功
     */
    public boolean deleteByMemberId(String memberId) {
        return memberNoticeMapper.delete(Wrappers.<MemberNotice>lambdaQuery().eq(MemberNotice::getMemberId, memberId))
                > 0;
    }

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 站内信（不存在时为空）
     */
    public Optional<MemberNotice> findById(String id) {
        return Optional.ofNullable(memberNoticeMapper.selectById(id));
    }

    /**
     * 分页查询。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public IPage<MemberNotice> page(IPage<MemberNotice> page) {
        return memberNoticeMapper.selectPage(page, null);
    }

    /**
     * 批量新增。
     *
     * @param notices 站内信列表
     * @return 是否全部成功
     */
    public boolean saveBatch(List<MemberNotice> notices) {
        if (notices == null || notices.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (MemberNotice notice : notices) {
            inserted += memberNoticeMapper.insert(notice);
        }
        return inserted == notices.size();
    }

    /**
     * 按主键集合批量删除。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return memberNoticeMapper.deleteByIds(ids);
    }
}
