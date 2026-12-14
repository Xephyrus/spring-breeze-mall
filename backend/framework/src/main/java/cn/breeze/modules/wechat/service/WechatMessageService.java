package cn.breeze.modules.wechat.service;

import cn.breeze.modules.wechat.entity.dos.WechatMessage;

/**
 * 微信消息 业务层
 * @author Chopper
 */
public interface WechatMessageService {

    /**
     * 新增模板。
     *
     * @param message 模板
     * @return 是否成功
     */
    boolean save(WechatMessage message);

    /**
     * 按主键更新模板。
     *
     * @param message 模板
     * @return 是否成功
     */
    boolean updateById(WechatMessage message);

    /**
     * 按主键查询模板。
     *
     * @param id 主键
     * @return 模板，不存在时返回 null
     */
    WechatMessage getById(String id);

    /**
     * 按主键集合批量删除模板。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(java.util.List<String> ids);

    /**
     * 分页查询。
     *
     * @param entity   查询条件载体
     * @param searchVO 时间等搜索条件
     * @param pageVO   分页参数
     * @return 分页结果
     */
    com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page(
            WechatMessage entity, cn.breeze.common.vo.SearchVO searchVO, cn.breeze.common.vo.PageVO pageVO);

    /**
     * 纯分页（无筛选条件。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page(
            com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page);

    /**
     * 初始化微信消息模版
     */
    void init();
}
