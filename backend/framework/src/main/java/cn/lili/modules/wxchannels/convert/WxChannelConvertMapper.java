package cn.lili.modules.wxchannels.convert;

import cn.lili.modules.wxchannels.entity.dos.WxChannelCategory;
import cn.lili.modules.wxchannels.entity.dos.WxChannelGoods;
import cn.lili.modules.wxchannels.entity.dos.WxChannelOrder;
import cn.lili.modules.wxchannels.entity.dos.WxChannelRefund;
import cn.lili.modules.wxchannels.entity.vo.WxChannelCategoryVO;
import cn.lili.modules.wxchannels.entity.vo.WxChannelGoodsVO;
import cn.lili.modules.wxchannels.entity.vo.WxChannelOrderVO;
import cn.lili.modules.wxchannels.entity.vo.WxChannelRefundVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 视频号域转换。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WxChannelConvertMapper {

    /** 静态实例 */
    WxChannelConvertMapper INSTANCE = Mappers.getMapper(WxChannelConvertMapper.class);

    /**
     * 类目实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    WxChannelCategoryVO toCategoryVO(WxChannelCategory entity);

    /**
     * 商品实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    WxChannelGoodsVO toGoodsVO(WxChannelGoods entity);

    /**
     * 订单实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    WxChannelOrderVO toOrderVO(WxChannelOrder entity);

    /**
     * 退款实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    WxChannelRefundVO toRefundVO(WxChannelRefund entity);
}
