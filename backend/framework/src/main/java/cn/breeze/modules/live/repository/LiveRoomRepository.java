package cn.breeze.modules.live.repository;

import cn.breeze.modules.live.entity.dos.LiveRoom;
import cn.breeze.modules.live.mapper.LiveRoomMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 直播间数据访问。
 *
 * <p>开播/关播都是**条件更新**（CAS）：并发调用只有一次会成功，返回 false 表示状态已被别人改过。
 * 调用方拿到 false 必须抛错而不是继续发消息，否则会重复推送开播/结束通知。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class LiveRoomRepository {

    private final LiveRoomMapper liveRoomMapper;

    /**
     * 开播：仅当当前不是「直播中」时改成「直播中」。
     *
     * @param liveRoomId 直播间主键
     * @param living     直播中状态
     * @return true 表示本次抢到开播权
     */
    public boolean markLiving(String liveRoomId, String living) {
        return liveRoomMapper.update(
                        null,
                        new LambdaUpdateWrapper<LiveRoom>()
                                .eq(LiveRoom::getId, liveRoomId)
                                .ne(LiveRoom::getLiveStatus, living)
                                .set(LiveRoom::getLiveStatus, living))
                > 0;
    }

    /**
     * 关播：仅当当前是「直播中」时改成「已结束」，并一次性写入统计数据。
     *
     * <p>结束时间与统计值必须和状态在**同一条 SQL** 里落库：分两步写会出现
     * 「状态已结束但观看人数还是旧值」的窗口，前端立刻拉取就会看到 0。
     *
     * @param liveRoomId          直播间主键
     * @param living              直播中状态
     * @param ended               已结束状态
     * @param endTime             结束时间
     * @param actualViewNumber    实际观看人数
     * @param commentPeopleNumber 评论人数
     * @param totalComments       评论数
     * @return true 表示本次抢到关播权
     */
    public boolean markEnded(
            String liveRoomId,
            String living,
            String ended,
            Date endTime,
            Long actualViewNumber,
            Integer commentPeopleNumber,
            Integer totalComments) {
        return liveRoomMapper.update(
                        null,
                        new LambdaUpdateWrapper<LiveRoom>()
                                .eq(LiveRoom::getId, liveRoomId)
                                .eq(LiveRoom::getLiveStatus, living)
                                .set(LiveRoom::getLiveStatus, ended)
                                .set(LiveRoom::getEndTime, endTime)
                                .set(LiveRoom::getActualViewNumber, actualViewNumber)
                                .set(LiveRoom::getCommentPeopleNumber, commentPeopleNumber)
                                .set(LiveRoom::getTotalComments, totalComments))
                > 0;
    }

    /**
     * 分页查询直播间（条件由 DTO 的 queryWrapper 提供）。
     *
     * @param page 分页参数
     * @param dto  查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<LiveRoom> pageRooms(
            com.baomidou.mybatisplus.core.metadata.IPage<LiveRoom> page,
            cn.breeze.modules.live.entity.dto.LiveRoomSearchDTO dto) {
        return liveRoomMapper.selectPage(page, dto.getQueryWrapper());
    }

    /**
     * 按条件查询直播间列表。
     *
     * @param dto 查询条件
     * @return 直播间列表
     */
    public java.util.List<LiveRoom> listRooms(cn.breeze.modules.live.entity.dto.LiveRoomSearchDTO dto) {
        return liveRoomMapper.selectList(dto.getQueryWrapper());
    }

    /**
     * 新增直播间。
     *
     * @param liveRoom 直播间
     * @return 是否成功
     */
    public boolean insert(LiveRoom liveRoom) {
        return liveRoomMapper.insert(liveRoom) > 0;
    }

    /**
     * 按主键更新直播间。
     *
     * @param liveRoom 直播间
     * @return 是否成功
     */
    public boolean updateById(LiveRoom liveRoom) {
        return liveRoomMapper.updateById(liveRoom) > 0;
    }

    /**
     * 按主键查询直播间。
     *
     * @param id 主键
     * @return 直播间（不存在时为空）
     */
    public java.util.Optional<LiveRoom> findById(String id) {
        return java.util.Optional.ofNullable(liveRoomMapper.selectById(id));
    }

    /**
     * 按主键删除直播间。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return liveRoomMapper.deleteById(id) > 0;
    }
}
