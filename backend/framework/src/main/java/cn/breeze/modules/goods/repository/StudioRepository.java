package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.Studio;
import cn.breeze.modules.goods.mapper.StudioMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 直播间数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class StudioRepository {

    private final StudioMapper studioMapper;

    /**
     * 按微信直播间号查直播间。
     *
     * @param roomId 直播间号
     * @return 直播间（不存在时为空）
     */
    public Optional<Studio> findByRoomId(Integer roomId) {
        return Optional.ofNullable(
                studioMapper.selectOne(new LambdaQueryWrapper<Studio>().eq(Studio::getRoomId, roomId)));
    }

    /**
     * 直播间分页：可选「是否推荐」「状态」「店铺」过滤，按创建时间倒序。
     *
     * @param page      分页参数
     * @param recommend 是否推荐，null 不参与过滤
     * @param status    直播状态，空不参与过滤
     * @param storeId   店铺 ID，null 不参与过滤（平台端）
     * @return 分页结果
     */
    public IPage<Studio> pageStudios(IPage<Studio> page, Integer recommend, String status, String storeId) {
        QueryWrapper<Studio> wrapper = new QueryWrapper<Studio>()
                .eq(recommend != null, "recommend", true)
                .eq(status != null && !status.isBlank(), "status", status)
                .eq(storeId != null, "store_id", storeId)
                .orderByDesc("create_time");
        return studioMapper.selectPage(page, wrapper);
    }

    /**
     * 更新直播状态（开播/关播消息驱动）。
     *
     * @param id     直播间主键
     * @param status 状态
     * @return 影响行数
     */
    public int updateStatus(String id, String status) {
        return studioMapper.update(
                null, new LambdaUpdateWrapper<Studio>().eq(Studio::getId, id).set(Studio::getStatus, status));
    }

    /**
     * 设置/取消推荐。
     *
     * @param id        直播间主键
     * @param recommend 是否推荐
     * @return 影响行数
     */
    public int updateRecommend(String id, boolean recommend) {
        return studioMapper.update(
                null, new LambdaUpdateWrapper<Studio>().eq(Studio::getId, id).set(Studio::isRecommend, recommend));
    }

    /**
     * 新增直播间。
     *
     * @param studio 直播间
     * @return 是否成功
     */
    public boolean insert(Studio studio) {
        return studioMapper.insert(studio) > 0;
    }

    /**
     * 按主键查询直播间。
     *
     * @param id 主键
     * @return 直播间（不存在时为空）
     */
    public java.util.Optional<Studio> findById(String id) {
        return java.util.Optional.ofNullable(studioMapper.selectById(id));
    }

    /**
     * 按主键更新直播间。
     *
     * @param studio 直播间
     * @return 是否成功
     */
    public boolean updateById(Studio studio) {
        return studioMapper.updateById(studio) > 0;
    }
}
