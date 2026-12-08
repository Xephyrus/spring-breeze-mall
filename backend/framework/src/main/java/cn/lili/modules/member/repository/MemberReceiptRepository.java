package cn.lili.modules.member.repository;

import cn.lili.modules.member.entity.dos.MemberReceipt;
import cn.lili.modules.member.mapper.MemberReceiptMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * MemberReceipt 数据访问。
 *
 * <p>约定见 {@code cn.lili.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberReceiptRepository {

    private final MemberReceiptMapper memberReceiptMapper;

    /**
     * 按会员 + 抬头查发票（新增时的重名校验）。
     *
     * @param memberId     会员主键
     * @param receiptTitle 发票抬头
     * @return 发票列表
     */
    public List<MemberReceipt> listByMemberAndTitle(String memberId, String receiptTitle) {
        return memberReceiptMapper.selectList(new LambdaQueryWrapper<MemberReceipt>()
                .eq(MemberReceipt::getMemberId, memberId)
                .eq(MemberReceipt::getReceiptTitle, receiptTitle));
    }

    /**
     * 按会员 + 抬头查发票，排除指定主键（编辑时的重名校验）。
     *
     * @param memberId     会员主键
     * @param receiptTitle 发票抬头
     * @param excludeId    需要排除的发票主键
     * @return 发票列表
     */
    public List<MemberReceipt> listByMemberAndTitleExcluding(String memberId, String receiptTitle, String excludeId) {
        return memberReceiptMapper.selectList(new LambdaQueryWrapper<MemberReceipt>()
                .eq(MemberReceipt::getMemberId, memberId)
                .eq(MemberReceipt::getReceiptTitle, receiptTitle)
                .ne(MemberReceipt::getId, excludeId));
    }

    /**
     * 查会员的全部发票。
     *
     * @param memberId 会员主键
     * @return 发票列表
     */
    public List<MemberReceipt> listByMemberId(String memberId) {
        return memberReceiptMapper.selectList(
                new LambdaQueryWrapper<MemberReceipt>().eq(MemberReceipt::getMemberId, memberId));
    }
}
