package cn.breeze.modules.im.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.modules.im.entity.dos.ImTalk;
import cn.breeze.modules.im.entity.dto.IMTalkQueryParams;
import cn.breeze.modules.im.entity.vo.ImTalkVO;
import cn.breeze.modules.im.repository.ImMessageRepository;
import cn.breeze.modules.im.repository.ImTalkRepository;
import cn.breeze.modules.im.service.ImMessageService;
import cn.breeze.modules.im.service.ImTalkService;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.service.StoreService;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 聊天 业务实现
 *
 * @author Chopper
 */
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class ImTalkServiceImpl implements ImTalkService {

    private final MemberService memberService;

    private final StoreService storeService;

    private final ImMessageService imMessageService;

    private final ImTalkRepository imTalkRepository;

    private final ImMessageRepository imMessageRepository;

    @Override
    public ImTalk getById(String id) {
        return imTalkRepository.findById(id).orElse(null);
    }

    @Override
    public void refreshParticipant(String userId, String name, String face) {
        List<ImTalk> asFirst = imTalkRepository.listByUserId1(userId);
        for (ImTalk talk : asFirst) {
            talk.setName1(name);
            talk.setFace1(face);
        }
        imTalkRepository.updateBatchById(asFirst);

        List<ImTalk> asSecond = imTalkRepository.listByUserId2(userId);
        for (ImTalk talk : asSecond) {
            talk.setName2(name);
            talk.setFace2(face);
        }
        imTalkRepository.updateBatchById(asSecond);
    }

    @Override
    public ImTalk getTalkByUser(String userId) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        // 登录用户的Id
        String selfId = "";
        // 查看当前用户角色对Id进行赋值
        if (UserEnums.STORE.equals(currentUser.getRole())) {
            selfId = currentUser.getStoreId();
        } else if (UserEnums.MEMBER.equals(currentUser.getRole())) {
            selfId = currentUser.getId();
        }
        ImTalk imTalk = imTalkRepository.findBetween(selfId, userId).orElse(null);
        // 如果没有聊天，则创建聊天
        if (imTalk == null) {
            // 当自己为店铺时
            if (UserEnums.STORE.equals(currentUser.getRole())) {
                Store selfStore = storeService.getById(selfId);
                // 没有这个用户信息
                Member other = memberService.getById(userId);
                if (other == null) {
                    return null;
                }
                // 自己为店铺其他人必定为用户
                imTalk = new ImTalk(other, selfStore);
            } else if (UserEnums.MEMBER.equals(currentUser.getRole())) {
                // 没有这个店铺信息
                Member self = memberService.getById(selfId);
                Member otherMember = memberService.getById(userId);
                Store otherStore = storeService.getById(userId);
                if (otherStore != null) {
                    imTalk = new ImTalk(self, otherStore);
                } else if (otherMember != null) {
                    imTalk = new ImTalk(self, otherMember);
                }
            }
            imTalkRepository.insert(imTalk);
        }
        return imTalk;
    }

    @Override
    public ImTalkVO getTalkByUserId(String userId) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        // 登录用户的Id
        String selfId = "";
        // 查看当前用户角色对Id进行赋值
        if (UserEnums.STORE.equals(currentUser.getRole())) {
            selfId = currentUser.getStoreId();
        } else if (UserEnums.MEMBER.equals(currentUser.getRole())) {
            selfId = currentUser.getId();
        }
        ImTalk imTalk = imTalkRepository.findBetween(selfId, userId).orElse(null);
        // 如果没有聊天，则创建聊天
        if (imTalk == null) {
            // 当自己为店铺时
            if (UserEnums.STORE.equals(currentUser.getRole())) {
                Store selfStore = storeService.getById(selfId);
                // 没有这个用户信息
                Member other = memberService.getById(userId);
                if (other == null) {
                    return null;
                }
                // 自己为店铺其他人必定为用户
                imTalk = new ImTalk(other, selfStore);
            } else if (UserEnums.MEMBER.equals(currentUser.getRole())) {
                // 没有这个店铺信息
                Member self = memberService.getById(selfId);
                Member otherMember = memberService.getById(userId);
                Store otherStore = storeService.getById(userId);
                if (otherStore != null) {
                    imTalk = new ImTalk(self, otherStore);
                } else if (otherMember != null) {
                    imTalk = new ImTalk(self, otherMember);
                }
            }
            if (imTalk == null) {
                // 对方既不是店铺也不是会员（或已注销）：没有可建的会话，
                // 原实现会把 null 传给 save/ImTalkVO，抛的是难以定位的 NPE
                return null;
            }
            imTalkRepository.insert(imTalk);
        }
        return new ImTalkVO(imTalk, currentUser.getId());
    }

    @Override
    public void top(String id, Boolean top) {
        ImTalk imTalk = imTalkRepository.findById(id).orElse(null);
        if (imTalk.getUserId1().equals(UserContext.getCurrentUser().getId())) {
            imTalk.setTop1(top);
        } else if (imTalk.getUserId2().equals(UserContext.getCurrentUser().getId())) {
            imTalk.setTop2(top);
        } else {
            throw new ServiceException(ResultCode.ERROR);
        }
        imTalkRepository.updateById(imTalk);
    }

    @Override
    public void disable(String id) {
        ImTalk imTalk = imTalkRepository.findById(id).orElse(null);
        if (imTalk.getUserId1().equals(UserContext.getCurrentUser().getId())) {
            imTalk.setDisable1(true);
            imTalkRepository.updateById(imTalk);
        } else if (imTalk.getUserId2().equals(UserContext.getCurrentUser().getId())) {
            imTalk.setDisable2(true);
            imTalkRepository.updateById(imTalk);
        }
    }

    @Override
    public boolean updateLastTalkMessage(
            String talkId, String lastTalkMessage, java.util.Date lastTalkTime, String lastMessageType) {
        return imTalkRepository.updateLastMessage(talkId, lastTalkMessage, lastTalkTime, lastMessageType) > 0;
    }

    @Override
    public List<ImTalkVO> getUserTalkList(IMTalkQueryParams imTalkQueryParams) {
        AuthUser authUser = UserContext.getCurrentUser();
        if (authUser == null) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        List<ImTalk> imTalks = imTalkRepository.listByParticipant(authUser.getId(), imTalkQueryParams.getUserName());
        List<ImTalkVO> imTalkVOList = imTalks.stream()
                .map(imTalk -> new ImTalkVO(imTalk, authUser.getId()))
                .collect(Collectors.toList());
        getUnread(imTalkVOList);
        return imTalkVOList;
    }

    @Override
    public List<ImTalkVO> getStoreTalkList(IMTalkQueryParams imTalkQueryParams) {
        AuthUser authUser = UserContext.getCurrentUser();
        if (authUser == null) {
            throw new ServiceException(ResultCode.STORE_NOT_LOGIN_ERROR);
        }
        List<ImTalk> imTalks =
                imTalkRepository.listByParticipant(authUser.getStoreId(), imTalkQueryParams.getUserName());

        List<ImTalkVO> imTalkVOList = imTalks.stream()
                .map(imTalk -> new ImTalkVO(imTalk, authUser.getStoreId()))
                .collect(Collectors.toList());
        getUnread(imTalkVOList);
        return imTalkVOList;
    }

    /**
     * 获取未读消息数量
     *
     * @param imTalkVOList 消息列表
     */
    private void getUnread(List<ImTalkVO> imTalkVOList) {
        if (!imTalkVOList.isEmpty()) {
            for (ImTalkVO imTalkVO : imTalkVOList) {
                long count = imMessageRepository.countUnreadInTalk(imTalkVO.getId(), imTalkVO.getUserId());
                imTalkVO.setUnread(count);
            }
        }
    }
}
