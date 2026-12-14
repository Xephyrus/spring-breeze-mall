package cn.breeze.modules.message.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.message.entity.dos.MemberMessage;
import cn.breeze.modules.message.entity.vos.MemberMessageQueryVO;
import cn.breeze.modules.message.repository.MemberMessageRepository;
import cn.breeze.modules.message.service.MemberMessageService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 客户接收消息业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：分页、状态修改、批量保存都由 {@link MemberMessageRepository} 收口；
 * 归属校验留在业务层（客户只能操作自己的消息）。
 *
 * @author Chopper
 * @since 2020/11/17 3:48 下午
 */
@Service
@RequiredArgsConstructor
public class MemberMessageServiceImpl implements MemberMessageService {

    private final MemberMessageRepository memberMessageRepository;

    @Override
    public IPage<MemberMessage> getPage(MemberMessageQueryVO memberMessageQueryVO, PageVO pageVO) {
        return memberMessageRepository.pageQuery(PageUtil.initPage(pageVO), memberMessageQueryVO);
    }

    @Override
    public MemberMessage getById(String id) {
        return memberMessageRepository.findById(id).orElse(null);
    }

    @Override
    public Boolean editStatus(String status, String messageId) {
        MemberMessage memberMessage =
                memberMessageRepository.findById(messageId).orElse(null);
        if (memberMessage == null) {
            return false;
        }
        assertOwned(memberMessage);
        memberMessage.setStatus(status);
        return memberMessageRepository.updateById(memberMessage);
    }

    @Override
    public Boolean deleteMessage(String messageId) {
        MemberMessage memberMessage =
                memberMessageRepository.findById(messageId).orElse(null);
        if (memberMessage == null) {
            return false;
        }
        assertOwned(memberMessage);
        return memberMessageRepository.deleteById(memberMessage.getId());
    }

    @Override
    public boolean save(List<MemberMessage> messages) {
        return memberMessageRepository.saveBatch(messages);
    }

    @Override
    public boolean save(MemberMessage message) {
        return memberMessageRepository.saveBatch(List.of(message));
    }

    /**
     * 客户身份下只能操作自己的消息；平台端不限制。
     *
     * @param memberMessage 待操作的消息
     */
    private void assertOwned(MemberMessage memberMessage) {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser != null
                && UserEnums.MEMBER.equals(currentUser.getRole())
                && !currentUser.getId().equals(memberMessage.getMemberId())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
    }
}
