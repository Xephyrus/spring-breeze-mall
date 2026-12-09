package cn.lili.modules.im.repository;

import cn.lili.modules.im.entity.dos.ImMessage;
import cn.lili.modules.im.mapper.ImMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 客服消息数据访问。
 *
 * <p>消息的「一对一会话」判定是成对的：既要「我发给对方」，也要「对方发给我」。
 * 两个方向的组合必须放在**同一个分组**里，否则会串到别人的会话记录。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class ImMessageRepository {

    private final ImMessageMapper imMessageMapper;

    /**
     * 把某个会话里发给我的消息标为已读。
     *
     * <p>条件是 `talk_id + to_user`：只按会话标已读会把「别人发给别人的消息」也标掉。
     *
     * @param talkId 会话主键
     * @param userId 接收者（当前登录用户）
     * @return 影响行数
     */
    public int markRead(String talkId, String userId) {
        return imMessageMapper.update(
                null,
                new LambdaUpdateWrapper<ImMessage>()
                        .eq(ImMessage::getTalkId, talkId)
                        .eq(ImMessage::getToUser, userId)
                        .set(ImMessage::getIsRead, true));
    }

    /**
     * 把我收到的全部未读消息标为已读。
     *
     * @param userId 接收者（当前登录用户）
     * @return 影响行数
     */
    public int markAllRead(String userId) {
        return imMessageMapper.update(
                null,
                new LambdaUpdateWrapper<ImMessage>()
                        .eq(ImMessage::getToUser, userId)
                        .set(ImMessage::getIsRead, true));
    }

    /**
     * 查我收到的全部未读消息。
     *
     * @param userId 接收者
     * @return 消息列表
     */
    public List<ImMessage> listUnreadToUser(String userId) {
        return imMessageMapper.selectList(new LambdaQueryWrapper<ImMessage>()
                .eq(ImMessage::getToUser, userId)
                .eq(ImMessage::getIsRead, false));
    }

    /**
     * 统计我收到的未读消息数。
     *
     * @param userId 接收者
     * @return 未读数
     */
    public long countUnreadToUser(String userId) {
        return imMessageMapper.selectCount(new LambdaQueryWrapper<ImMessage>()
                .eq(ImMessage::getToUser, userId)
                .eq(ImMessage::getIsRead, false));
    }

    /**
     * 统计某会话中「发给我的未读消息」数（会话列表的未读角标）。
     *
     * @param talkId   会话主键
     * @param fromUser 发送者
     * @return 未读数
     */
    public long countUnreadInTalk(String talkId, String fromUser) {
        return imMessageMapper.selectCount(new LambdaQueryWrapper<ImMessage>()
                .eq(ImMessage::getFromUser, fromUser)
                .eq(ImMessage::getTalkId, talkId)
                .eq(ImMessage::getIsRead, false));
    }

    /**
     * 查两人的历史消息（双向），按时间倒序。
     *
     * <p>条件必须是一个分组内的两个方向：
     * `(to=me AND from=other) OR (to=other AND from=me)`。
     * 把四个条件铺平成 AND 会查不到任何记录；拆成两条 OR 不加括号则会串入第三人。
     *
     * @param selfId  当前用户
     * @param otherId 对方
     * @return 消息列表，时间倒序
     */
    public List<ImMessage> listHistoryBetween(String selfId, String otherId) {
        return imMessageMapper.selectList(new LambdaQueryWrapper<ImMessage>()
                .and(i -> i.eq(ImMessage::getToUser, selfId)
                        .and(j -> j.eq(ImMessage::getFromUser, otherId))
                        .or()
                        .eq(ImMessage::getToUser, otherId)
                        .and(j -> j.eq(ImMessage::getFromUser, selfId)))
                .orderByDesc(ImMessage::getCreateTime));
    }
}
