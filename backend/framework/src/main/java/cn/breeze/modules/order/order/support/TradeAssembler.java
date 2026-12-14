package cn.breeze.modules.order.order.support;

import cn.breeze.modules.member.entity.dos.MemberAddress;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.order.order.entity.dos.Trade;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import cn.breeze.modules.order.order.entity.enums.PayStatusEnum;

/**
 * 交易装配：把 {@link TradeDTO} 的多段来源（收货地址、交易信息、价格明细）合并成 {@link Trade}。
 *
 * <p>原来这些合并写在 {@code Trade(TradeDTO)} 构造器里，用三次反射拷贝完成。
 * 现在改为显式装配：
 * <ul>
 *   <li>{@link Trade} 保持纯数据（不再依赖转换层）；</li>
 *   <li>MapStruct 生成的字段级赋值替代反射，字段改名会在编译期暴露；</li>
 *   <li>合并顺序与原实现一致：地址 → 交易 → 价格（后者覆盖前者）。</li>
 * </ul>
 *
 * @author Bulishi
 */
public final class TradeAssembler {

    private TradeAssembler() {}

    /**
     * 由交易参数装配交易单。
     *
     * @param tradeDTO 交易参数
     * @return 交易单
     */
    public static Trade create(TradeDTO tradeDTO) {
        Trade trade = new Trade();
        String originId = trade.getId();
        MemberAddress memberAddress = tradeDTO.getMemberAddress();
        if (memberAddress != null) {
            OrderConvertMapper.INSTANCE.applyAddress(memberAddress, trade);
            trade.setConsigneeMobile(memberAddress.getMobile());
            trade.setConsigneeName(memberAddress.getName());
        }
        OrderConvertMapper.INSTANCE.applyTrade(tradeDTO, trade);
        PriceDetailDTO priceDetail = tradeDTO.getPriceDetailDTO();
        if (priceDetail != null) {
            OrderConvertMapper.INSTANCE.applyPriceDetail(priceDetail, trade);
        }
        trade.setPayStatus(PayStatusEnum.UNPAID.name());
        trade.setId(originId);
        return trade;
    }
}
