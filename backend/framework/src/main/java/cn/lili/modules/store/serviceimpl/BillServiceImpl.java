package cn.lili.modules.store.serviceimpl;

import cn.hutool.core.date.DateTime;
import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.common.utils.CurrencyUtil;
import cn.lili.common.utils.SnowFlake;
import cn.lili.modules.finance.service.FinanceExportService;
import cn.lili.modules.order.order.entity.enums.FlowTypeEnum;
import cn.lili.modules.order.order.service.StoreFlowService;
import cn.lili.modules.store.entity.dos.Bill;
import cn.lili.modules.store.entity.dto.BillSearchParams;
import cn.lili.modules.store.entity.enums.BillStatusEnum;
import cn.lili.modules.store.entity.vos.BillListVO;
import cn.lili.modules.store.entity.vos.StoreDetailVO;
import cn.lili.modules.store.mapper.BillMapper;
import cn.lili.modules.store.service.BillService;
import cn.lili.modules.store.service.StoreDetailService;
import cn.lili.modules.store.support.BillQuerySupport;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 结算单业务层实现
 * 详情与列表读取由独立查询组件提供，商家流水和导出服务不反向依赖本服务。
 *
 * @author Chopper
 * @since 2020/11/17 4:28 下午
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BillServiceImpl extends ServiceImpl<BillMapper, Bill> implements BillService {

    /**
     * 店铺详情
     */
    private final StoreDetailService storeDetailService;

    private final StoreFlowService storeFlowService;
    private final FinanceExportService financeExportService;
    private final BillQuerySupport billQueries;

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createBill(String storeId, Date startTime, DateTime endTime) {

        // 幂等：同一店铺 + 同一结算周期起点只允许存在一张结算单。
        // 定时任务和运营手工触发可能落在同一天（或进程在「建单」与「推进结算日」之间崩溃后重跑），
        // 没有这个检查会生成两张结算单，等于给商家结算两次。
        long existing = this.count(
                Wrappers.<Bill>lambdaQuery().eq(Bill::getStoreId, storeId).eq(Bill::getStartTime, startTime));
        if (existing > 0) {
            log.info("店铺[{}]结算周期起点[{}]已生成过结算单，跳过重复生成", storeId, startTime);
            return;
        }

        // 获取结算店铺
        StoreDetailVO store = storeDetailService.getStoreDetailVO(storeId);
        Bill bill = new Bill();

        /**
         * @TODO 结算单基础信息
         */
        bill.setStartTime(startTime);
        bill.setEndTime(endTime);
        bill.setBillStatus(BillStatusEnum.OUT.name());
        bill.setStoreId(storeId);
        bill.setStoreName(store.getStoreName());

        /**
         * @TODO 结算单基础信息
         */
        bill.setBankAccountName(store.getSettlementBankAccountName());
        bill.setBankAccountNumber(store.getSettlementBankAccountNum());
        bill.setBankCode(store.getSettlementBankJointName());
        bill.setBankName(store.getSettlementBankBranchName());

        // 店铺结算单号
        bill.setSn(SnowFlake.createStr("B"));

        // 结算金额初始化
        initBillPrice(bill, storeId, startTime, endTime);
        // 添加结算单
        this.save(bill);
    }

    /**
     * 结算单金额初始化
     *
     * @param bill      结算单
     * @param storeId   店铺ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     */
    private void initBillPrice(Bill bill, String storeId, Date startTime, DateTime endTime) {

        // 退款结算信息
        Bill refundBill = storeFlowService.getRefundBill(BillSearchParams.builder()
                .storeId(storeId)
                .flowType(FlowTypeEnum.REFUND.name())
                .startTime(startTime)
                .endTime(endTime)
                .build());
        // 店铺退款金额
        if (refundBill != null) {
            // 退单金额
            bill.setRefundPrice(refundBill.getRefundPrice() != null ? refundBill.getRefundPrice() : 0D);
            // 退单 平台服务费返还
            bill.setRefundCommissionPrice(
                    refundBill.getRefundCommissionPrice() != null ? refundBill.getRefundCommissionPrice() : 0D);
            // 退单 分销佣金返还
            bill.setDistributionRefundCommission(
                    refundBill.getDistributionRefundCommission() != null
                            ? refundBill.getDistributionRefundCommission()
                            : 0D);
            // 退单 平台优惠券补贴返还
            bill.setSiteCouponRefundCommission(
                    refundBill.getSiteCouponRefundCommission() != null
                            ? refundBill.getSiteCouponRefundCommission()
                            : 0D);
            // 退单 平台优惠券补贴返还
            bill.setPointRefundSettlementPrice(
                    refundBill.getPointRefundSettlementPrice() != null
                            ? refundBill.getPointRefundSettlementPrice()
                            : 0D);
            // 退单 砍价补贴返还
            bill.setBargainRefundSettlementPrice(
                    refundBill.getBargainRefundSettlementPrice() != null
                            ? refundBill.getBargainRefundSettlementPrice()
                            : 0D);
            bill.setGiftCardRefundSubsidy(
                    refundBill.getGiftCardRefundSubsidy() != null ? refundBill.getGiftCardRefundSubsidy() : 0D);
        }

        // 入账
        Bill orderBill = this.storeFlowService.getOrderBill(BillSearchParams.builder()
                .storeId(storeId)
                .flowType(FlowTypeEnum.PAY.name())
                .startTime(startTime)
                .endTime(endTime)
                .build());
        // 店铺入款结算金额

        if (orderBill != null) {
            // 结算周期内订单付款总金额
            bill.setOrderPrice(orderBill.getOrderPrice() != null ? orderBill.getOrderPrice() : 0D);
            // 平台收取佣金
            bill.setCommissionPrice(orderBill.getCommissionPrice() != null ? orderBill.getCommissionPrice() : 0D);
            // 分销返现支出
            bill.setDistributionCommission(
                    orderBill.getDistributionCommission() != null ? orderBill.getDistributionCommission() : 0D);
            // 平台优惠券补贴
            bill.setSiteCouponCommission(
                    orderBill.getSiteCouponCommission() != null ? orderBill.getSiteCouponCommission() : 0D);
            // 积分商品结算价格
            bill.setPointSettlementPrice(
                    orderBill.getPointSettlementPrice() != null ? orderBill.getPointSettlementPrice() : 0D);
            // 砍价商品结算价格
            bill.setBargainSettlementPrice(
                    orderBill.getBargainSettlementPrice() != null ? orderBill.getBargainSettlementPrice() : 0D);
            bill.setGiftCardSubsidy(orderBill.getGiftCardSubsidy() != null ? orderBill.getGiftCardSubsidy() : 0D);
        }
        // 最终结算金额=入款结算金额-退款结算金额
        // 周期内没有入款或没有退款时，汇总结果可能是 null：按 0 处理，否则整个结算单生成会 NPE
        double orderBillPrice = orderBill == null || orderBill.getBillPrice() == null ? 0D : orderBill.getBillPrice();
        double refundBillPrice =
                refundBill == null || refundBill.getBillPrice() == null ? 0D : refundBill.getBillPrice();
        Double finalPrice = CurrencyUtil.sub(orderBillPrice, refundBillPrice);
        // 店铺最终结算金额=最终结算金额
        bill.setBillPrice(finalPrice);
    }

    /**
     * 立即结算
     *
     * @param storeId
     * @param endTime 结束时间
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void immediatelyBill(String storeId, Long endTime) {

        //       Long now = DateUtil.getDateline();
        //       // TODO 需要获取真实店铺
        //       StoreDetailVO store = new StoreDetailVO();
        //       Long startTime = store.getLastBillTime().getTime();
        //
        //       store.setLastBillTime(new Date(now));
        ////     TODO   store.save 保存新的结束时间
        //
        //       //TODO 获取结算周期内的结算详情
        //       BillDTO billDTO = new BillDTO();
        //
        //       //如果没有需要结算单，那么就可以直接返回，也不需要保存新的结算单
        //       if (billDTO.getOrderPrice() == 0 && billDTO.getRefundPrice() == 0) {
        //           return;
        //       }
        //
        //       this.createBill(storeId, startTime, endTime);
    }

    /**
     * 委托公共查询组件分页读取结算单，保留原有筛选、排序及展示字段。
     *
     * @param billSearchParams 结算单筛选与分页参数
     * @return 结算单展示分页
     */
    @Override
    public IPage<BillListVO> billPage(BillSearchParams billSearchParams) {
        return billQueries.billPage(billSearchParams);
    }

    @Override
    public boolean check(String id) {
        Bill bill = this.getById(id);
        // 判断当前结算单状态为：出账
        if (!bill.getBillStatus().equals(BillStatusEnum.OUT.name())) {
            throw new ServiceException(ResultCode.BILL_CHECK_ERROR);
        }
        // 判断操作人员为商家
        if (!UserContext.getCurrentUser().getRole().equals(UserEnums.STORE)) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        // 条件更新：核对/完成是「读状态 → 改状态」，并发重复点击会双双通过检查
        return this.update(Wrappers.<Bill>lambdaUpdate()
                .eq(Bill::getId, id)
                .eq(Bill::getBillStatus, BillStatusEnum.OUT.name())
                .set(Bill::getBillStatus, BillStatusEnum.CHECK.name()));
    }

    @Override
    public boolean complete(String id) {
        Bill bill = this.getById(id);
        // 判断当前结算单状态为：已核对
        if (!bill.getBillStatus().equals(BillStatusEnum.CHECK.name())) {
            throw new ServiceException(ResultCode.BILL_COMPLETE_ERROR);
        }
        // 判断操作人员为后台管理员
        if (!UserContext.getCurrentUser().getRole().equals(UserEnums.MANAGER)) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        // 条件更新：只有「已核对」的结算单能被完成，重复请求第二次返回 false
        return this.update(Wrappers.<Bill>lambdaUpdate()
                .eq(Bill::getId, id)
                .eq(Bill::getBillStatus, BillStatusEnum.CHECK.name())
                .set(Bill::getPayTime, new Date())
                .set(Bill::getBillStatus, BillStatusEnum.COMPLETE.name()));
    }

    /**
     * 下载结算单 Excel，委托 {@link FinanceExportService} 统一导出（xlsx，含礼品卡等完整字段）。
     * 保持原有 URL 兼容，管理端与商家端 BillController 均调用此方法。
     */
    @Override
    public void download(HttpServletResponse response, String id) {
        financeExportService.exportBill(response, id);
    }
}
