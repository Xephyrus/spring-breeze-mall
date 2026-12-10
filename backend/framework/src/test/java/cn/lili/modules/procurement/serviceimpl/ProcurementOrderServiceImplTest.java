package cn.lili.modules.procurement.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.AuthUser;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.security.enums.UserEnums;
import cn.lili.modules.procurement.entity.dos.ProcurementOrder;
import cn.lili.modules.procurement.entity.dto.AuditActionDTO;
import cn.lili.modules.procurement.entity.dto.ProcurementOrderCreateDTO;
import cn.lili.modules.procurement.entity.enums.ProcurementStatusEnum;
import cn.lili.modules.procurement.mapper.ProcurementOrderMapper;
import cn.lili.modules.procurement.repository.ProcurementOrderItemRepository;
import cn.lili.modules.procurement.service.ProcurementOrderItemService;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 采购单状态机与跨店越权断言。
 *
 * <p>采购单有四个推进口：提交（DRAFT→SUBMITTED）、审核（SUBMITTED→PENDING_INBOUND/REJECTED）、
 * 关闭、入库。每个口都要挡住两件事：
 *
 * <ul>
 *   <li>**跨店操作**——别的店铺的采购单不能被提交/审核/关闭；
 *   <li>**状态跳跃**——已完成的单不能再关，草稿不能直接审核通过。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class ProcurementOrderServiceImplTest {

    private ProcurementOrderMapper orderMapper;
    private ProcurementOrderItemService orderItemService;
    private ProcurementOrderItemRepository orderItemRepository;
    private ProcurementOrderServiceImpl service;
    private MockedStatic<UserContext> userContext;
    private AuthUser authUser;

    @BeforeEach
    void setUp() {
        orderMapper = mock(ProcurementOrderMapper.class);
        orderItemService = mock(ProcurementOrderItemService.class);
        orderItemRepository = mock(ProcurementOrderItemRepository.class);

        service = new ProcurementOrderServiceImpl(orderItemService, orderItemRepository);
        ReflectionTestUtils.setField(service, "baseMapper", orderMapper);
        when(orderMapper.insert(any(ProcurementOrder.class))).thenReturn(1);
        when(orderMapper.updateById(any(ProcurementOrder.class))).thenReturn(1);

        authUser = new AuthUser();
        authUser.setId("clerk-1");
        authUser.setStoreId("S1");
        authUser.setStoreName("店铺一");
        authUser.setRole(UserEnums.STORE);
        authUser.setUsername("采购员");
        userContext = mockStatic(UserContext.class);
        userContext.when(UserContext::getCurrentUser).thenReturn(authUser);
    }

    @AfterEach
    void tearDown() {
        userContext.close();
    }

    /** 无店铺上下文 → 拒绝（不能凭空建单）。 */
    @Test
    @DisplayName("无店铺上下文时拒绝建单")
    void createRejectsWithoutStore() {
        userContext.when(UserContext::getCurrentUser).thenReturn(null);

        assertThatThrownBy(() -> service.create(new ProcurementOrderCreateDTO()))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    /** 缺少库存原因 → 参数错误（原因决定成本归集，不能空）。 */
    @Test
    @DisplayName("缺少库存原因时拒绝")
    void createRejectsMissingStockReason() {
        ProcurementOrderCreateDTO dto = new ProcurementOrderCreateDTO();
        dto.setItems(List.of(createItem()));

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
    }

    /** 建单计算：不含税单价 = 含税单价 / (1 + 税率)，小计与合计按含税价累加。 */
    @Test
    @DisplayName("建单计算不含税单价与小计")
    void createComputesTaxFields() {
        ProcurementOrderCreateDTO dto = new ProcurementOrderCreateDTO();
        dto.setStockReasonId("R1");
        dto.setItems(List.of(createItem()));
        when(orderMapper.insert(any(ProcurementOrder.class))).thenAnswer(inv -> {
            ProcurementOrder arg = inv.getArgument(0);
            arg.setId("PO-1");
            return 1;
        });

        var vo = service.create(dto);

        // 含税 113，税率 13% → 不含税 100
        assertThat(vo.getItems()).hasSize(1);
        var item = vo.getItems().get(0);
        assertThat(item.getUnitPriceWithoutTax()).isEqualTo(100D);
        assertThat(item.getSubtotalWithTax()).isEqualTo(226D);
        assertThat(item.getSubtotalWithoutTax()).isEqualTo(200D);
        assertThat(vo.getTotalQuantity()).isEqualTo(2);
        assertThat(vo.getTotalAmount()).isEqualTo(226D);
        assertThat(vo.getStatus()).isEqualTo(ProcurementStatusEnum.DRAFT.name());
    }

    /** 审核单不存在 → 参数错误。 */
    @Test
    @DisplayName("审核不存在的单时拒绝")
    void auditRejectsMissingOrder() {
        when(orderMapper.selectById("PO-1")).thenReturn(null);

        assertThatThrownBy(() -> service.audit("PO-1", pass(true)))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
    }

    /** **跨店**：别的店铺的采购单不能提交。 */
    @Test
    @DisplayName("跨店提交被拒绝")
    void submitRejectsForeignStore() {
        when(orderMapper.selectById("PO-1")).thenReturn(order("S-OTHER", ProcurementStatusEnum.DRAFT.name()));

        assertThatThrownBy(() -> service.submit("PO-1"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
        verify(orderMapper, org.mockito.Mockito.never()).updateById(any(ProcurementOrder.class));
    }

    /** 只有草稿能提交。 */
    @Test
    @DisplayName("已提交的单不能再次提交")
    void submitRejectsNonDraft() {
        when(orderMapper.selectById("PO-1")).thenReturn(order("S1", ProcurementStatusEnum.SUBMITTED.name()));

        assertThatThrownBy(() -> service.submit("PO-1"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    /** 草稿 → 提交成功。 */
    @Test
    @DisplayName("草稿可提交")
    void submitMovesDraftToSubmitted() {
        ProcurementOrder order = order("S1", ProcurementStatusEnum.DRAFT.name());
        when(orderMapper.selectById("PO-1")).thenReturn(order);

        assertThat(service.submit("PO-1")).isTrue();

        assertThat(order.getStatus()).isEqualTo(ProcurementStatusEnum.SUBMITTED.name());
        verify(orderMapper).updateById(order);
    }

    /** 审核通过 → 待入库，并记录审核人与时间。 */
    @Test
    @DisplayName("审核通过进入待入库")
    void auditPassMovesToPendingInbound() {
        ProcurementOrder order = order("S1", ProcurementStatusEnum.SUBMITTED.name());
        when(orderMapper.selectById("PO-1")).thenReturn(order);

        assertThat(service.audit("PO-1", pass(true))).isTrue();

        assertThat(order.getStatus()).isEqualTo(ProcurementStatusEnum.PENDING_INBOUND.name());
        assertThat(order.getAuditorName()).isEqualTo("采购员");
        assertThat(order.getAuditTime()).isNotNull();
    }

    /** 审核驳回 → 已驳回，且驳回备注写回。 */
    @Test
    @DisplayName("审核驳回进入已驳回并记录备注")
    void auditRejectMovesToRejected() {
        ProcurementOrder order = order("S1", ProcurementStatusEnum.SUBMITTED.name());
        when(orderMapper.selectById("PO-1")).thenReturn(order);

        assertThat(service.audit("PO-1", pass(false))).isTrue();

        assertThat(order.getStatus()).isEqualTo(ProcurementStatusEnum.REJECTED.name());
        assertThat(order.getRemark()).isEqualTo("价格不合理");
    }

    /** 草稿不能直接审核（必须走提交）。 */
    @Test
    @DisplayName("草稿不能直接审核")
    void auditRejectsDraft() {
        when(orderMapper.selectById("PO-1")).thenReturn(order("S1", ProcurementStatusEnum.DRAFT.name()));

        assertThatThrownBy(() -> service.audit("PO-1", pass(true)))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    /** 已完成的单不能关闭（否则账已结清还挂个关闭状态）。 */
    @Test
    @DisplayName("已完成的单不能关闭")
    void closeRejectsCompleted() {
        when(orderMapper.selectById("PO-1")).thenReturn(order("S1", ProcurementStatusEnum.COMPLETED.name()));

        assertThatThrownBy(() -> service.close("PO-1"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    /** 待入库的单可以关闭。 */
    @Test
    @DisplayName("待入库的单可以关闭")
    void closeMovesPendingInboundToClosed() {
        ProcurementOrder order = order("S1", ProcurementStatusEnum.PENDING_INBOUND.name());
        when(orderMapper.selectById("PO-1")).thenReturn(order);

        assertThat(service.close("PO-1")).isTrue();
        assertThat(order.getStatus()).isEqualTo(ProcurementStatusEnum.CLOSED.name());
    }

    /** 跨店查看详情被拒绝（防止猜 ID 拉别家的采购明细）。 */
    @Test
    @DisplayName("跨店查看详情被拒绝")
    void detailRejectsForeignStore() {
        when(orderMapper.selectById("PO-1")).thenReturn(order("S-OTHER", ProcurementStatusEnum.DRAFT.name()));

        assertThatThrownBy(() -> service.getDetail("PO-1"))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    private ProcurementOrder order(String storeId, String status) {
        ProcurementOrder order = new ProcurementOrder();
        order.setId("PO-1");
        order.setStoreId(storeId);
        order.setStatus(status);
        return order;
    }

    private AuditActionDTO pass(boolean pass) {
        AuditActionDTO action = new AuditActionDTO();
        action.setPass(pass);
        action.setRemark(pass ? "同意" : "价格不合理");
        return action;
    }

    private ProcurementOrderCreateDTO.Item createItem() {
        ProcurementOrderCreateDTO.Item item = new ProcurementOrderCreateDTO.Item();
        item.setGoodsId("G-1");
        item.setSkuId("SKU-1");
        item.setGoodsName("商品一");
        item.setQuantity(2);
        item.setTaxRate(13);
        item.setUnitPriceWithTax(113D);
        item.setRetailPrice(150D);
        return item;
    }
}
