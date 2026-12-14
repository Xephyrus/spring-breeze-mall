package cn.breeze.modules.live.service;

import cn.breeze.modules.live.entity.dos.LiveMessage;
import cn.breeze.modules.live.entity.dto.LiveMessageSearchDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
public interface LiveMessageService {

    /**
     * 新增直播消息。
     *
     * @param liveMessage 消息
     * @return 是否成功
     */
    boolean save(LiveMessage liveMessage);

    /**
     * 按主键更新直播消息。
     *
     * @param liveMessage 消息
     * @return 是否成功
     */
    boolean updateById(LiveMessage liveMessage);

    /**
     * 按主键查询直播消息。
     *
     * @param id 主键
     * @return 消息，不存在时返回 null
     */
    LiveMessage getById(String id);

    /**
     * 查询直播消息分页
     * @param liveMessageSearchDTO 查询参数
     * @return 直播消息分页
     */
    IPage<LiveMessage> queryMessagePage(LiveMessageSearchDTO liveMessageSearchDTO);

    /**
     * 根据用户ID删除直播消息
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean removeByUserId(String liveId, String userId);
}
