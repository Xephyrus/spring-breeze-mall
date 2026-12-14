package cn.breeze.modules.wechat.repository;

import cn.breeze.modules.wechat.entity.dos.WechatMPMessage;
import cn.breeze.modules.wechat.mapper.WechatMPMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * WechatMPMessage 数据访问。
 *
 * <p>按场景码查模板是这张表的主用法：一个场景码对应一条模板，取不到就不发。
 * {@code LIMIT 1} 是沿用原实现——脏数据（同场景码多条）时不抛错，直接取第一条。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class WechatMPMessageRepository {

    private final WechatMPMessageMapper wechatMPMessageMapper;

    /**
     * 按场景码查模板。
     *
     * @param sceneCode 场景码
     * @return 模板（不存在时为空）
     */
    /**
     * 清空全部小程序消息模板（初始化时重建用）。
     *
     * @return 删除行数
     */
    public void deleteAll() {
        wechatMPMessageMapper.deleteAll();
    }

    /**
     * 新增模板。
     *
     * @param message 模板
     * @return 是否成功
     */
    public boolean insert(WechatMPMessage message) {
        return wechatMPMessageMapper.insert(message) > 0;
    }

    /**
     * 分页查询（条件由实体提供）。
     *
     * @param page  分页参数
     * @param probe 查询条件载体
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<WechatMPMessage> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<WechatMPMessage> page, WechatMPMessage probe) {
        return wechatMPMessageMapper.selectPage(page, cn.breeze.mybatis.util.PageUtil.initWrapper(probe));
    }

    /**
     * 按主键更新模板。
     *
     * @param message 模板
     * @return 是否成功
     */
    public boolean updateById(WechatMPMessage message) {
        return wechatMPMessageMapper.updateById(message) > 0;
    }

    /**
     * 按主键查询模板。
     *
     * @param id 主键
     * @return 模板（不存在时为空）
     */
    public Optional<WechatMPMessage> findById(String id) {
        return Optional.ofNullable(wechatMPMessageMapper.selectById(id));
    }

    /**
     * 按主键集合批量删除模板。
     *
     * @param ids 主键集合
     * @return 删除行数
     */
    public int deleteByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return wechatMPMessageMapper.deleteByIds(ids);
    }

    /**
     * 查所有已启用的模板（买家端展示订阅消息用）。
     *
     * @return 模板列表
     */
    public java.util.List<WechatMPMessage> listEnabled() {
        return wechatMPMessageMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WechatMPMessage>()
                        .eq(WechatMPMessage::getEnable, true));
    }

    public Optional<WechatMPMessage> findBySceneCode(String sceneCode) {
        return Optional.ofNullable(wechatMPMessageMapper.selectOne(new LambdaQueryWrapper<WechatMPMessage>()
                .eq(WechatMPMessage::getSceneCode, sceneCode)
                .last("LIMIT 1")));
    }
}
