package cn.breeze.modules.member.repository;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.member.entity.dos.MemberPointsHistory;
import cn.breeze.modules.member.mapper.MemberPointsHistoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 客户积分历史数据访问。
 *
 * <p>两个分页查询的差别只有「是否按会员名过滤」与排序：
 * 后台列表可按会员/会员名筛，买家端只看自己（固定按创建时间倒序）。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class MemberPointsHistoryRepository {

    private final MemberPointsHistoryMapper memberPointsHistoryMapper;

    /**
     * 后台积分历史分页（可按会员 ID / 会员名筛选）。
     *
     * @param page       分页参数
     * @param memberId   会员 ID，为空表示不限
     * @param memberName 会员名（模糊），为空表示不限
     * @return 分页结果
     */
    public IPage<MemberPointsHistory> pageForManager(
            IPage<MemberPointsHistory> page, String memberId, String memberName) {
        LambdaQueryWrapper<MemberPointsHistory> wrapper = new LambdaQueryWrapper<MemberPointsHistory>()
                .eq(Strings.isNotEmpty(memberId), MemberPointsHistory::getMemberId, memberId)
                .like(Strings.isNotEmpty(memberName), MemberPointsHistory::getMemberName, memberName);
        return memberPointsHistoryMapper.selectPage(page, wrapper);
    }

    /**
     * 买家端积分历史分页（只看自己，按创建时间倒序）。
     *
     * @param page     分页参数
     * @param memberId 会员 ID
     * @return 分页结果
     */
    public IPage<MemberPointsHistory> pageByMemberId(IPage<MemberPointsHistory> page, String memberId) {
        return memberPointsHistoryMapper.selectPage(
                page,
                new LambdaQueryWrapper<MemberPointsHistory>()
                        .eq(MemberPointsHistory::getMemberId, memberId)
                        .orderByDesc(MemberPointsHistory::getCreateTime));
    }

    /**
     * 新增积分历史。
     *
     * @param history 历史记录
     * @return 是否成功
     */
    public boolean insert(MemberPointsHistory history) {
        return memberPointsHistoryMapper.insert(history) > 0;
    }
}
