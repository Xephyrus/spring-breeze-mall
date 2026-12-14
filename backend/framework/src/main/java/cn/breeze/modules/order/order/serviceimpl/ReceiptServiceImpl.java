package cn.breeze.modules.order.order.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.order.order.entity.dos.Receipt;
import cn.breeze.modules.order.order.entity.dto.OrderReceiptDTO;
import cn.breeze.modules.order.order.entity.dto.ReceiptInvoicingDTO;
import cn.breeze.modules.order.order.entity.dto.ReceiptSearchParams;
import cn.breeze.modules.order.order.service.ReceiptService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.stereotype.Service;

/**
 * 发票业务层实现
 *
 * @author Bulbasaur
 * @since 2020/11/17 7:38 下午
 */
@Service
@lombok.RequiredArgsConstructor
public class ReceiptServiceImpl implements ReceiptService {

    private final cn.breeze.modules.order.order.repository.ReceiptRepository receiptRepository;

    @Override
    public boolean updateById(Receipt receipt) {
        return receiptRepository.updateById(receipt);
    }

    @Override
    public Receipt getById(String id) {
        return receiptRepository.findById(id).orElse(null);
    }

    @Override
    public int renameStore(String storeId, String storeName) {
        return receiptRepository.renameStore(storeId, storeName);
    }

    @Override
    public boolean saveBatch(java.util.List<Receipt> receipts) {
        return receiptRepository.saveBatch(receipts);
    }

    @Override
    public IPage<OrderReceiptDTO> getReceiptData(ReceiptSearchParams searchParams, PageVO pageVO) {
        return receiptRepository.pageMatching(PageUtil.initPage(pageVO), searchParams.wrapper());
    }

    @Override
    public Receipt getByOrderSn(String orderSn) {
        return receiptRepository.findByOrderSn(orderSn).orElse(null);
    }

    @Override
    public Receipt getDetail(String id) {
        return receiptRepository.findById(id).orElse(null);
    }

    @Override
    public Receipt saveReceipt(Receipt receipt) {
        if (!receiptRepository.existsByMemberAndTitle(
                receipt.getMemberId(), receipt.getReceiptTitle(), receipt.getId())) {
            receiptRepository.insert(receipt);
            return receipt;
        }
        return null;
    }

    @Override
    public Receipt invoicing(String receiptId, ReceiptInvoicingDTO receiptInvoicingDTO) {
        // 根据id查询发票信息
        Receipt receipt = receiptRepository.findById(receiptId).orElse(null);
        if (receipt != null) {
            if (receiptInvoicingDTO == null
                    || receiptInvoicingDTO.getInvoiceAddress() == null
                    || receiptInvoicingDTO.getInvoiceAddress().trim().isEmpty()) {
                throw new ServiceException(ResultCode.PARAMS_ERROR);
            }
            receipt.setInvoiceAddress(receiptInvoicingDTO.getInvoiceAddress().trim());
            receipt.setReceiptStatus(1);
            receiptRepository.updateById(receipt);
            return receipt;
        }
        throw new ServiceException(ResultCode.USER_RECEIPT_NOT_EXIST);
    }
}
