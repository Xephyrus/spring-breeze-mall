package cn.lili.modules.order.convert;

import cn.lili.modules.order.order.entity.dos.Order;
import cn.lili.modules.order.order.entity.dos.OrderComplaint;
import cn.lili.modules.order.order.entity.dos.OrderPackage;
import cn.lili.modules.order.order.entity.vo.OrderComplaintVO;
import cn.lili.modules.order.order.entity.vo.OrderInfoVO;
import cn.lili.modules.order.order.entity.vo.OrderPackageVO;
import cn.lili.modules.order.order.entity.vo.OrderVO;
import org.mapstruct.Mapper;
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
}
