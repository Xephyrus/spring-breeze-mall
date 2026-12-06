package cn.lili.modules.live.convert;

import cn.lili.modules.live.entity.dos.LiveRoom;
import cn.lili.modules.live.entity.vos.LiveRoomDetailVO;
import cn.lili.modules.live.entity.vos.LiveRoomVO;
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
}
