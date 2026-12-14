package cn.breeze.modules.order.order.repository;

import cn.breeze.modules.order.order.entity.dos.Trade;
import cn.breeze.modules.order.order.mapper.TradeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 交易单数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class TradeRepository {

    private final TradeMapper tradeMapper;

    /**
     * 新增交易单。
     *
     * @param trade 交易单
     * @return 是否成功
     */
    public boolean insert(Trade trade) {
        return tradeMapper.insert(trade) > 0;
    }

    /**
     * 按交易单号查询交易单。
     *
     * @param sn 交易单号
     * @return 交易单（不存在时为空）
     */
    public java.util.Optional<Trade> findBySn(String sn) {
        return java.util.Optional.ofNullable(
                tradeMapper.selectOne(com.baomidou.mybatisplus.core.toolkit.Wrappers.<Trade>lambdaQuery()
                        .eq(Trade::getSn, sn)));
    }

    /**
     * 按主键更新交易单。
     *
     * @param trade 交易单
     * @return 是否成功
     */
    public boolean updateById(Trade trade) {
        return tradeMapper.updateById(trade) > 0;
    }

    /**
     * 按交易单号重算价格（下单后价格变动时同步）。
     *
     * @param tradeSn 交易单号
     */
    public void updateTradePrice(String tradeSn) {
        tradeMapper.updateTradePrice(tradeSn);
    }
}
