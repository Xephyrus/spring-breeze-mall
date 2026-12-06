package cn.lili.modules.im.convert;

import cn.lili.modules.im.entity.dos.Seat;
import cn.lili.modules.im.entity.vo.SeatVO;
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
}
