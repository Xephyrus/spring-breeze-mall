package cn.breeze.modules.wechat.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.wechat.entity.dos.WechatMPMessage;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 微信小程序消息订阅 业务层
 * @author Chopper
 */
public interface WechatMPMessageService {

    /**
     * 初始化微信消息订阅模版
     */
    /**
     * 新增模板。
     *
     * @param message 模板
     * @return 是否成功
     */
    boolean save(WechatMPMessage message);

    /**
     * 按主键更新模板。
     *
     * @param message 模板
     * @return 是否成功
     */
    boolean updateById(WechatMPMessage message);

    /**
     * 按主键查询模板。
     *
     * @param id 主键
     * @return 模板，不存在时返回 null
     */
    WechatMPMessage getById(String id);

    /**
     * 按主键集合批量删除模板。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(java.util.List<String> ids);

    /**
     * 查询所有已启用的模板。
     *
     * @return 模板列表
     */
    java.util.List<WechatMPMessage> listEnabled();

    void init();

    /**
     * 微信小程序消息订阅分页查询
     *
     * @param entity 查询实体
     * @param searchVO 查询条件
     * @param pageVO 分页参数
     * @return 分页结果
     */
    IPage<WechatMPMessage> getByPage(WechatMPMessage entity, SearchVO searchVO, PageVO pageVO);
}
