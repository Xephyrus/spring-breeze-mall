package cn.breeze.modules.live.convert;

import cn.breeze.modules.live.entity.dos.LiveBlock;
import cn.breeze.modules.live.entity.dos.LiveCoupon;
import cn.breeze.modules.live.entity.dos.LiveGoods;
import cn.breeze.modules.live.entity.dos.LiveMessage;
import cn.breeze.modules.live.entity.dos.LiveRoom;
import cn.breeze.modules.live.entity.dos.LiveUser;
import cn.breeze.modules.live.entity.vos.LiveBlockVO;
import cn.breeze.modules.live.entity.vos.LiveCouponVO;
import cn.breeze.modules.live.entity.vos.LiveGoodsVO;
import cn.breeze.modules.live.entity.vos.LiveMessageVO;
import cn.breeze.modules.live.entity.vos.LiveRoomDetailVO;
import cn.breeze.modules.live.entity.vos.LiveRoomVO;
import cn.breeze.modules.live.entity.vos.LiveUserVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 直播域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝；
 * 视图/DTO 由业务补充的字段不参与映射，故用 {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LiveConvertMapper {

    /** 静态实例 */
    LiveConvertMapper INSTANCE = Mappers.getMapper(LiveConvertMapper.class);

    /**
     * 直播间 → 直播间视图。
     *
     * @param liveRoom 直播间
     * @param target   目标视图
     */
    void copyLiveRoom(LiveRoom liveRoom, @MappingTarget LiveRoomVO target);

    /**
     * 直播间 → 直播间详情视图。
     *
     * @param liveRoom 直播间
     * @param target   目标视图
     */
    void copyLiveRoomDetail(LiveRoom liveRoom, @MappingTarget LiveRoomDetailVO target);
    /**
     * 直播间实体 → 直播间视图。
     *
     * @param liveRoom 直播间实体
     * @return 直播间视图
     */
    LiveRoomVO toLiveRoomVO(LiveRoom liveRoom);
    /**
     * 直播消息 → 视图。
     *
     * @param message 消息
     * @return 消息视图
     */
    LiveMessageVO toLiveMessageVO(LiveMessage message);

    /**
     * 直播商品 → 视图。
     *
     * @param goods 直播商品
     * @return 直播商品视图
     */
    LiveGoodsVO toLiveGoodsVO(LiveGoods goods);
    /**
     * 直播优惠券 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    LiveCouponVO toLiveCouponVO(LiveCoupon entity);

    /**
     * 直播用户 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    LiveUserVO toLiveUserVO(LiveUser entity);

    /**
     * 拉黑用户 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    LiveBlockVO toLiveBlockVO(LiveBlock entity);
}
