package cn.breeze.modules.message.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.message.entity.dos.StoreMessage;
import cn.breeze.modules.message.entity.vos.StoreMessageQueryVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 店铺接收消息业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
public interface StoreMessageService {

    /**
     * 通过消息id删除
     *
     * @param messageId 消息ID
     * @return 操作结果
     */
    /**
     * 店铺改名后同步消息里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    int renameStore(String storeId, String storeName);

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 消息，不存在时返回 null
     */
    StoreMessage getById(String id);

    boolean deleteByMessageId(String messageId);

    /**
     * 多条件分页获取
     *
     * @param storeMessageQueryVO 店铺消息查询VO
     * @param pageVO              分页
     * @return 店铺消息分页
     */
    IPage<StoreMessage> getPage(StoreMessageQueryVO storeMessageQueryVO, PageVO pageVO);

    /**
     * 保存店铺消息信息
     *
     * @param messages 消息
     * @return
     */
    boolean save(List<StoreMessage> messages);

    /**
     * 修改店铺消息状态
     *
     * @param status 状态
     * @param id     id
     * @return
     */
    boolean editStatus(String status, String id);
}
