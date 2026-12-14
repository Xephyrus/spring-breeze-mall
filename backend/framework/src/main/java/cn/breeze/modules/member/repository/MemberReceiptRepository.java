package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberReceipt;
import cn.breeze.modules.member.mapper.MemberReceiptMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * MemberReceipt 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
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

    /**
     * 把会员的其余发票全部置为非默认（设置新默认发票前调用）。
     *
     * <p>排除 {@code keepId}：编辑场景下当前发票自己也在这批数据里，
     * 不排除会把刚设的默认标记又清掉。新增场景没有主键，传 null 表示全部清。
     *
     * @param memberId 会员主键
     * @param keepId   需要保留默认标记的发票主键，新增时传 null
     * @return 影响行数
     */
    public int clearOtherDefault(String memberId, String keepId) {
        return memberReceiptMapper.update(
                null,
                new LambdaUpdateWrapper<MemberReceipt>()
                        .eq(MemberReceipt::getMemberId, memberId)
                        .ne(keepId != null, MemberReceipt::getId, keepId)
                        .set(MemberReceipt::getIsDefault, 0));
    }

    /**
     * 新增收货地址。
     *
     * @param receipt 地址
     * @return 是否成功
     */
    public boolean insert(MemberReceipt receipt) {
        return memberReceiptMapper.insert(receipt) > 0;
    }

    /**
     * 按主键查询收货地址。
     *
     * @param id 主键
     * @return 地址（不存在时为空）
     */
    public java.util.Optional<MemberReceipt> findById(String id) {
        return java.util.Optional.ofNullable(memberReceiptMapper.selectById(id));
    }

    /**
     * 按主键更新收货地址。
     *
     * @param receipt 地址
     * @return 是否成功
     */
    public boolean updateById(MemberReceipt receipt) {
        return memberReceiptMapper.updateById(receipt) > 0;
    }

    /**
     * 收货地址分页（条件由 VO 提供）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<MemberReceipt> pageMatching(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberReceipt> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberReceipt> wrapper) {
        return memberReceiptMapper.selectPage(page, wrapper);
    }
}
