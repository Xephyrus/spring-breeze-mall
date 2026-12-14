package cn.breeze.modules.order.convert;

import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.member.entity.dos.MemberAddress;
import cn.breeze.modules.member.entity.dto.MemberAddressDTO;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.aftersale.entity.dto.AfterSaleDTO;
import cn.breeze.modules.order.cart.entity.dto.TradeDTO;
import cn.breeze.modules.order.cart.entity.vo.CartSkuVO;
import cn.breeze.modules.order.cart.entity.vo.CartVO;
import cn.breeze.modules.order.cart.entity.vo.FullDiscountVO;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderComplaint;
import cn.breeze.modules.order.order.entity.dos.OrderComplaintCommunication;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dos.OrderPackage;
import cn.breeze.modules.order.order.entity.dos.Receipt;
import cn.breeze.modules.order.order.entity.dos.StoreFlow;
import cn.breeze.modules.order.order.entity.dos.Trade;
import cn.breeze.modules.order.order.entity.dto.OrderComplaintDTO;
import cn.breeze.modules.order.order.entity.dto.OrderExportDTO;
import cn.breeze.modules.order.order.entity.dto.OrderExportDetailDTO;
import cn.breeze.modules.order.order.entity.dto.OrderReceiptDTO;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import cn.breeze.modules.order.order.entity.vo.OrderComplaintCommunicationVO;
import cn.breeze.modules.order.order.entity.vo.OrderComplaintVO;
import cn.breeze.modules.order.order.entity.vo.OrderInfoVO;
import cn.breeze.modules.order.order.entity.vo.OrderPackageVO;
import cn.breeze.modules.order.order.entity.vo.OrderVO;
import cn.breeze.modules.order.order.entity.vo.ReceiptVO;
import cn.breeze.modules.order.trade.entity.dos.OrderLog;
import cn.breeze.modules.order.trade.entity.vo.OrderLogVO;
import cn.breeze.modules.promotion.entity.dos.FullDiscount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 订单视图转换：实体 → VO。
 *
 * <p>VO 大多继承实体，构造器里做「复制父类字段 + 补充视图字段」。
 * 用 MapStruct 生成实现替代反射拷贝：
 * <ul>
 *   <li>字段改名/类型变化会在编译期暴露；</li>
 *   <li>VO 自己补充的字段（如订单商品列表）不参与映射，显式声明
 *       {@code unmappedTargetPolicy = IGNORE} 并在此说明。</li>
 * </ul>
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderConvertMapper {

    /** 静态实例：VO 构造器里直接调用，不引入 Spring 依赖 */
    OrderConvertMapper INSTANCE = Mappers.getMapper(OrderConvertMapper.class);

    /**
     * 订单实体 → 订单视图。
     *
     * @param order  订单
     * @param target 目标视图
     */
    void copyOrder(Order order, @MappingTarget OrderVO target);

    /**
     * 订单实体 → 订单详情视图。
     *
     * @param order  订单
     * @param target 目标视图
     */
    void copyOrderInfo(Order order, @MappingTarget OrderInfoVO target);

    /**
     * 投诉实体 → 投诉视图。
     *
     * @param complaint 投诉
     * @param target    目标视图
     */
    void copyComplaint(OrderComplaint complaint, @MappingTarget OrderComplaintVO target);

    /**
     * 包裹实体 → 包裹视图。
     *
     * @param orderPackage 包裹
     * @param target       目标视图
     */
    void copyPackage(OrderPackage orderPackage, @MappingTarget OrderPackageVO target);
    /**
     * 收货地址 → 交易单。
     *
     * @param address 收货地址
     * @param target  目标交易单
     */
    void applyAddress(MemberAddress address, @MappingTarget Trade target);

    /**
     * 交易参数 → 交易单。
     *
     * @param tradeDTO 交易参数
     * @param target   目标交易单
     */
    void applyTrade(TradeDTO tradeDTO, @MappingTarget Trade target);

    /**
     * 价格明细 → 交易单。
     *
     * @param priceDetail 价格明细
     * @param target      目标交易单
     */
    void applyPriceDetail(PriceDetailDTO priceDetail, @MappingTarget Trade target);
    /**
     * 交易参数 → 订单。
     *
     * @param tradeDTO 交易参数
     * @param target   目标订单
     */
    void applyTradeDTO(TradeDTO tradeDTO, @MappingTarget Order target);

    /**
     * 购物车价格明细 → 订单。
     *
     * @param priceDetail 价格明细
     * @param target      目标订单
     */
    void applyCartPriceDetail(PriceDetailDTO priceDetail, @MappingTarget Order target);

    /**
     * 购物车 → 订单。
     *
     * @param cartVO 购物车
     * @param target 目标订单
     */
    void applyCartVO(CartVO cartVO, @MappingTarget Order target);
    /**
     * 商品 SKU → 订单明细。
     *
     * @param goodsSku 商品 SKU
     * @param target   目标明细
     */
    void applyGoodsSku(GoodsSku goodsSku, @MappingTarget OrderItem target);

    /**
     * 购物车价格明细 → 订单明细。
     *
     * @param priceDetail 价格明细
     * @param target      目标明细
     */
    void applyItemPriceDetail(PriceDetailDTO priceDetail, @MappingTarget OrderItem target);

    /**
     * 购物车 SKU → 订单明细。
     *
     * @param cartSkuVO 购物车 SKU
     * @param target    目标明细
     */
    void applyCartSkuVO(CartSkuVO cartSkuVO, @MappingTarget OrderItem target);
    /**
     * 订单明细 → 店铺流水。
     *
     * @param item   订单明细
     * @param target 目标流水
     */
    void applyOrderItem(OrderItem item, @MappingTarget StoreFlow target);

    /**
     * 售后参数 → 售后单。
     *
     * @param dto    售后参数
     * @param target 目标售后单
     */
    void applyAfterSaleDTO(AfterSaleDTO dto, @MappingTarget AfterSale target);

    /**
     * 投诉参数 → 投诉单。
     *
     * @param dto    投诉参数
     * @param target 目标投诉单
     */
    void applyComplaintDTO(OrderComplaintDTO dto, @MappingTarget OrderComplaint target);

    /**
     * 商品 SKU → 赠品明细（保留 id/sn 由调用方设置）。
     *
     * @param sku    商品 SKU
     * @param target 目标明细
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sn", ignore = true)
    void applyGiftSku(GoodsSku sku, @MappingTarget OrderItem target);

    /**
     * 价格明细 → 赠品明细（保留 id 由调用方设置）。
     *
     * @param priceDetail 价格明细
     * @param target      目标明细
     */
    @Mapping(target = "id", ignore = true)
    void applyGiftPriceDetail(PriceDetailDTO priceDetail, @MappingTarget OrderItem target);

    /**
     * 订单覆盖复制（拼团匿名单场景：保留 id/sn）。
     *
     * @param source 源订单
     * @param target 目标订单
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sn", ignore = true)
    void copyOrderOverwrite(Order source, @MappingTarget Order target);

    /**
     * 订单导出参数 → 导出明细。
     *
     * @param source 导出参数
     * @param target 导出明细
     */
    void copyOrderExport(OrderExportDTO source, @MappingTarget OrderExportDetailDTO target);

    /**
     * 收货地址 → 订单。
     *
     * @param dto    收货地址
     * @param target 目标订单
     */
    void applyMemberAddress(MemberAddressDTO dto, @MappingTarget Order target);

    /**
     * 满减活动 → 满减视图。
     *
     * @param fullDiscount 满减活动
     * @param target       目标视图
     */
    void copyFullDiscount(FullDiscount fullDiscount, @MappingTarget FullDiscountVO target);
    /**
     * 发票视图 → 发票实体。
     *
     * @param vo     发票视图
     * @param target 目标实体
     */
    void copyReceipt(ReceiptVO vo, @MappingTarget Receipt target);

    /**
     * 订单覆盖复制（满赠子单场景：忽略 id）。
     *
     * @param source 源订单
     * @param target 目标订单
     */
    @Mapping(target = "id", ignore = true)
    void applyOrderFromOrder(Order source, @MappingTarget Order target);

    /**
     * 价格明细 → 订单（忽略 id）。
     *
     * @param priceDetail 价格明细
     * @param target      目标订单
     */
    @Mapping(target = "id", ignore = true)
    void applyPriceToOrder(PriceDetailDTO priceDetail, @MappingTarget Order target);
    /**
     * 投诉视图 → 投诉实体（更新场景）。
     *
     * @param vo 投诉视图
     * @return 投诉实体
     */
    OrderComplaint toComplaint(OrderComplaintVO vo);
    /**
     * 投诉沟通视图 → 投诉沟通实体。
     *
     * @param vo 投诉沟通视图
     * @return 投诉沟通实体
     */
    OrderComplaintCommunication toComplaintCommunication(OrderComplaintCommunicationVO vo);
    /**
     * 发票实体 → 发票展示对象。
     *
     * @param receipt 发票实体
     * @return 发票展示对象
     */
    OrderReceiptDTO toOrderReceiptDTO(Receipt receipt);
    /**
     * 订单日志 → 视图。
     *
     * @param orderLog 订单日志
     * @return 日志视图
     */
    OrderLogVO toOrderLogVO(OrderLog orderLog);
}
