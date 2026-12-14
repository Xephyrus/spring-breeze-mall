package cn.breeze.modules.appointment.repository;

import cn.breeze.modules.appointment.entity.dos.AppointmentGoodsExt;
import cn.breeze.modules.appointment.entity.dos.AppointmentSlotStock;
import cn.breeze.modules.appointment.entity.dos.AppointmentSlotTemplate;
import cn.breeze.modules.appointment.mapper.AppointmentGoodsExtMapper;
import cn.breeze.modules.appointment.mapper.AppointmentSlotStockMapper;
import cn.breeze.modules.appointment.mapper.AppointmentSlotTemplateMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 预约商品配置与时段数据访问：商品预约扩展、时段模板、时段库存。
 *
 * @author Bulbasaur
 * @since 2026-12-08
 */
@Repository
@RequiredArgsConstructor
public class AppointmentGoodsConfigRepository {

    private final AppointmentGoodsExtMapper goodsExtMapper;

    private final AppointmentSlotTemplateMapper slotTemplateMapper;

    private final AppointmentSlotStockMapper slotStockMapper;

    /**
     * 按商品查未删除的预约扩展。
     *
     * @param goodsId 商品 ID
     * @return 预约扩展（不存在时为空）
     */
    public Optional<AppointmentGoodsExt> findActiveExtByGoodsId(String goodsId) {
        return Optional.ofNullable(goodsExtMapper.selectOne(new LambdaQueryWrapper<AppointmentGoodsExt>()
                .eq(AppointmentGoodsExt::getGoodsId, goodsId)
                .eq(AppointmentGoodsExt::getDeleteFlag, false)));
    }

    /**
     * 商品下未删除的时段模板，按排序号升序。
     *
     * @param goodsId 商品 ID
     * @return 模板列表
     */
    public List<AppointmentSlotTemplate> listActiveTemplatesByGoodsId(String goodsId) {
        return slotTemplateMapper.selectList(new LambdaQueryWrapper<AppointmentSlotTemplate>()
                .eq(AppointmentSlotTemplate::getGoodsId, goodsId)
                .eq(AppointmentSlotTemplate::getDeleteFlag, false)
                .orderByAsc(AppointmentSlotTemplate::getSortOrder));
    }

    /**
     * SKU 下启用的时段模板，按排序号升序。
     *
     * @param skuId SKU ID
     * @return 模板列表
     */
    public List<AppointmentSlotTemplate> listEnabledTemplatesBySkuId(String skuId) {
        return slotTemplateMapper.selectList(new LambdaQueryWrapper<AppointmentSlotTemplate>()
                .eq(AppointmentSlotTemplate::getSkuId, skuId)
                .eq(AppointmentSlotTemplate::getEnabled, true)
                .eq(AppointmentSlotTemplate::getDeleteFlag, false)
                .orderByAsc(AppointmentSlotTemplate::getSortOrder));
    }

    /**
     * 清空商品下的时段模板（保存时整体覆盖）。
     *
     * @param goodsId 商品 ID
     */
    public void deleteTemplatesByGoodsId(String goodsId) {
        slotTemplateMapper.delete(
                new LambdaQueryWrapper<AppointmentSlotTemplate>().eq(AppointmentSlotTemplate::getGoodsId, goodsId));
    }

    /**
     * SKU 在某天的未删除时段库存，按开始时间升序。
     *
     * @param skuId    SKU ID
     * @param slotDate 日期
     * @return 时段库存列表
     */
    public List<AppointmentSlotStock> listActiveSlotStocks(String skuId, Date slotDate) {
        return slotStockMapper.selectList(new LambdaQueryWrapper<AppointmentSlotStock>()
                .eq(AppointmentSlotStock::getSkuId, skuId)
                .eq(AppointmentSlotStock::getSlotDate, slotDate)
                .eq(AppointmentSlotStock::getDeleteFlag, false)
                .orderByAsc(AppointmentSlotStock::getSlotStartTime));
    }

    /**
     * 某个时段库存是否已存在（**不过滤删除标记**，避免与历史行冲突）。
     *
     * @param skuId          SKU ID
     * @param slotDate       日期
     * @param slotStartTime  开始时间
     * @param slotEndTime    结束时间
     * @return 存在返回 true
     */
    public boolean existsSlotStock(String skuId, Date slotDate, String slotStartTime, String slotEndTime) {
        Long count = slotStockMapper.selectCount(new LambdaQueryWrapper<AppointmentSlotStock>()
                .eq(AppointmentSlotStock::getSkuId, skuId)
                .eq(AppointmentSlotStock::getSlotDate, slotDate)
                .eq(AppointmentSlotStock::getSlotStartTime, slotStartTime)
                .eq(AppointmentSlotStock::getSlotEndTime, slotEndTime));
        return count != null && count > 0;
    }
}
