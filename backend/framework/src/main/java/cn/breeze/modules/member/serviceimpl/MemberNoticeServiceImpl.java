package cn.breeze.modules.member.serviceimpl;

import cn.breeze.modules.member.entity.dos.MemberNotice;
import cn.breeze.modules.member.service.MemberNoticeService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 客户站内信业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
@Service
@lombok.RequiredArgsConstructor
public class MemberNoticeServiceImpl implements MemberNoticeService {

    private final cn.breeze.modules.member.repository.MemberNoticeRepository memberNoticeRepository;

    @Override
    public MemberNotice getById(String id) {
        return memberNoticeRepository.findById(id).orElse(null);
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<MemberNotice> page(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberNotice> page) {
        return memberNoticeRepository.page(page);
    }

    @Override
    public boolean saveBatch(List<MemberNotice> notices) {
        return memberNoticeRepository.saveBatch(notices);
    }

    @Override
    public boolean removeByIds(List<String> ids) {
        return memberNoticeRepository.deleteByIds(ids) > 0;
    }

    @Override
    public boolean read(List<String> ids) {
        return memberNoticeRepository.markReadByIds(ids);
    }

    @Override
    public boolean readAll(String memberId) {
        return memberNoticeRepository.markAllRead(memberId);
    }

    @Override
    public boolean removeAll(String memberId) {
        return memberNoticeRepository.deleteByMemberId(memberId);
    }
}
