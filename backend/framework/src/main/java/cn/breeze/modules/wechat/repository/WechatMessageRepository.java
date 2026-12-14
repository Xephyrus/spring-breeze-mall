package cn.breeze.modules.wechat.repository;

import cn.breeze.modules.wechat.entity.dos.WechatMessage;
import cn.breeze.modules.wechat.mapper.WechatMessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * WechatMessage 数据访问。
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
public class WechatMessageRepository {

    private final WechatMessageMapper wechatMessageMapper;

    /**
     * 按场景码查模板。
     *
     * @param sceneCode 场景码
     * @return 模板（不存在时为空）
     */
    /**
     * 清空全部公众号模板（初始化时重建用）。
     */
    public void deleteAll() {
        wechatMessageMapper.deleteAll();
    }

    /**
     * 新增模板。
     *
     * @param message 模板
     * @return 是否成功
     */
    public boolean insert(WechatMessage message) {
        return wechatMessageMapper.insert(message) > 0;
    }

    /**
     * 按主键更新模板。
     *
     * @param message 模板
     * @return 是否成功
     */
    public boolean updateById(WechatMessage message) {
        return wechatMessageMapper.updateById(message) > 0;
    }

    /**
     * 按主键查询模板。
     *
     * @param id 主键
     * @return 模板（不存在时为空）
     */
    public Optional<WechatMessage> findById(String id) {
        return Optional.ofNullable(wechatMessageMapper.selectById(id));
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
        return wechatMessageMapper.deleteByIds(ids);
    }

    /**
     * 分页查询（条件由实体提供）。
     *
     * @param page  分页参数
     * @param probe 查询条件载体
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page, WechatMessage probe) {
        return wechatMessageMapper.selectPage(page, cn.breeze.mybatis.util.PageUtil.initWrapper(probe));
    }

    /**
     * 纯分页查询。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page(
            com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page) {
        return wechatMessageMapper.selectPage(page, null);
    }

    public Optional<WechatMessage> findBySceneCode(String sceneCode) {
        return Optional.ofNullable(wechatMessageMapper.selectOne(new LambdaQueryWrapper<WechatMessage>()
                .eq(WechatMessage::getSceneCode, sceneCode)
                .last("LIMIT 1")));
    }
}
