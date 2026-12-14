package cn.breeze.modules.order.order.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.order.entity.dos.Receipt;
import cn.breeze.modules.order.order.entity.dto.OrderReceiptDTO;
import cn.breeze.modules.order.order.entity.dto.ReceiptInvoicingDTO;
import cn.breeze.modules.order.order.entity.dto.ReceiptSearchParams;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 发票业务层
 *
 * @author Bulbasaur
 * @since 2020/11/17 7:37 下午
 */
public interface ReceiptService {

    /**
     * 按主键更新发票。
     *
     * @param receipt 发票
     * @return 是否成功
     */
    boolean updateById(Receipt receipt);

    /**
     * 按主键查询发票。
     *
     * @param id 主键
     * @return 发票，不存在时返回 null
     */
    Receipt getById(String id);

    /**
     * 店铺改名后同步更新发票里的店铺名称。
     *
     * @param storeId   店铺 ID
     * @param storeName 新店铺名
     * @return 受影响行数
     */
    int renameStore(String storeId, String storeName);

    /**
     * 批量保存发票（下单时按订单明细开票）。
     *
     * @param receipts 发票列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<Receipt> receipts);

    /**
     * 根据条件获取发票信息列表
     *
     * @param searchParams 发票查询参数
     * @param pageVO       分页参数
     * @return 发票信息列表
     */
    IPage<OrderReceiptDTO> getReceiptData(ReceiptSearchParams searchParams, PageVO pageVO);

    /**
     * 根据订单编号获取发票信息
     *
     * @param orderSn 订单编号
     * @return 发票
     */
    Receipt getByOrderSn(String orderSn);

    /**
     * 获取发票详情
     *
     * @param id 发票id
     * @return 发票详情
     */
    Receipt getDetail(String id);

    /**
     * 保存发票
     *
     * @param receipt 发票信息
     * @return 是否保存成功
     */
    Receipt saveReceipt(Receipt receipt);

    /**
     * 开具发票
     *
     * @param receiptId 发票id
     * @param receiptInvoicingDTO 开票参数
     * @return
     */
    Receipt invoicing(String receiptId, ReceiptInvoicingDTO receiptInvoicingDTO);
}
