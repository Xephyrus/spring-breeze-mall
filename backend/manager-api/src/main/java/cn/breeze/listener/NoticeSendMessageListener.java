package cn.breeze.listener;

import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.message.QueueMessage;
import cn.breeze.modules.member.entity.vo.MemberSearchVO;
import cn.breeze.modules.member.entity.vo.MemberVO;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.message.entity.dos.MemberMessage;
import cn.breeze.modules.message.entity.dos.Message;
import cn.breeze.modules.message.entity.dos.StoreMessage;
import cn.breeze.modules.message.entity.enums.MessageSendClient;
import cn.breeze.modules.message.entity.enums.MessageStatusEnum;
import cn.breeze.modules.message.service.MemberMessageService;
import cn.breeze.modules.message.service.StoreMessageService;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.service.StoreService;
import cn.breeze.rocketmq.tags.OtherTagsEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 消息发送
 *
 * @author paulG
 * @since 2020/12/9
 */
@Component
@RequiredArgsConstructor
public class NoticeSendMessageListener {

    /**
     * 店铺消息
     */
    private final StoreMessageService storeMessageService;
    /**
     * 客户消息
     */
    private final MemberMessageService memberMessageService;
    /**
     * 店铺
     */
    private final StoreService storeService;
    /**
     * 客户
     */
    private final MemberService memberService;

    public void onMessage(QueueMessage messageExt) {
        // 忽略已下线或未知任务，避免旧队列消息反复重试。
        if (!OtherTagsEnum.MESSAGE.name().equals(messageExt.getTags())) {
            return;
        }
        Message message = JsonUtil.parseObject(new String(messageExt.getBody()), Message.class);
        if (MessageSendClient.STORE.name().toLowerCase().equals(message.getMessageClient())) {
            saveStoreMessage(message);
        } else {
            saveMemberMessage(message);
        }
    }

    /**
     * 保存店铺消息
     *
     * @param message 消息
     */
    private void saveStoreMessage(Message message) {
        List<StoreMessage> list = new ArrayList<>();
        // 发送全部商家情况
        if ("ALL".equals(message.getMessageRange())) {
            List<Store> storeList = storeService.listByStatus("OPEN");
            storeList.forEach(item -> {
                StoreMessage storeMessage = new StoreMessage();
                storeMessage.setMessageId(message.getId());
                storeMessage.setStoreName(item.getStoreName());
                storeMessage.setStoreId(item.getId());
                storeMessage.setStatus(MessageStatusEnum.UN_READY.name());
                storeMessage.setTitle(message.getTitle());
                storeMessage.setContent(message.getContent());
                list.add(storeMessage);
            });
        } else {
            // 发送给指定商家情况
            int i = 0;
            for (String str : message.getUserIds()) {
                StoreMessage storeMessage = new StoreMessage();
                storeMessage.setMessageId(message.getId());
                storeMessage.setStoreId(str);
                storeMessage.setStoreName(message.getUserNames()[i]);
                storeMessage.setStatus(MessageStatusEnum.UN_READY.name());
                storeMessage.setTitle(message.getTitle());
                storeMessage.setContent(message.getContent());
                list.add(storeMessage);
                i++;
            }
        }
        if (list.size() > 0) {
            // 执行保存
            storeMessageService.save(list);
        }
    }

    /**
     * 保存客户消息
     *
     * @param message 消息
     */
    private void saveMemberMessage(Message message) {
        List<MemberMessage> list = new ArrayList<>();
        // 如果是给所有客户发送消息
        if ("ALL".equals(message.getMessageRange())) {
            // 查询所有客户总数，因为客户总数比较大 如果一次性查出来会占用数据库资源，所以要分页查询
            MemberSearchVO memberSearchVO = new MemberSearchVO();
            memberSearchVO.setDisabled(SwitchEnum.OPEN.name());
            long memberNum = memberService.getMemberNum(memberSearchVO);
            // 构建分页查询参数
            // 100条查一次
            int pageSize = 100;
            int pageCount;
            pageCount = (int) (memberNum / pageSize);
            pageCount = memberNum % pageSize > 0 ? pageCount + 1 : pageCount;
            for (int i = 1; i <= pageCount; i++) {
                PageVO pageVO = new PageVO();
                pageVO.setPageSize(pageSize);
                pageVO.setPageNumber(i);
                IPage<MemberVO> page = memberService.getMemberPage(memberSearchVO, pageVO);
                // 循环要保存的信息
                page.getRecords().forEach(item -> {
                    MemberMessage memberMessage = new MemberMessage();
                    memberMessage.setContent(message.getContent());
                    memberMessage.setTitle(message.getTitle());
                    memberMessage.setMessageId(message.getId());
                    memberMessage.setMemberId(item.getId());
                    memberMessage.setMemberName(item.getUsername());
                    memberMessage.setStatus(MessageStatusEnum.UN_READY.name());
                    list.add(memberMessage);
                });
            }

        } else {
            // 如果是给指定客户发送消息
            int i = 0;
            for (String str : message.getUserIds()) {
                MemberMessage memberMessage = new MemberMessage();
                memberMessage.setMessageId(message.getId());
                memberMessage.setMemberId(str);
                memberMessage.setMemberName(message.getUserNames()[i]);
                memberMessage.setStatus(MessageStatusEnum.UN_READY.name());
                memberMessage.setTitle(message.getTitle());
                memberMessage.setContent(message.getContent());
                list.add(memberMessage);
                i++;
            }
        }
        if (list.size() > 0) {
            // 执行保存
            memberMessageService.save(list);
        }
    }
}
