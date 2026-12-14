package cn.breeze.modules.distribution.repository;

import cn.breeze.modules.distribution.entity.dos.DistributionBankCard;
import cn.breeze.modules.distribution.mapper.DistributionBankCardMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 分销员银行卡数据访问。
 *
 * <p>同一分销员同时只能有一张默认卡，所以既有「查全部」，也有「是否存在默认卡」这类语义查询。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class DistributionBankCardRepository {

    private final DistributionBankCardMapper distributionBankCardMapper;

    /**
     * 查某分销员的全部银行卡。
     *
     * @param distributionId 分销员 ID
     * @return 银行卡列表
     */
    public List<DistributionBankCard> listByDistributionId(String distributionId) {
        return distributionBankCardMapper.selectList(Wrappers.<DistributionBankCard>lambdaQuery()
                .eq(DistributionBankCard::getDistributionId, distributionId));
    }

    /**
     * 统计某分销员的银行卡数量。
     *
     * @param distributionId 分销员 ID
     * @return 数量
     */
    public long countByDistributionId(String distributionId) {
        return distributionBankCardMapper.selectCount(Wrappers.<DistributionBankCard>lambdaQuery()
                .eq(DistributionBankCard::getDistributionId, distributionId));
    }

    /**
     * 判断该分销员是否已绑定过同一张卡号。
     *
     * @param distributionId 分销员 ID
     * @param cardNo         卡号
     * @return 是否已存在
     */
    public boolean existsByCardNo(String distributionId, String cardNo) {
        return distributionBankCardMapper.selectCount(Wrappers.<DistributionBankCard>lambdaQuery()
                        .eq(DistributionBankCard::getDistributionId, distributionId)
                        .eq(DistributionBankCard::getCardNo, cardNo))
                > 0;
    }

    /**
     * 判断某分销员是否已绑定过银行卡。
     *
     * @param distributionId 分销员 ID
     * @return 是否已有卡
     */
    public boolean hasAny(String distributionId) {
        return countByDistributionId(distributionId) > 0;
    }

    /**
     * 查该分销员最新绑定的一张卡（删除默认卡后继承默认用）。
     *
     * @param distributionId 分销员 ID
     * @return 银行卡（不存在时为空）
     */
    public Optional<DistributionBankCard> findLatest(String distributionId) {
        return Optional.ofNullable(distributionBankCardMapper.selectOne(Wrappers.<DistributionBankCard>lambdaQuery()
                .eq(DistributionBankCard::getDistributionId, distributionId)
                .orderByDesc(DistributionBankCard::getCreateTime)
                .last("LIMIT 1")));
    }

    /**
     * 判断某分销员是否已有默认银行卡。
     *
     * @param distributionId 分销员 ID
     * @return 是否存在默认卡
     */
    public boolean hasDefault(String distributionId) {
        return distributionBankCardMapper.selectCount(Wrappers.<DistributionBankCard>lambdaQuery()
                        .eq(DistributionBankCard::getDistributionId, distributionId)
                        .eq(DistributionBankCard::getIsDefault, true))
                > 0;
    }

    /**
     * 按主键查询银行卡。
     *
     * @param id 主键
     * @return 银行卡（不存在时为空）
     */
    public Optional<DistributionBankCard> findById(String id) {
        return Optional.ofNullable(distributionBankCardMapper.selectById(id));
    }

    /**
     * 新增银行卡。
     *
     * @param card 银行卡
     * @return 是否成功
     */
    public boolean insert(DistributionBankCard card) {
        return distributionBankCardMapper.insert(card) > 0;
    }

    /**
     * 按主键更新银行卡。
     *
     * @param card 银行卡
     * @return 是否成功
     */
    public boolean updateById(DistributionBankCard card) {
        return distributionBankCardMapper.updateById(card) > 0;
    }

    /**
     * 按主键删除银行卡。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return distributionBankCardMapper.deleteById(id) > 0;
    }

    /**
     * 把某分销员的默认卡标记清除（切默认卡前调用）。
     *
     * @param distributionId 分销员 ID
     * @return 受影响行数
     */
    public int clearDefault(String distributionId) {
        return distributionBankCardMapper.update(
                null,
                Wrappers.<DistributionBankCard>lambdaUpdate()
                        .eq(DistributionBankCard::getDistributionId, distributionId)
                        .set(DistributionBankCard::getIsDefault, false));
    }

    /**
     * 把指定银行卡标记为默认。
     *
     * @param id 主键
     * @return 受影响行数
     */
    public int markDefault(String id) {
        return distributionBankCardMapper.update(
                null,
                Wrappers.<DistributionBankCard>lambdaUpdate()
                        .eq(DistributionBankCard::getId, id)
                        .set(DistributionBankCard::getIsDefault, true));
    }
}
