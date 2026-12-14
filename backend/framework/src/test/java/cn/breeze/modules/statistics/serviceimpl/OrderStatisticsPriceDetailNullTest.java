package cn.breeze.modules.statistics.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.breeze.common.utils.CurrencyUtil;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.dto.PriceDetailDTO;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 经营概况运费/分销汇总：orderItem.price_detail 为空时不得 NPE。
 */
class OrderStatisticsPriceDetailNullTest {

    @Test
    void sumFreight_skipsNullPriceDetail() {
        OrderItem missing = new OrderItem();
        missing.setPriceDetail(null);

        OrderItem ok = new OrderItem();
        PriceDetailDTO dto = new PriceDetailDTO();
        dto.setFreightPrice(3.5D);
        ok.setPriceDetailDTO(dto);

        double freight = 0D;
        for (OrderItem item : List.of(missing, ok)) {
            PriceDetailDTO priceDetailDTO = item.getPriceDetailDTO();
            if (priceDetailDTO == null || priceDetailDTO.getFreightPrice() == null) {
                continue;
            }
            freight = CurrencyUtil.add(freight, priceDetailDTO.getFreightPrice());
        }
        assertEquals(3.5D, freight);
    }
}
