package cn.lili.modules.message.repository;

import cn.lili.modules.message.entity.dos.NoticeMessage;
import cn.lili.modules.message.mapper.NoticeMessageTemplateMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 站内信/短信模板数据访问。
 *
 * <p>这个域里有一批「历史数据迁移」用的删除：条件大量使用 `or` 组合
 * （按 sceneCode 命中 **或** 按标题模糊命中）。**这些 `or` 的分组语义不能被展平**：
 * 写成 `a = x or b like y or c = z` 会删掉本该保留的模板。
 *
 * <p>所以下面每个迁移方法都是**独立命名**的，一个方法对应一条迁移规则，
 * 而不是提供一个通用 `deleteByWrapper`。方法名里的 "OrNodeLike" 之类后缀
 * 就是在提醒调用方「这里有一个 or」。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class NoticeMessageRepository {

    private final NoticeMessageTemplateMapper noticeMessageTemplateMapper;

    /**
     * 按模板类型分页，主键升序。
     *
     * @param page 分页参数
     * @param type 类型（MEMBER/STORE/PLATFORM），空表示不过滤
     * @return 分页结果
     */
    public IPage<NoticeMessage> pageByType(IPage<NoticeMessage> page, String type) {
        return noticeMessageTemplateMapper.selectPage(
                page,
                new LambdaQueryWrapper<NoticeMessage>()
                        .eq(type != null && !type.isBlank(), NoticeMessage::getType, type)
                        .orderByAsc(NoticeMessage::getId));
    }

    /**
     * 统计指定场景码的模板数。
     *
     * @param sceneCodes 场景码集合
     * @return 数量
     */
    public long countBySceneCodes(Collection<String> sceneCodes) {
        if (sceneCodes == null || sceneCodes.isEmpty()) {
            return 0;
        }
        return noticeMessageTemplateMapper.selectCount(
                new LambdaQueryWrapper<NoticeMessage>().in(NoticeMessage::getSceneCode, sceneCodes));
    }

    /**
     * 按场景码批量删除。
     *
     * @param sceneCodes 场景码集合
     * @return 影响行数
     */
    public int deleteBySceneCodes(Collection<String> sceneCodes) {
        if (sceneCodes == null || sceneCodes.isEmpty()) {
            return 0;
        }
        return noticeMessageTemplateMapper.delete(
                new LambdaQueryWrapper<NoticeMessage>().in(NoticeMessage::getSceneCode, sceneCodes));
    }

    /**
     * 统计某场景码的模板数。
     *
     * @param sceneCode 场景码
     * @return 数量
     */
    public long countBySceneCode(String sceneCode) {
        return noticeMessageTemplateMapper.selectCount(
                new LambdaQueryWrapper<NoticeMessage>().eq(NoticeMessage::getSceneCode, sceneCode));
    }

    /**
     * 统计某类型的模板数。
     *
     * @param type 类型
     * @return 数量
     */
    public long countByType(String type) {
        return noticeMessageTemplateMapper.selectCount(
                new LambdaQueryWrapper<NoticeMessage>().eq(NoticeMessage::getType, type));
    }

    /**
     * 迁移规则 2：把「提现申请驳回通知」改成「提现申请审核通知」。
     *
     * @param oldNodeKeyword 旧标题关键字
     * @param newNode        新标题
     * @param newSmsContent  新短信文案
     * @return 影响行数
     */
    public int renameWithdrawNotice(String oldNodeKeyword, String newNode, String newSmsContent) {
        return noticeMessageTemplateMapper.update(
                null,
                new LambdaUpdateWrapper<NoticeMessage>()
                        .set(NoticeMessage::getNoticeNode, newNode)
                        .set(NoticeMessage::getNoticeTitle, newNode)
                        .set(NoticeMessage::getSmsContent, newSmsContent)
                        .like(NoticeMessage::getNoticeNode, oldNodeKeyword));
    }

    /**
     * 迁移规则 3/4/5/8：按「场景码 = X **或** 标题包含 Y」删除。
     *
     * <p>{@code or} 是有意的：历史数据里同一含义的模板可能只有场景码、也可能只有标题。
     *
     * @param sceneCode   场景码
     * @param nodeKeyword 标题关键字
     * @return 影响行数
     */
    public int deleteBySceneCodeOrNodeLike(String sceneCode, String nodeKeyword) {
        return noticeMessageTemplateMapper.delete(new LambdaQueryWrapper<NoticeMessage>()
                .eq(NoticeMessage::getSceneCode, sceneCode)
                .or()
                .like(NoticeMessage::getNoticeNode, nodeKeyword));
    }

    /**
     * 迁移规则 7：按「场景码 in (...) **或** 标题 in (...)」删除。
     *
     * @param sceneCodes  场景码集合
     * @param noticeNodes 标题集合
     * @return 影响行数
     */
    public int deleteBySceneCodesOrNodes(Collection<String> sceneCodes, Collection<String> noticeNodes) {
        return noticeMessageTemplateMapper.delete(new LambdaQueryWrapper<NoticeMessage>()
                .in(NoticeMessage::getSceneCode, sceneCodes)
                .or()
                .in(NoticeMessage::getNoticeNode, noticeNodes));
    }

    /**
     * 迁移规则 6：按类型 + 分组内的（场景码 in (...) **或** 标题 in (...)）删除。
     *
     * <p>分组不能拆：拆开后 type 条件会作用于组内每一行，删除范围被放大。
     *
     * @param type        类型
     * @param sceneCodes  场景码集合
     * @param noticeNodes 标题集合
     * @return 影响行数
     */
    public int deleteByTypeAndSceneCodesOrNodes(
            String type, Collection<String> sceneCodes, Collection<String> noticeNodes) {
        return noticeMessageTemplateMapper.delete(new LambdaQueryWrapper<NoticeMessage>()
                .eq(NoticeMessage::getType, type)
                .and(w -> w.in(NoticeMessage::getSceneCode, sceneCodes)
                        .or()
                        .in(NoticeMessage::getNoticeNode, noticeNodes)));
    }

    /**
     * 迁移规则 9：按「场景码 = X **或** 标题包含 Y **或** 标题包含 Z」删除。
     *
     * @param sceneCode    场景码
     * @param nodeKeywords 标题关键字
     * @return 影响行数
     */
    public int deleteBySceneCodeOrNodeLikes(String sceneCode, List<String> nodeKeywords) {
        LambdaQueryWrapper<NoticeMessage> wrapper =
                new LambdaQueryWrapper<NoticeMessage>().eq(NoticeMessage::getSceneCode, sceneCode);
        for (String keyword : nodeKeywords) {
            wrapper.or().like(NoticeMessage::getNoticeNode, keyword);
        }
        return noticeMessageTemplateMapper.delete(wrapper);
    }

    /**
     * 迁移规则 10：类型 + 分组内的（标题 in (...) **或** 场景码 in (...) **或** 标题 like Y）。
     *
     * @param type        类型
     * @param noticeNodes 标题集合
     * @param sceneCodes  场景码集合
     * @param nodeKeyword 标题关键字
     * @return 影响行数
     */
    public int deleteByTypeAndNodesOrScenesOrNodeLike(
            String type, Collection<String> noticeNodes, Collection<String> sceneCodes, String nodeKeyword) {
        return noticeMessageTemplateMapper.delete(new LambdaQueryWrapper<NoticeMessage>()
                .eq(NoticeMessage::getType, type)
                .and(w -> w.in(NoticeMessage::getNoticeNode, noticeNodes)
                        .or()
                        .in(NoticeMessage::getSceneCode, sceneCodes)
                        .or()
                        .like(NoticeMessage::getNoticeNode, nodeKeyword)));
    }

    /**
     * 按「场景码 **或** 标题」查唯一模板（发送通知时解析模板）。
     *
     * @param sceneCode  场景码
     * @param noticeNode 标题
     * @return 模板（不存在时为空）
     */
    public NoticeMessage findBySceneCodeOrNode(String sceneCode, String noticeNode) {
        return noticeMessageTemplateMapper.selectOne(
                new LambdaQueryWrapper<NoticeMessage>()
                        .eq(NoticeMessage::getSceneCode, sceneCode)
                        .or()
                        .eq(NoticeMessage::getNoticeNode, noticeNode)
                        .last("LIMIT 1"),
                false);
    }

    /**
     * 把某类型的模板全部置为关闭（平台端没有站内信）。
     *
     * @param type   类型
     * @param status 目标状态
     * @return 影响行数
     */
    public int closeByType(String type, String status) {
        return noticeMessageTemplateMapper.update(
                null,
                new LambdaUpdateWrapper<NoticeMessage>()
                        .set(NoticeMessage::getNoticeStatus, status)
                        .eq(NoticeMessage::getType, type));
    }
}
