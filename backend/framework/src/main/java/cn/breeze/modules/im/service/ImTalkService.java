package cn.breeze.modules.im.service;

import cn.breeze.modules.im.entity.dos.ImTalk;
import cn.breeze.modules.im.entity.dto.IMTalkQueryParams;
import cn.breeze.modules.im.entity.vo.ImTalkVO;
import java.util.Date;
import java.util.List;

/**
 * 聊天 业务层
 *
 * @author Chopper
 */
public interface ImTalkService {

    /**
     * 按主键查询会话。
     *
     * @param id 主键
     * @return 会话，不存在时返回 null
     */
    ImTalk getById(String id);

    /**
     * 参与者（会员/店铺）改名或换头像后，同步会话里冗余保存的昵称与头像。
     *
     * @param userId 参与者 ID（会员 ID 或店铺 ID）
     * @param name   新昵称/店铺名
     * @param face   新头像/店铺 Logo
     */
    void refreshParticipant(String userId, String name, String face);

    /**
     * 获取与某人的聊天框
     *
     * @param userId1
     * @return
     */
    ImTalk getTalkByUser(String userId1);

    /**
     * 获取与某人的聊天
     * @param userId
     * @return
     */
    ImTalkVO getTalkByUserId(String userId);

    /**
     * 置顶消息
     *
     * @param id
     * @param top
     */
    void top(String id, Boolean top);

    /**
     * 禁用（前端不做展示）聊天
     *
     * @param id
     */
    void disable(String id);

    /**
     * 获取用户聊天列表
     * @return 用户聊天列表
     */
    List<ImTalkVO> getUserTalkList(IMTalkQueryParams imTalkQueryParams);

    /**
     * 获取商家聊天列表
     * @return 商家聊天列表
     */
    List<ImTalkVO> getStoreTalkList(IMTalkQueryParams imTalkQueryParams);

    /**
     * 更新会话最后一条消息信息。
     *
     * @param talkId          会话ID
     * @param lastTalkMessage 最后消息内容
     * @param lastTalkTime    最后消息时间
     * @param lastMessageType 最后消息类型
     * @return 是否更新成功
     */
    boolean updateLastTalkMessage(String talkId, String lastTalkMessage, Date lastTalkTime, String lastMessageType);
}
