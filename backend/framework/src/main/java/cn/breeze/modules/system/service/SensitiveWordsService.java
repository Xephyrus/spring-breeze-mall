package cn.breeze.modules.system.service;

import cn.breeze.modules.system.entity.dos.SensitiveWords;

/**
 * 敏感词业务层
 *
 * @author Bulbasaur
 * @since 2020/11/17 8:02 下午
 */
public interface SensitiveWordsService {

    /**
     * 查询全部敏感词（词库懒加载兜底用）。
     *
     * @return 敏感词列表
     */
    java.util.List<SensitiveWords> list();

    /**
     * 分页查询。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    com.baomidou.mybatisplus.core.metadata.IPage<SensitiveWords> page(
            com.baomidou.mybatisplus.core.metadata.IPage<SensitiveWords> page);

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 记录，不存在时返回 null
     */
    SensitiveWords getById(String id);

    /**
     * 新增。
     *
     * @param sensitiveWords 记录
     * @return 是否成功
     */
    boolean save(SensitiveWords sensitiveWords);

    /**
     * 按主键更新。
     *
     * @param sensitiveWords 记录
     * @return 是否成功
     */
    boolean updateById(SensitiveWords sensitiveWords);

    /**
     * 批量删除。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(java.util.Collection<String> ids);

    /**
     * 重新写入缓存
     */
    void resetCache();
}
