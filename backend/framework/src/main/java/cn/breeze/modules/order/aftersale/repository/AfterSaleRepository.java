package cn.breeze.modules.order.aftersale.repository;

import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.modules.order.aftersale.entity.dos.AfterSale;
import cn.breeze.modules.order.aftersale.entity.vo.AfterSaleVO;
import cn.breeze.modules.order.aftersale.mapper.AfterSaleMapper;
import cn.breeze.modules.order.trade.entity.enums.AfterSaleStatusEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 售后单数据访问。
 *
 * <p>**售后状态流转必须先拿行锁**：审核会真的发起退款，没有锁的话两个并发请求
 * （重复点击、重试）会各自读到 `APPLY` 并双双退款。`lockBySn` 的 `FOR UPDATE`
 * 就是这条防线，调用方必须处于事务中。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
@Repository
@RequiredArgsConstructor
public class AfterSaleRepository {

    private final AfterSaleMapper afterSaleMapper;

    /**
     * 按售后单号查（不加锁，仅用于只读展示）。
     *
     * @param sn 售后单号
     * @return 售后单（不存在时为 null）
     */
    public AfterSale findBySn(String sn) {
        return afterSaleMapper.selectOne(new LambdaQueryWrapper<AfterSale>().eq(AfterSale::getSn, sn));
    }

    /**
     * 按售后单号加行锁读取（`FOR UPDATE`），供状态流转使用。
     *
     * <p>必须在事务中调用，锁在事务结束时释放。
     *
     * @param sn 售后单号
     * @return 售后单（不存在时为 null）
     */
    public AfterSale lockBySn(String sn) {
        return afterSaleMapper.selectOne(
                new LambdaQueryWrapper<AfterSale>().eq(AfterSale::getSn, sn).last("FOR UPDATE"));
    }

    /**
     * 按售后单号更新（整实体非空字段）。
     *
     * @param sn        售后单号
     * @param afterSale 待更新实体
     * @return 影响行数
     */
    public int updateBySn(String sn, AfterSale afterSale) {
        return afterSaleMapper.update(afterSale, new LambdaUpdateWrapper<AfterSale>().eq(AfterSale::getSn, sn));
    }

    /**
     * 统计某订单商品项「历史有效售后」已占用的退款金额。
     *
     * <p>「有效」= 处于申请/通过/买家寄回/商家确认/待退款/已完成之一。
     * **已取消、已拒绝的不算**——否则买家一次取消再申请就会被判超退。
     *
     * @param orderItemSn        订单项编号
     * @param excludeAfterSaleSn 需排除的售后单号（审单时排除自身），可为空
     * @return 累计已占用金额
     */
    public double sumRefundedAmountByOrderItemSn(String orderItemSn, String excludeAfterSaleSn) {
        return sum(
                afterSaleMapper.selectList(activeQuery(excludeAfterSaleSn).eq(AfterSale::getOrderItemSn, orderItemSn)));
    }

    /**
     * 统计整笔订单「历史有效售后」已占用的退款金额。
     *
     * @param orderSn            订单编号
     * @param excludeAfterSaleSn 需排除的售后单号，可为空
     * @return 累计已占用金额
     */
    public double sumRefundedAmountByOrderSn(String orderSn, String excludeAfterSaleSn) {
        return sum(afterSaleMapper.selectList(activeQuery(excludeAfterSaleSn).eq(AfterSale::getOrderSn, orderSn)));
    }

    /**
     * 仍占用退款额度的状态。
     *
     * <p>与 `AfterSaleStatusEnum` 对齐：新增状态时必须同步这里，否则新状态的售后
     * 不占额度，买家可以重复申请。
     */
    private LambdaQueryWrapper<AfterSale> activeQuery(String excludeAfterSaleSn) {
        LambdaQueryWrapper<AfterSale> wrapper = new LambdaQueryWrapper<AfterSale>()
                .in(
                        AfterSale::getServiceStatus,
                        AfterSaleStatusEnum.APPLY.name(),
                        AfterSaleStatusEnum.PASS.name(),
                        AfterSaleStatusEnum.BUYER_RETURN.name(),
                        AfterSaleStatusEnum.SELLER_CONFIRM.name(),
                        AfterSaleStatusEnum.WAIT_REFUND.name(),
                        AfterSaleStatusEnum.COMPLETE.name());
        if (excludeAfterSaleSn != null && !excludeAfterSaleSn.isEmpty()) {
            wrapper.ne(AfterSale::getSn, excludeAfterSaleSn);
        }
        return wrapper;
    }

    /**
     * 累加金额：实际退款价优先，未实际退款时用申请价；非正数不计。
     */
    private double sum(List<AfterSale> list) {
        if (list == null || list.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (AfterSale a : list) {
            Double price = a.getActualRefundPrice() != null ? a.getActualRefundPrice() : a.getApplyRefundPrice();
            if (price != null && price > 0) {
                total = CurrencyUtil.add(total, price);
            }
        }
        return total;
    }

    /**
     * 按售后单号集合查（批量展示用）。
     *
     * @param sns 售后单号集合
     * @return 售后单列表
     */
    public List<AfterSale> listBySns(List<String> sns) {
        if (sns == null || sns.isEmpty()) {
            return List.of();
        }
        return afterSaleMapper.selectList(new LambdaQueryWrapper<AfterSale>().in(AfterSale::getSn, sns));
    }

    /**
     * 按会员查最近一单（可为空）。
     *
     * @param memberId 会员主键
     * @return 售后单（不存在时为空）
     */
    public Optional<AfterSale> findAnyByMember(String memberId) {
        return Optional.ofNullable(afterSaleMapper.selectOne(new LambdaQueryWrapper<AfterSale>()
                .eq(AfterSale::getMemberId, memberId)
                .last("LIMIT 1")));
    }

    /**
     * 店铺改名后同步更新售后单里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    public int renameStore(String storeId, String storeName) {
        return afterSaleMapper.update(
                null,
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<AfterSale>lambdaUpdate()
                        .eq(AfterSale::getStoreId, storeId)
                        .set(AfterSale::getStoreName, storeName));
    }

    /**
     * 售后分页（联表视图）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public com.baomidou.mybatisplus.core.metadata.IPage<AfterSaleVO> pageVO(
            com.baomidou.mybatisplus.core.metadata.IPage<AfterSaleVO> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<AfterSaleVO> wrapper) {
        return afterSaleMapper.queryByParams(page, wrapper);
    }

    /**
     * 按条件查询售后单。
     *
     * @param wrapper 查询条件
     * @return 售后单列表
     */
    public List<AfterSale> listMatching(com.baomidou.mybatisplus.core.conditions.Wrapper<AfterSale> wrapper) {
        return afterSaleMapper.selectList(wrapper);
    }

    /**
     * 按售后单号查详情 VO。
     *
     * @param sn 售后单号
     * @return 详情 VO
     */
    public AfterSaleVO findVOBySn(String sn) {
        return afterSaleMapper.getAfterSaleVO(sn);
    }

    /**
     * 新增售后单。
     *
     * @param afterSale 售后单
     * @return 是否成功
     */
    public boolean insert(AfterSale afterSale) {
        return afterSaleMapper.insert(afterSale) > 0;
    }
}
