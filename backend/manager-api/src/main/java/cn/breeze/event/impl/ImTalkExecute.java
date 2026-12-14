package cn.breeze.event.impl;

import cn.breeze.event.MemberInfoChangeEvent;
import cn.breeze.event.StoreSettingChangeEvent;
import cn.breeze.modules.im.service.ImTalkService;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.store.entity.dos.Store;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Im对话消息
 *
 * @author chc
 * @since 2022/6/2114:46
 */
@Service
@RequiredArgsConstructor
public class ImTalkExecute implements MemberInfoChangeEvent, StoreSettingChangeEvent {

    private final ImTalkService imTalkService;

    @Override
    public void memberInfoChange(Member member) {
        // 会话里冗余保存了参与者的昵称与头像，改名/换头像后要同步两边
        imTalkService.refreshParticipant(member.getId(), member.getNickName(), member.getFace());
    }

    @Override
    public void storeSettingChange(Store store) {
        imTalkService.refreshParticipant(store.getId(), store.getStoreName(), store.getStoreLogo());
    }
}
