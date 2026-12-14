package cn.breeze.modules.im.convert;

import cn.breeze.modules.im.entity.dos.ImMessage;
import cn.breeze.modules.im.entity.dos.Seat;
import cn.breeze.modules.im.entity.dos.SeatSetting;
import cn.breeze.modules.im.entity.vo.ImMessageVO;
import cn.breeze.modules.im.entity.vo.SeatSettingVO;
import cn.breeze.modules.im.entity.vo.SeatVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * IM 域转换。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ImConvertMapper {

    /** 静态实例 */
    ImConvertMapper INSTANCE = Mappers.getMapper(ImConvertMapper.class);

    /**
     * 坐席实体 → 坐席视图（不含密码）。
     *
     * @param seat 坐席
     * @return 坐席视图
     */
    SeatVO toSeatVO(Seat seat);
    /**
     * IM 消息 → 视图。
     *
     * @param message 消息
     * @return 消息视图
     */
    ImMessageVO toImMessageVO(ImMessage message);
    /**
     * IM 会话 → 视图。
     *
     * @return 会话视图
     */
    /**
     * 坐席设置 → 视图。
     *
     * @param setting 设置
     * @return 视图
     */
    SeatSettingVO toSeatSettingVO(SeatSetting setting);
}
