package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberAddress;
import cn.breeze.modules.member.mapper.MemberAddressMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * MemberAddress 数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberAddressRepository {

    private final MemberAddressMapper memberAddressMapper;

    /**
     * 按会员分页查收货地址。
     *
     * @param page     分页参数
     * @param memberId 会员主键
     * @return 分页结果
     */
    public IPage<MemberAddress> pageByMember(IPage<MemberAddress> page, String memberId) {
        return memberAddressMapper.selectPage(
                page, new LambdaQueryWrapper<MemberAddress>().eq(MemberAddress::getMemberId, memberId));
    }

    /**
     * 按主键查地址（管理端/超管，不限定会员）。
     *
     * @param id 地址主键
     * @return 地址（不存在时为空）
     */
    public Optional<MemberAddress> findById(String id) {
        return Optional.ofNullable(
                memberAddressMapper.selectOne(new LambdaQueryWrapper<MemberAddress>().eq(MemberAddress::getId, id)));
    }

    /**
     * 按主键 + 会员查地址（买家端，防越权）。
     *
     * @param id       地址主键
     * @param memberId 会员主键
     * @return 地址（不存在或不属于该会员时为空）
     */
    public Optional<MemberAddress> findByIdAndMember(String id, String memberId) {
        return Optional.ofNullable(memberAddressMapper.selectOne(new LambdaQueryWrapper<MemberAddress>()
                .eq(MemberAddress::getMemberId, memberId)
                .eq(MemberAddress::getId, id)));
    }

    /**
     * 查会员的默认地址。
     *
     * @param memberId 会员主键
     * @return 地址（不存在时为空）
     */
    public Optional<MemberAddress> findDefaultByMember(String memberId) {
        return Optional.ofNullable(memberAddressMapper.selectOne(new LambdaQueryWrapper<MemberAddress>()
                .eq(MemberAddress::getMemberId, memberId)
                .eq(MemberAddress::getIsDefault, true)));
    }

    /**
     * 删除地址。
     *
     * @param id 地址主键
     * @return 影响行数
     */
    public int deleteById(String id) {
        return memberAddressMapper.delete(new LambdaQueryWrapper<MemberAddress>().eq(MemberAddress::getId, id));
    }

    /**
     * 把会员的全部地址置为非默认（设置新默认地址前调用）。
     *
     * @param memberId 会员主键
     * @return 影响行数
     */
    public int clearDefaultForMember(String memberId) {
        return memberAddressMapper.update(
                null,
                new LambdaUpdateWrapper<MemberAddress>()
                        .set(MemberAddress::getIsDefault, false)
                        .eq(MemberAddress::getMemberId, memberId));
    }

    /**
     * 按主键更新收货地址。
     *
     * @param memberAddress 地址
     * @return 是否成功
     */
    public boolean updateById(MemberAddress memberAddress) {
        return memberAddressMapper.updateById(memberAddress) > 0;
    }

    /**
     * 新增收货地址。
     *
     * @param memberAddress 地址
     * @return 是否成功
     */
    public boolean insert(MemberAddress memberAddress) {
        return memberAddressMapper.insert(memberAddress) > 0;
    }
}
