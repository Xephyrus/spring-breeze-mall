package cn.lili.modules.im.repository;

import cn.lili.modules.im.entity.dos.ImTalk;
import cn.lili.modules.im.mapper.ImTalkMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 客服会话数据访问。
 *
 * <p>会话是「两人一条记录」，所以按人查会话时**两个方向都要匹配**；
 * 查找已有会话时同样要两个方向都试，否则同一对用户会开出两条会话，
 * 表现为「消息发出去对方看不到」。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class ImTalkRepository {

    private final ImTalkMapper imTalkMapper;

    /**
     * 查两人之间的会话（两个方向都匹配）。
     *
     * <p>`(userId1=self AND userId2=other) OR (userId1=other AND userId2=self)` 必须成组；
     * 展平后会匹配到「任一方与任意人」的会话。
     *
     * @param selfId  当前用户（或店铺）
     * @param otherId 对方
     * @return 会话（不存在时为空）
     */
    public Optional<ImTalk> findBetween(String selfId, String otherId) {
        return Optional.ofNullable(imTalkMapper.selectOne(new LambdaQueryWrapper<ImTalk>()
                .and(wq -> wq.eq(ImTalk::getUserId2, otherId)
                        .eq(ImTalk::getUserId1, selfId)
                        .or()
                        .eq(ImTalk::getUserId2, selfId)
                        .eq(ImTalk::getUserId1, otherId))));
    }

    /**
     * 更新会话的最后一条消息（会话列表排序依赖它）。
     *
     * @param talkId          会话主键
     * @param lastTalkMessage 最后一条消息内容
     * @param lastTalkTime    最后消息时间
     * @param lastMessageType 消息类型
     * @return 影响行数
     */
    public int updateLastMessage(String talkId, String lastTalkMessage, Date lastTalkTime, String lastMessageType) {
        return imTalkMapper.update(
                null,
                new LambdaUpdateWrapper<ImTalk>()
                        .eq(ImTalk::getId, talkId)
                        .set(ImTalk::getLastTalkMessage, lastTalkMessage)
                        .set(ImTalk::getLastTalkTime, lastTalkTime)
                        .set(ImTalk::getLastMessageType, lastMessageType));
    }

    /**
     * 查参与人包含某用户的会话列表，按最后消息时间倒序。
     *
     * @param userId       参与人主键（会员或店铺）
     * @param userNameLike 对方昵称模糊条件，空表示不过滤
     * @return 会话列表
     */
    public List<ImTalk> listByParticipant(String userId, String userNameLike) {
        LambdaQueryWrapper<ImTalk> wrapper = new LambdaQueryWrapper<ImTalk>()
                .and(wq -> wq.eq(ImTalk::getUserId1, userId).or().eq(ImTalk::getUserId2, userId));
        if (userNameLike != null && !userNameLike.isBlank()) {
            // 只匹配「对方」的昵称：排除自己那一侧，否则按自己昵称也能搜出自己的会话
            wrapper.and(wq -> wq.ne(ImTalk::getUserId1, userId)
                    .like(ImTalk::getName1, userNameLike)
                    .or()
                    .ne(ImTalk::getUserId2, userId)
                    .like(ImTalk::getName2, userNameLike));
        }
        wrapper.orderByDesc(ImTalk::getLastTalkTime);
        return imTalkMapper.selectList(wrapper);
    }
}
