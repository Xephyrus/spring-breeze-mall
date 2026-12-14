package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberNotice;
import cn.breeze.modules.member.entity.dos.MemberNoticeSenter;
import cn.breeze.modules.member.entity.enums.SendTypeEnum;
import cn.breeze.modules.member.repository.MemberNoticeSenterRepository;
import cn.breeze.modules.member.service.MemberNoticeSenterService;
import cn.breeze.modules.member.service.MemberNoticeService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 客户消息业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
@Service
@Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
@RequiredArgsConstructor
public class MemberNoticeSenterServiceImpl implements MemberNoticeSenterService {

    /**
     * 客户
     */
    private final MemberService memberService;
    /**
     * 客户站内信
     */
    private final MemberNoticeService memberNoticeService;

    private final MemberNoticeSenterRepository memberNoticeSenterRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean customSave(MemberNoticeSenter memberNoticeSenter) {

        if (memberNoticeSenterRepository.saveOrUpdate(memberNoticeSenter)) {
            List<MemberNotice> memberNotices = new ArrayList<>();
            // 如果是选中客户发送
            if (memberNoticeSenter.getSendType().equals(SendTypeEnum.SELECT.name())) {
                // 判定消息是否有效
                if (!Strings.isEmpty(memberNoticeSenter.getMemberIds())) {
                    String[] ids = memberNoticeSenter.getMemberIds().split(",");
                    MemberNotice memberNotice;
                    for (String id : ids) {
                        memberNotice = new MemberNotice();
                        memberNotice.setIsRead(false);
                        memberNotice.setContent(memberNoticeSenter.getContent());
                        memberNotice.setMemberId(id);
                        memberNotice.setTitle(memberNoticeSenter.getTitle());
                        memberNotices.add(memberNotice);
                    }
                } else {
                    return true;
                }
            } // 否则是全部客户发送
            else {
                // 全量发送：按页读取会员，避免把整张会员表一次读进内存（会员数会持续增长）
                int pageSize = 500;
                long current = 1;
                while (true) {
                    IPage<Member> page =
                            memberService.page(new Page<>(current, pageSize), new LambdaQueryWrapper<Member>());
                    List<Member> members = page.getRecords();
                    if (members != null) {
                        for (Member member : members) {
                            MemberNotice memberNotice = new MemberNotice();
                            memberNotice.setIsRead(false);
                            memberNotice.setContent(memberNoticeSenter.getContent());
                            memberNotice.setMemberId(member.getId());
                            memberNotice.setTitle(memberNoticeSenter.getTitle());
                            memberNotices.add(memberNotice);
                        }
                    }
                    if (current >= page.getPages()) {
                        break;
                    }
                    current++;
                }
            }
            // 防止没有客户导致报错
            if (!memberNotices.isEmpty()) {
                // 批量保存
                if (memberNoticeService.saveBatch(memberNotices)) {
                    return true;
                } else {
                    throw new ServiceException(ResultCode.NOTICE_SEND_ERROR);
                }
            }
        }
        return true;
    }

    @Override
    public IPage<MemberNoticeSenter> getByPage(MemberNoticeSenter entity, SearchVO searchVO, PageVO pageVO) {
        return memberNoticeSenterRepository.pageMatching(
                PageUtil.initPage(pageVO), PageUtil.initWrapper(entity, searchVO));
    }

    @Override
    public MemberNoticeSenter getById(String id) {
        return memberNoticeSenterRepository.findById(id).orElse(null);
    }

    @Override
    public List<MemberNoticeSenter> list() {
        return memberNoticeSenterRepository.listAll();
    }

    @Override
    public boolean removeByIds(java.util.Collection<String> ids) {
        return memberNoticeSenterRepository.removeByIds(ids);
    }
}
