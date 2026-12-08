package cn.lili.modules.member.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.modules.member.entity.dos.Member;
import cn.lili.modules.member.entity.dos.MemberReceipt;
import cn.lili.modules.member.entity.vo.MemberReceiptAddVO;
import cn.lili.modules.member.mapper.MemberReceiptMapper;
import cn.lili.modules.member.repository.MemberReceiptRepository;
import cn.lili.modules.member.service.MemberService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 发票默认标记测试。
 *
 * <p>回归 V34 的缺陷：设置默认发票时原来写的是
 * {@code this.update(new UpdateWrapper<MemberReceipt>().eq("member_id", memberId))}——
 * 没有任何 {@code set(...)}，MyBatis-Plus 会拼出 {@code UPDATE ... SET  WHERE ...}，
 * MySQL 语法错误。这里锁住「先清其他、再写当前」的行为。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
class MemberReceiptDefaultTest {

    private static final String MEMBER_ID = "M-1";

    private final MemberReceiptMapper receiptMapper = mock(MemberReceiptMapper.class);

    private final MemberReceiptRepository repository = mock(MemberReceiptRepository.class);

    private final MemberService memberService = mock(MemberService.class);

    private final MemberReceiptServiceImpl service = new MemberReceiptServiceImpl(memberService, repository);

    /**
     * 装配存储层并让会员查询命中样本数据。
     */
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "baseMapper", receiptMapper);
        Member member = new Member();
        member.setId(MEMBER_ID);
        member.setUsername("buyer");
        when(memberService.getById(MEMBER_ID)).thenReturn(member);
    }

    /**
     * 新增发票且设为默认：先把同会员其他发票置为非默认，再把当前发票标为默认。
     */
    @Test
    void addMemberReceiptWithDefaultClearsOtherReceipts() {
        when(repository.listByMemberId(MEMBER_ID)).thenReturn(List.of(existingReceipt("R-old")));
        when(receiptMapper.insert(org.mockito.ArgumentMatchers.<MemberReceipt>any()))
                .thenReturn(1);

        MemberReceiptAddVO vo = receiptVo(null, "新抬头", 1);
        assertThat(service.addMemberReceipt(vo, MEMBER_ID)).isTrue();

        // 关键在于：这条更新必须带 set，否则线上就是 SQL 语法错误
        verify(repository).clearOtherDefault(MEMBER_ID, null);
        verify(receiptMapper).insert(org.mockito.ArgumentMatchers.<MemberReceipt>argThat(r -> r.getIsDefault() == 1));
    }

    /**
     * 新增第一张发票：直接标为默认，不需要清理其他发票。
     */
    @Test
    void addFirstMemberReceiptBecomesDefaultWithoutClearing() {
        when(repository.listByMemberId(MEMBER_ID)).thenReturn(List.of());
        when(receiptMapper.insert(org.mockito.ArgumentMatchers.<MemberReceipt>any()))
                .thenReturn(1);

        assertThat(service.addMemberReceipt(receiptVo(null, "首张抬头", 0), MEMBER_ID))
                .isTrue();

        verify(repository, never()).clearOtherDefault(any(), any());
        verify(receiptMapper).insert(org.mockito.ArgumentMatchers.<MemberReceipt>argThat(r -> r.getIsDefault() == 1));
    }

    /**
     * 编辑发票且设为默认：清理其他发票时必须排除当前这张，否则会把刚设的默认标记清掉。
     */
    @Test
    void editMemberReceiptWithDefaultExcludesCurrentReceipt() {
        MemberReceipt stored = existingReceipt("R-1");
        when(receiptMapper.selectById("R-1")).thenReturn(stored);
        when(repository.listByMemberAndTitleExcluding(MEMBER_ID, "改后抬头", "R-1")).thenReturn(List.of());
        when(receiptMapper.updateById(org.mockito.ArgumentMatchers.<MemberReceipt>any()))
                .thenReturn(1);

        assertThat(service.editMemberReceipt(receiptVo("R-1", "改后抬头", 1), MEMBER_ID))
                .isTrue();

        verify(repository).clearOtherDefault(MEMBER_ID, "R-1");
        verify(receiptMapper)
                .updateById(org.mockito.ArgumentMatchers.<MemberReceipt>argThat(r -> r.getIsDefault() == 1));
    }

    /**
     * 编辑发票但不设为默认：不动其他发票的默认标记。
     */
    @Test
    void editMemberReceiptWithoutDefaultKeepsOtherDefaults() {
        when(receiptMapper.selectById("R-1")).thenReturn(existingReceipt("R-1"));
        when(repository.listByMemberAndTitleExcluding(MEMBER_ID, "改后抬头", "R-1")).thenReturn(List.of());
        when(receiptMapper.updateById(org.mockito.ArgumentMatchers.<MemberReceipt>any()))
                .thenReturn(1);

        assertThat(service.editMemberReceipt(receiptVo("R-1", "改后抬头", 0), MEMBER_ID))
                .isTrue();

        verify(repository, never()).clearOtherDefault(any(), any());
    }

    private MemberReceipt existingReceipt(String id) {
        MemberReceipt receipt = new MemberReceipt();
        receipt.setId(id);
        receipt.setMemberId(MEMBER_ID);
        receipt.setReceiptTitle("旧抬头");
        receipt.setIsDefault(0);
        return receipt;
    }

    private MemberReceiptAddVO receiptVo(String id, String title, Integer isDefault) {
        MemberReceiptAddVO vo = new MemberReceiptAddVO();
        vo.setId(id);
        vo.setReceiptTitle(title);
        vo.setReceiptContent("明细");
        vo.setReceiptType("PERSONAL");
        vo.setIsDefault(isDefault);
        return vo;
    }
}
