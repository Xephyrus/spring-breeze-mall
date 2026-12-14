package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberShareLog;
import cn.breeze.modules.member.entity.vo.MemberShareLogVO;
import cn.breeze.modules.member.mapper.MemberShareLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员分享记录数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class MemberShareLogRepository {

    private final MemberShareLogMapper memberShareLogMapper;

    /**
     * 新增分享记录。
     *
     * @param shareLog 记录
     * @return 是否成功
     */
    public boolean insert(MemberShareLog shareLog) {
        return memberShareLogMapper.insert(shareLog) > 0;
    }

    /**
     * 分享记录分页（联表会员；可按会员、时间区间筛选）。
     *
     * @param page     分页参数
     * @param memberId 会员 ID；传空串表示「不可能命中的会员」，用于无匹配时返回空结果
     * @param start    起始时间，可为空
     * @param end      结束时间，可为空
     * @return 分页结果
     */
    public IPage<MemberShareLogVO> pageWithMember(IPage<MemberShareLogVO> page, String memberId, Date start, Date end) {
        QueryWrapper<MemberShareLog> wrapper = new QueryWrapper<>();
        if (memberId != null) {
            wrapper.eq("sl.member_id", memberId);
        }
        wrapper.ge(start != null, "sl.create_time", start);
        wrapper.le(end != null, "sl.create_time", end);
        wrapper.orderByDesc("sl.create_time");
        return memberShareLogMapper.pageWithMember(page, wrapper);
    }
}
