package cn.breeze.modules.member.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.mapper.MemberMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 会员回收站服务单元测试
 *
 * <p>这三个方法的共同风险是「拿过期列表误操作」：成员已经被恢复后，
 * 再用旧的回收站页面点「彻底删除」必须删不掉。实现里靠 SQL 的
 * {@code delete_flag = 1} 守卫，这里把「影响行数 0 视为失败」的映射钉住。
 *
 * @author Bulbasaur
 * @since 2026-12-03
 */
public class MemberRecycleServiceTest {

    private MemberServiceImpl memberService;

    private MemberMapper memberMapper;

    @BeforeEach
    void setUp() {
        memberMapper = mock(MemberMapper.class);
        memberService = new MemberServiceImpl(
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null);
        ReflectionTestUtils.setField(
                memberService,
                "memberRepository",
                new cn.breeze.modules.member.repository.MemberRepository(memberMapper));
    }

    @Test
    @DisplayName("回收站分页：把手机号条件原样传给 Mapper")
    void pagePassesMobileCondition() {
        IPage<Member> page = new Page<>(1, 10);
        when(memberMapper.pageDeletedMember(any(), eq("13800000000"))).thenReturn(page);

        IPage<Member> result = memberService.getRecycleMemberPage("13800000000", new PageVO());

        assertEquals(page, result);
        verify(memberMapper).pageDeletedMember(any(), eq("13800000000"));
    }

    @Test
    @DisplayName("恢复：影响 1 行视为成功")
    void restoreReturnsTrueWhenOneRowAffected() {
        when(memberMapper.restoreDeletedMember("m1")).thenReturn(1);

        assertTrue(memberService.restoreMember("m1"));
    }

    @Test
    @DisplayName("恢复：影响 0 行视为失败（已被恢复或不存在）")
    void restoreReturnsFalseWhenNoRowAffected() {
        when(memberMapper.restoreDeletedMember("m1")).thenReturn(0);

        assertFalse(memberService.restoreMember("m1"));
    }

    @Test
    @DisplayName("彻底删除：影响 1 行视为成功")
    void purgeReturnsTrueWhenOneRowAffected() {
        when(memberMapper.purgeDeletedMember("m1")).thenReturn(1);

        assertTrue(memberService.purgeMember("m1"));
    }

    @Test
    @DisplayName("彻底删除：已恢复的会员删不掉，返回 false 而不是假成功")
    void purgeReturnsFalseWhenMemberAlreadyRestored() {
        when(memberMapper.purgeDeletedMember("m1")).thenReturn(0);

        assertFalse(memberService.purgeMember("m1"));
    }
}
