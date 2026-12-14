package cn.breeze.modules.wxchannels.repository;

import cn.breeze.modules.wxchannels.entity.dos.WxChannelCategory;
import cn.breeze.modules.wxchannels.entity.dos.WxChannelOrder;
import cn.breeze.modules.wxchannels.entity.dos.WxChannelRefund;
import cn.breeze.modules.wxchannels.mapper.WxChannelCategoryMapper;
import cn.breeze.modules.wxchannels.mapper.WxChannelOrderMapper;
import cn.breeze.modules.wxchannels.mapper.WxChannelRefundMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 视频号（微信小店）数据访问。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * <p>注意：`WxChannelXxxSearchParams.queryWrapper()` 那几个方法**不在这里**——
 * 它们是「搜索参数 → Wrapper」的工厂，属 query-support。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class WxChannelRepository {

    private final WxChannelCategoryMapper wxChannelCategoryMapper;
    private final WxChannelOrderMapper wxChannelOrderMapper;
    private final WxChannelRefundMapper wxChannelRefundMapper;

    /**
     * 类目分页，创建时间倒序；状态为空时不过滤。
     *
     * @param page   分页参数
     * @param status 状态，可为空
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<WxChannelCategory> pageCategories(
            com.baomidou.mybatisplus.core.metadata.IPage<WxChannelCategory> page, String status) {
        return wxChannelCategoryMapper.selectPage(
                page,
                new LambdaQueryWrapper<WxChannelCategory>()
                        .eq(status != null && !status.isBlank(), WxChannelCategory::getStatus, status)
                        .orderByDesc(WxChannelCategory::getCreateTime));
    }

    /**
     * 查时间区间内未删除的视频号订单（概览统计用）。
     *
     * <p>`delete_flag = false` 必须带：视频号订单被删除后仍留在表里，
     * 不排除会把已删除订单的金额算进营收。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 订单列表
     */
    public List<WxChannelOrder> listOrdersInRange(Date start, Date end) {
        return wxChannelOrderMapper.selectList(new LambdaQueryWrapper<WxChannelOrder>()
                .between(WxChannelOrder::getCreateTime, start, end)
                .eq(WxChannelOrder::getDeleteFlag, false));
    }

    /**
     * 订单分页（创建时间倒序）。
     *
     * @param page   分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<WxChannelOrder> pageOrders(
            com.baomidou.mybatisplus.core.metadata.IPage<WxChannelOrder> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<WxChannelOrder> wrapper) {
        return wxChannelOrderMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查订单。
     *
     * @param id 主键
     * @return 订单（不存在时为空）
     */
    public java.util.Optional<WxChannelOrder> findOrderById(String id) {
        return java.util.Optional.ofNullable(wxChannelOrderMapper.selectById(id));
    }

    /**
     * 退款单分页（创建时间倒序）。
     *
     * @param page   分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<WxChannelRefund> pageRefunds(
            com.baomidou.mybatisplus.core.metadata.IPage<WxChannelRefund> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<WxChannelRefund> wrapper) {
        return wxChannelRefundMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查退款单。
     *
     * @param id 主键
     * @return 退款单（不存在时为空）
     */
    public java.util.Optional<WxChannelRefund> findRefundById(String id) {
        return java.util.Optional.ofNullable(wxChannelRefundMapper.selectById(id));
    }

    /**
     * 查时间区间内未删除的视频号退款单（概览统计用）。
     *
     * @param start 起始时间
     * @param end   结束时间
     * @return 退款单列表
     */
    public List<WxChannelRefund> listRefundsInRange(Date start, Date end) {
        return wxChannelRefundMapper.selectList(new LambdaQueryWrapper<WxChannelRefund>()
                .between(WxChannelRefund::getCreateTime, start, end)
                .eq(WxChannelRefund::getDeleteFlag, false));
    }

    /**
     * 批量新增类目申请（提审）。
     *
     * @param categories 类目申请列表
     * @return 是否全部成功
     */
    public boolean saveCategories(List<WxChannelCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return true;
        }
        int inserted = 0;
        for (WxChannelCategory category : categories) {
            inserted += wxChannelCategoryMapper.insert(category);
        }
        return inserted == categories.size();
    }

    /**
     * 按主键更新类目申请。
     *
     * @param category 类目申请
     * @return 是否成功
     */
    public boolean updateCategoryById(WxChannelCategory category) {
        return wxChannelCategoryMapper.updateById(category) > 0;
    }

    /**
     * 按主键删除类目申请。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteCategoryById(String id) {
        return wxChannelCategoryMapper.deleteById(id) > 0;
    }
}
