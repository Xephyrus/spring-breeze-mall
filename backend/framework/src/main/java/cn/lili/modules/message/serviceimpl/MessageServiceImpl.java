package cn.lili.modules.message.serviceimpl;

import cn.lili.common.properties.RocketmqCustomProperties;
import cn.lili.common.vo.PageVO;
import cn.lili.message.LiliMessageTemplate;
import cn.lili.message.MessageSendCallbackBuilder;
import cn.lili.modules.message.entity.dos.Message;
import cn.lili.modules.message.entity.vos.MessageVO;
import cn.lili.modules.message.repository.MessageRepository;
import cn.lili.modules.message.service.MessageService;
import cn.lili.mybatis.util.PageUtil;
import cn.lili.rocketmq.tags.OtherTagsEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理端发送消息内容业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：读写由 {@link MessageRepository} 收口。
 *
 * @author Chopper
 * @since 2020/11/17 3:48 下午
 */
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final LiliMessageTemplate liliMessageTemplate;
    private final RocketmqCustomProperties rocketmqCustomProperties;
    private final MessageRepository messageRepository;

    @Override
    public IPage<Message> getPage(MessageVO messageVO, PageVO pageVO) {
        return messageRepository.pageQuery(PageUtil.initPage(pageVO), messageVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean sendMessage(Message message) {
        // 保存站内信信息
        messageRepository.insert(message);
        // 发送站内信消息提醒
        String noticeSendDestination =
                rocketmqCustomProperties.getNoticeSendTopic() + ":" + OtherTagsEnum.MESSAGE.name();
        liliMessageTemplate.asyncSend(noticeSendDestination, message, MessageSendCallbackBuilder.commonCallback());
        return true;
    }

    @Override
    public Boolean deleteMessage(String id) {
        // 只有查询到此记录才真实删除，未找到记录则直接返回true即可
        Message message = messageRepository.findById(id).orElse(null);
        if (message != null) {
            return messageRepository.deleteById(id);
        }
        return true;
    }
}
