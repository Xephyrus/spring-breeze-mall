package cn.lili.modules.wechat.repository;

import cn.lili.modules.wechat.entity.dos.WechatMPMessage;
import cn.lili.modules.wechat.mapper.WechatMPMessageMapper;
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
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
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
    public Optional<WechatMPMessage> findBySceneCode(String sceneCode) {
        return Optional.ofNullable(wechatMPMessageMapper.selectOne(new LambdaQueryWrapper<WechatMPMessage>()
                .eq(WechatMPMessage::getSceneCode, sceneCode)
                .last("LIMIT 1")));
    }
}
