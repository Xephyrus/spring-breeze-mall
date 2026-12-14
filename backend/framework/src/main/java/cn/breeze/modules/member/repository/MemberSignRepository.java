package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberSign;
import cn.breeze.modules.member.mapper.MemberSignMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员签到数据访问。
 *
 * <p>签到查询都围绕「某会员的时间窗口」，窗口由 Mapper 里的 SQL 决定：
 * 今天、今天之前、本月。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class MemberSignRepository {

    private final MemberSignMapper memberSignMapper;

    /**
     * 查某会员今天的签到记录。
     *
     * @param memberId 会员 ID
     * @return 签到记录列表（有记录即已签到）
     */
    public List<MemberSign> listToday(String memberId) {
        return memberSignMapper.getTodayMemberSign(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<MemberSign>lambdaQuery()
                        .eq(MemberSign::getMemberId, memberId));
    }

    /**
     * 查某会员今天之前的签到记录（用于连续签到天数计算）。
     *
     * @param memberId 会员 ID
     * @return 签到记录列表
     */
    public List<MemberSign> listBeforeToday(String memberId) {
        return memberSignMapper.getBeforeMemberSign(memberId);
    }

    /**
     * 查某会员本月的签到记录。
     *
     * @param memberId 会员 ID
     * @param month    月份（yyyy-MM）
     * @return 签到记录列表
     */
    public List<MemberSign> listByMonth(String memberId, String month) {
        return memberSignMapper.getMonthMemberSign(memberId, month);
    }

    /**
     * 新增签到记录。
     *
     * @param memberSign 签到记录
     * @return 是否成功
     */
    public boolean insert(MemberSign memberSign) {
        return memberSignMapper.insert(memberSign) > 0;
    }
}
