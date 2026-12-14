package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberPointsHistory;
import cn.breeze.modules.member.entity.vo.MemberPointsHistoryVO;
import cn.breeze.modules.member.entity.vo.MemberPointsStatisticsVO;
import cn.breeze.modules.member.mapper.MemberMapper;
import cn.breeze.modules.member.repository.MemberPointsHistoryRepository;
import cn.breeze.modules.member.service.MemberPointsHistoryService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 客户积分历史业务层实现
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
@Service
@RequiredArgsConstructor
public class MemberPointsHistoryServiceImpl implements MemberPointsHistoryService {

    private final MemberService memberService;
    private final MemberMapper memberMapper;

    private final MemberPointsHistoryRepository memberPointsHistoryRepository;

    @Override
    public boolean save(MemberPointsHistory history) {
        return memberPointsHistoryRepository.insert(history);
    }

    @Override
    public MemberPointsHistoryVO getMemberPointsHistoryVO(String memberId) {
        // 获取客户积分历史
        Member member = memberService.getById(memberId);
        MemberPointsHistoryVO memberPointsHistoryVO = new MemberPointsHistoryVO();
        if (member != null) {
            memberPointsHistoryVO.setPoint(member.getPoint());
            memberPointsHistoryVO.setTotalPoint(member.getTotalPoint());
            return memberPointsHistoryVO;
        }
        return new MemberPointsHistoryVO();
    }

    @Override
    public IPage<MemberPointsHistory> MemberPointsHistoryList(PageVO page, String memberId, String memberName) {
        // 如果排序为空，则默认创建时间倒序
        if (Strings.isEmpty(page.getSort())) {
            page.setSort("createTime");
            page.setOrder("desc");
        }
        return memberPointsHistoryRepository.pageForManager(PageUtil.initPage(page), memberId, memberName);
    }

    @Override
    public IPage<MemberPointsHistory> pageByMemberId(String memberId, PageVO pageVO) {
        return memberPointsHistoryRepository.pageByMemberId(PageUtil.initPage(pageVO), memberId);
    }

    @Override
    public MemberPointsStatisticsVO queryMemberPointsStatistics() {
        return memberMapper.queryMemberPointsStatistics();
    }
}
