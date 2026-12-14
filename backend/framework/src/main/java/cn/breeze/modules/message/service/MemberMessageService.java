package cn.breeze.modules.message.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.message.entity.dos.MemberMessage;
import cn.breeze.modules.message.entity.vos.MemberMessageQueryVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 客户消息发送业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
public interface MemberMessageService {

    /**
     * 客户消息查询接口
     *
     * @param memberMessageQueryVO 客户查询条件
     * @param pageVO               分页条件
     * @return 客户消息分页
     */
    IPage<MemberMessage> getPage(MemberMessageQueryVO memberMessageQueryVO, PageVO pageVO);

    /**
     * 按主键查询（买家端查看/已读前先做归属判定）。
     *
     * @param id 主键
     * @return 消息，不存在时返回 null
     */
    MemberMessage getById(String id);

    /**
     * 修改客户消息状态
     *
     * @param status    状态
     * @param messageId 消息id
     * @return 操作状态
     */
    Boolean editStatus(String status, String messageId);

    /**
     * 删除消息
     *
     * @param messageId 消息id
     * @return 操作状态
     */
    Boolean deleteMessage(String messageId);

    /**
     * 保存消息信息
     *
     * @param messages 消息
     * @return
     */
    boolean save(List<MemberMessage> messages);

    /**
     * 保存单条消息（通知发送时逐条落库）。
     *
     * @param message 消息
     * @return 是否成功
     */
    boolean save(MemberMessage message);
}
