package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.MemberNoticeSenter;
import cn.lili.modules.member.mapper.MemberNoticeSenterMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员消息发送记录数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class MemberNoticeSenterRepository {

    private final MemberNoticeSenterMapper memberNoticeSenterMapper;

    /**
     * 消息发送记录分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<MemberNoticeSenter> pageMatching(
            IPage<MemberNoticeSenter> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberNoticeSenter> wrapper) {
        return memberNoticeSenterMapper.selectPage(page, wrapper);
    }
}
