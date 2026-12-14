package cn.breeze.modules.message.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.message.entity.dos.Message;
import cn.breeze.modules.message.entity.vos.MessageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 管理端发送消息内容业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
public interface MessageService {

    /**
     * 多条件分页获取
     *
     * @param messageVO
     * @param pageVO
     * @return
     */
    IPage<Message> getPage(MessageVO messageVO, PageVO pageVO);

    /**
     * 发送站内信
     *
     * @param message 站内信
     * @return
     */
    Boolean sendMessage(Message message);

    /**
     * 删除站内信
     *
     * @param id 站内信id
     * @return
     */
    Boolean deleteMessage(String id);
}
