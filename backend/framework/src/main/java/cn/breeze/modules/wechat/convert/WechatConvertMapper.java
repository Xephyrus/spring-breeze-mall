package cn.breeze.modules.wechat.convert;

import cn.breeze.modules.order.order.entity.vo.OrderSimpleVO;
import cn.breeze.modules.wechat.entity.dos.WechatMPMessage;
import cn.breeze.modules.wechat.entity.dos.WechatMessage;
import cn.breeze.modules.wechat.entity.dos.WechatOrderSyncLog;
import cn.breeze.modules.wechat.entity.vo.WechatMPMessageVO;
import cn.breeze.modules.wechat.entity.vo.WechatMessageVO;
import cn.breeze.modules.wechat.entity.vo.WechatOrderSyncLogVO;
import cn.breeze.modules.wechat.entity.vo.WechatOrderVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 微信域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WechatConvertMapper {

    /** 静态实例 */
    WechatConvertMapper INSTANCE = Mappers.getMapper(WechatConvertMapper.class);

    /**
     * 订单 → 微信订单视图。
     *
     * @param order  订单简单视图
     * @param target 目标视图
     */
    void copyWechatOrder(OrderSimpleVO order, @MappingTarget WechatOrderVO target);
    /**
     * 订阅消息实体 → 视图。
     *
     * @param message 订阅消息
     * @return 订阅消息视图
     */
    WechatMPMessageVO toWechatMPMessageVO(WechatMPMessage message);
    /**
     * 微信消息模板 → 视图。
     *
     * @param message 模板
     * @return 模板视图
     */
    WechatMessageVO toWechatMessageVO(WechatMessage message);
    /**
     * 微信订单同步日志 → 视图。
     *
     * @param log 日志
     * @return 视图
     */
    WechatOrderSyncLogVO toWechatOrderSyncLogVO(WechatOrderSyncLog log);
}
