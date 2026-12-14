package cn.breeze.modules.member.serviceimpl;

import cn.breeze.modules.member.entity.dos.MemberNoticeLog;
import cn.breeze.modules.member.repository.MemberNoticeLogRepository;
import cn.breeze.modules.member.service.MemberNoticeLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 客户消息业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：通用 CRUD 由 {@link MemberNoticeLogRepository} 收口，
 * 业务层只转调意图明确的方法。
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
@Service
@RequiredArgsConstructor
public class MemberNoticeLogServiceImpl implements MemberNoticeLogService {

    private final MemberNoticeLogRepository memberNoticeLogRepository;

    @Override
    public MemberNoticeLog getById(String id) {
        return memberNoticeLogRepository.findById(id).orElse(null);
    }

    @Override
    public List<MemberNoticeLog> list() {
        return memberNoticeLogRepository.listAll();
    }

    @Override
    public IPage<MemberNoticeLog> page(IPage<MemberNoticeLog> page) {
        return memberNoticeLogRepository.page(page);
    }

    @Override
    public boolean saveOrUpdate(MemberNoticeLog memberNoticeLog) {
        return memberNoticeLogRepository.saveOrUpdate(memberNoticeLog);
    }

    @Override
    public boolean removeByIds(Collection<String> ids) {
        return memberNoticeLogRepository.deleteByIds(ids) > 0;
    }
}
