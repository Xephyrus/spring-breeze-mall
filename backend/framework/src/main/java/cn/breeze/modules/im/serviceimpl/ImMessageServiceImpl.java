package cn.breeze.modules.im.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.im.entity.dos.ImMessage;
import cn.breeze.modules.im.entity.dto.MessageQueryParams;
import cn.breeze.modules.im.repository.ImMessageRepository;
import cn.breeze.modules.im.service.ImMessageService;
import cn.breeze.mybatis.util.PageUtil;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Im消息 业务实现
 *
 * @author Chopper
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class ImMessageServiceImpl implements ImMessageService {

    private final ImMessageRepository imMessageRepository;

    @Override
    public boolean save(ImMessage imMessage) {
        return imMessageRepository.insert(imMessage);
    }

    @Override
    public ImMessage getById(String id) {
        return imMessageRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(ImMessage imMessage) {
        return imMessageRepository.updateById(imMessage);
    }

    @Override
    public List<ImMessage> listByIds(List<String> ids) {
        return imMessageRepository.listByIds(ids);
    }

    @Override
    public boolean removeByIds(List<String> ids) {
        return imMessageRepository.deleteByIds(ids) > 0;
    }

    @Override
    public void read(String talkId, String accessToken) {
        String userId = UserContext.getAuthUser(accessToken).getId();
        imMessageRepository.markRead(talkId, userId);
    }

    @Override
    public List<ImMessage> unReadMessages(String accessToken) {
        String userId = UserContext.getAuthUser(accessToken).getId();
        return imMessageRepository.listUnreadToUser(userId);
    }

    @Override
    public List<ImMessage> historyMessage(String accessToken, String to) {
        String userId = UserContext.getAuthUser(accessToken).getId();
        return imMessageRepository.listHistoryBetween(userId, to);
    }

    @Override
    public Boolean hasNewMessage(String accessToken) {
        String userId = UserContext.getAuthUser(accessToken).getId();
        return imMessageRepository.countUnreadToUser(userId) > 0;
    }

    @Override
    public List<ImMessage> getList(MessageQueryParams messageQueryParams) {
        List<ImMessage> messageList = imMessageRepository
                .pageMessages(PageUtil.initPage(messageQueryParams), messageQueryParams)
                .getRecords();
        ListSort(messageList);
        readMessage(messageList);
        return messageList;
    }

    @Override
    public Long unreadMessageCount() {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        return imMessageRepository.countUnreadToUser(currentUser.getId());
    }

    @Override
    public void cleanUnreadMessage() {
        AuthUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        imMessageRepository.markAllRead(currentUser.getId());
    }

    /**
     * 根据时间倒叙
     *
     * @param list
     */
    private static void ListSort(List<ImMessage> list) {
        list.sort(new Comparator<ImMessage>() {
            @Override
            public int compare(ImMessage e1, ImMessage e2) {
                try {
                    if (e1.getCreateTime().before(e2.getCreateTime())) {
                        return -1;
                    } else {
                        return 1;
                    }
                } catch (Exception e) {
                    log.error("IM消息按时间排序异常", e);
                }
                return 0;
            }
        });
    }

    /**
     * 阅读消息
     *
     * @param messageList 消息列表
     */
    private void readMessage(List<ImMessage> messageList) {
        if (!messageList.isEmpty()) {
            // 判断用户类型
            AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
            String toUserId = "";
            if (UserEnums.MEMBER.equals(authUser.getRole())) {
                toUserId = authUser.getId();
            } else if (UserEnums.STORE.equals(authUser.getRole())) {
                toUserId = authUser.getStoreId();
            }
            // 发送给自己的未读信息进行已读操作
            for (ImMessage imMessage : messageList) {
                if (Boolean.FALSE.equals(imMessage.getIsRead())
                        && imMessage.getToUser().equals(toUserId)) {
                    imMessage.setIsRead(true);
                }
            }
        }
        imMessageRepository.updateBatchById(messageList);
    }
}
