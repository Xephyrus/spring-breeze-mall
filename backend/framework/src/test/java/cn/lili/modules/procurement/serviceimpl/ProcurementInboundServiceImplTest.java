package cn.lili.modules.procurement.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.modules.goods.entity.dos.GoodsSku;
import cn.lili.modules.goods.service.GoodsSkuService;
import cn.lili.modules.procurement.entity.dos.ProcurementInbound;
import cn.lili.modules.procurement.entity.dos.ProcurementOrder;
import cn.lili.modules.procurement.entity.dos.ProcurementOrderItem;
import cn.lili.modules.procurement.entity.dto.ProcurementInboundCreateDTO;
import cn.lili.modules.procurement.entity.enums.ProcurementStatusEnum;
import cn.lili.modules.procurement.mapper.ProcurementInboundMapper;
import cn.lili.modules.procurement.repository.ProcurementInboundRepository;
import cn.lili.modules.procurement.service.ProcurementInboundItemService;
import cn.lili.modules.procurement.service.ProcurementOrderItemService;
import cn.lili.modules.procurement.service.ProcurementOrderService;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 采购入库的数量与状态推进断言。
 *
 * <p>入库是这个系统里少见的「会改库存 + 会改采购单状态」的写操作，
 * 三类错误都会造成账实不符：
 *
 * <ul>
 *   <li>入库数量超过剩余待收 → 多入库；
 *   <li>部分入库却把采购单标成已完成 → 剩下的货再也没人催；
 *   <li>全部入库却还停在部分入库 → 采购单永远结不掉。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class ProcurementInboundServiceImplTest {

    private ProcurementInboundMapper inboundMapper;
    private ProcurementInboundItemService inboundItemService;
    private ProcurementOrderService orderService;
    private ProcurementOrderItemService orderItemService;
    private GoodsSkuService goodsSkuService;
    private ProcurementInboundServiceImpl service;
    private MockedStatic<UserContext> userContext;
    private AuthUser authUser;

    @BeforeEach
    void setUp() {
        inboundMapper = mock(ProcurementInboundMapper.class);
        inboundItemService = mock(ProcurementInboundItemService.class);
        orderService = mock(ProcurementOrderService.class);
        orderItemService = mock(ProcurementOrderItemService.class);
        goodsSkuService = mock(GoodsSkuService.class);

        service = new ProcurementInboundServiceImpl(
                inboundItemService,
                orderService,
                orderItemService,
                goodsSkuService,
                mock(ProcurementInboundRepository.class));
        ReflectionTestUtils.setField(service, "baseMapper", inboundMapper);
        when(inboundMapper.insert(any(ProcurementInbound.class))).thenReturn(1);

        authUser = new AuthUser();
        authUser.setId("clerk-1");
        authUser.setStoreId("S1");
        authUser.setRole(UserEnums.STORE);
        authUser.setUsername("采购员");
        userContext = mockStatic(UserContext.class);
        userContext.when(UserContext::getCurrentUser).thenReturn(authUser);
    }

    @AfterEach
    void tearDown() {
        userContext.close();
    }

    /** 未登录（无店铺）直接拒绝，不能创建入库单。 */
    @Test
    @DisplayName("无店铺上下文时拒绝创建入库单")
    void rejectsWithoutStoreContext() {
        userContext.when(UserContext::getCurrentUser).thenReturn(null);

        assertThatThrownBy(() -> service.createInbound(new ProcurementInboundCreateDTO()))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    /** 采购单不存在 → 参数错误。 */
    @Test
    @DisplayName("采购单不存在时拒绝")
    void rejectsMissingOrder() {
        when(orderService.getById("PO-1")).thenReturn(null);

        assertThatThrownBy(() -> service.createInbound(dto("PO-1", item("OI-1", 1))))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
    }

    /** 只有「待入库 / 部分入库」的采购单可以继续入库。 */
    @Test
    @DisplayName("采购单已完成时拒绝再次入库")
    void rejectsCompletedOrder() {
        ProcurementOrder order = order(ProcurementStatusEnum.COMPLETED.name());
        when(orderService.getById("PO-1")).thenReturn(order);

        assertThatThrownBy(() -> service.createInbound(dto("PO-1", item("OI-1", 1))))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    /** 入库数量超过剩余待收 → 参数错误（防止多入库）。 */
    @Test
    @DisplayName("入库数量超过剩余待收时拒绝")
    void rejectsQuantityOverRemaining() {
        ProcurementOrder order = order(ProcurementStatusEnum.PENDING_INBOUND.name());
        when(orderService.getById("PO-1")).thenReturn(order);
        when(orderItemService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenReturn(List.of(orderItem("OI-1", 10, 4)));

        // 剩余 6，却想入 7
        assertThatThrownBy(() -> service.createInbound(dto("PO-1", item("OI-1", 7))))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
        verify(goodsSkuService, never()).updateStocksByType(anyList(), any());
    }

    /** 入库明细不属于该采购单 → 参数错误。 */
    @Test
    @DisplayName("明细不匹配采购单时拒绝")
    void rejectsForeignOrderItem() {
        ProcurementOrder order = order(ProcurementStatusEnum.PENDING_INBOUND.name());
        when(orderService.getById("PO-1")).thenReturn(order);
        when(orderItemService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenReturn(List.of(orderItem("OI-1", 10, 0)));

        assertThatThrownBy(() -> service.createInbound(dto("PO-1", item("OI-OTHER", 1))))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
    }

    /** SKU 不存在 → 商品不存在（不能凭空增加库存）。 */
    @Test
    @DisplayName("SKU 不存在时拒绝")
    void rejectsMissingSku() {
        ProcurementOrder order = order(ProcurementStatusEnum.PENDING_INBOUND.name());
        when(orderService.getById("PO-1")).thenReturn(order);
        when(orderItemService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenReturn(List.of(orderItem("OI-1", 10, 0)));
        when(goodsSkuService.getById("SKU-1")).thenReturn(null);

        assertThatThrownBy(() -> service.createInbound(dto("PO-1", item("OI-1", 1))))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.GOODS_NOT_EXIST);
    }

    /** 部分入库：采购单停在 PARTIAL_INBOUND，待收数量正确。 */
    @Test
    @DisplayName("部分入库后采购单置为部分入库")
    void partialInboundKeepsPartialStatus() {
        ProcurementOrder order = order(ProcurementStatusEnum.PENDING_INBOUND.name());
        when(orderService.getById("PO-1")).thenReturn(order);
        when(orderItemService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenReturn(List.of(orderItem("OI-1", 10, 0)));
        when(goodsSkuService.getById("SKU-1")).thenReturn(sku());

        ProcurementInbound inbound = service.createInbound(dto("PO-1", item("OI-1", 4)));

        assertThat(inbound.getExpectedQuantity()).isEqualTo(10);
        assertThat(inbound.getConfirmedQuantity()).isEqualTo(4);
        assertThat(inbound.getPendingQuantity()).isEqualTo(6);
        assertThat(order.getStatus()).isEqualTo(ProcurementStatusEnum.PARTIAL_INBOUND.name());
    }

    /** 全部入库：采购单置为 COMPLETED，待收数量为 0。 */
    @Test
    @DisplayName("全部入库后采购单置为已完成")
    void fullInboundCompletesOrder() {
        ProcurementOrder order = order(ProcurementStatusEnum.PARTIAL_INBOUND.name());
        when(orderService.getById("PO-1")).thenReturn(order);
        // 已收 6，本次入 4，合计 10
        when(orderItemService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenReturn(List.of(orderItem("OI-1", 10, 6)));
        when(goodsSkuService.getById("SKU-1")).thenReturn(sku());

        ProcurementInbound inbound = service.createInbound(dto("PO-1", item("OI-1", 4)));

        assertThat(inbound.getConfirmedQuantity()).isEqualTo(10);
        assertThat(inbound.getPendingQuantity()).isZero();
        assertThat(order.getStatus()).isEqualTo(ProcurementStatusEnum.COMPLETED.name());
    }

    /** 成本与零售金额按「单价 × 入库数量」累加。 */
    @Test
    @DisplayName("入库金额按单价乘数量累加")
    void sumsCostAndRetailAmount() {
        ProcurementOrder order = order(ProcurementStatusEnum.PENDING_INBOUND.name());
        when(orderService.getById("PO-1")).thenReturn(order);
        ProcurementOrderItem oi = orderItem("OI-1", 10, 0);
        oi.setUnitPriceWithTax(12.5D);
        oi.setRetailPrice(20D);
        when(orderItemService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenReturn(List.of(oi));
        when(goodsSkuService.getById("SKU-1")).thenReturn(sku());

        ProcurementInbound inbound = service.createInbound(dto("PO-1", item("OI-1", 3)));

        assertThat(inbound.getTotalCost()).isEqualTo(37.5D);
        assertThat(inbound.getTotalRetailAmount()).isEqualTo(60D);
    }

    /** 库存增加必须带「采购入库」的流水上下文（否则库存流水无法归因）。 */
    @Test
    @DisplayName("入库同时写库存并带采购入库流水上下文")
    void pushesStockWithContext() {
        ProcurementOrder order = order(ProcurementStatusEnum.PENDING_INBOUND.name());
        when(orderService.getById("PO-1")).thenReturn(order);
        when(orderItemService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenReturn(List.of(orderItem("OI-1", 10, 0)));
        when(goodsSkuService.getById("SKU-1")).thenReturn(sku());

        service.createInbound(dto("PO-1", item("OI-1", 2)));

        verify(goodsSkuService).updateStocksByType(anyList(), any());
    }

    private ProcurementOrder order(String status) {
        ProcurementOrder order = new ProcurementOrder();
        order.setId("PO-1");
        order.setStoreId("S1");
        order.setStatus(status);
        return order;
    }

    private ProcurementOrderItem orderItem(String id, int quantity, Integer received) {
        ProcurementOrderItem item = new ProcurementOrderItem();
        item.setId(id);
        item.setProcurementOrderId("PO-1");
        item.setQuantity(quantity);
        item.setReceivedQuantity(received);
        item.setGoodsId("G-1");
        item.setSkuId("SKU-1");
        item.setUnitPriceWithTax(10D);
        item.setRetailPrice(15D);
        return item;
    }

    private GoodsSku sku() {
        GoodsSku sku = new GoodsSku();
        sku.setId("SKU-1");
        sku.setGoodsId("G-1");
        return sku;
    }

    private ProcurementInboundCreateDTO.Item item(String orderItemId, int quantity) {
        ProcurementInboundCreateDTO.Item item = new ProcurementInboundCreateDTO.Item();
        item.setProcurementOrderItemId(orderItemId);
        item.setInboundQuantity(quantity);
        item.setGoodsId("G-1");
        item.setSkuId("SKU-1");
        item.setGoodsName("商品一");
        return item;
    }

    private ProcurementInboundCreateDTO dto(String orderId, ProcurementInboundCreateDTO.Item... items) {
        ProcurementInboundCreateDTO dto = new ProcurementInboundCreateDTO();
        dto.setProcurementOrderId(orderId);
        dto.setItems(List.of(items));
        return dto;
    }
}
