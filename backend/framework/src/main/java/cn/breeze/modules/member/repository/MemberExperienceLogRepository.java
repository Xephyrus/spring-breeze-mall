package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberExperienceLog;
import cn.breeze.modules.member.mapper.MemberExperienceLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员经验值流水数据访问。
 *
 * <p>列表走自定义联表 SQL（`pageWithMember`），条件里的 `el.` 是流水表的别名，
 * 因此这里仍用字符串列名而不是 lambda，避免别名丢失。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberExperienceLogRepository {

    private final MemberExperienceLogMapper memberExperienceLogMapper;

    /**
     * 经验值流水分页（管理端/买家端共用）。
     *
     * @param page     分页参数
     * @param memberId 会员主键，null 表示不按会员过滤
     * @param ruleKey  规则标识，空表示不按规则过滤
     * @return 分页结果
     */
    public IPage<MemberExperienceLog> pageWithMember(IPage<MemberExperienceLog> page, String memberId, String ruleKey) {
        QueryWrapper<MemberExperienceLog> wrapper = new QueryWrapper<>();
        wrapper.eq(memberId != null, "el.member_id", memberId);
        wrapper.eq(ruleKey != null && !ruleKey.isBlank(), "el.rule_key", ruleKey);
        wrapper.orderByDesc("el.create_time");
        return memberExperienceLogMapper.pageWithMember(page, wrapper);
    }
}
