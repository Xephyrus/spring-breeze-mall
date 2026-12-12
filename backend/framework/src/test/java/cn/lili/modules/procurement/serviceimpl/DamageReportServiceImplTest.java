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
import cn.lili.modules.goods.entity.dto.GoodsSkuStockDTO;
import cn.lili.modules.goods.entity.enums.GoodsStockTypeEnum;
import cn.lili.modules.goods.service.GoodsSkuService;
import cn.lili.modules.procurement.entity.dos.DamageReport;
import cn.lili.modules.procurement.entity.dos.DamageReportItem;
import cn.lili.modules.procurement.entity.dto.DamageReportCreateDTO;
import cn.lili.modules.procurement.entity.dto.DamageReportItemDTO;
import cn.lili.modules.procurement.entity.enums.DamageReportStatusEnum;
import cn.lili.modules.procurement.mapper.DamageReportMapper;
import cn.lili.modules.procurement.repository.DamageReportRepository;
import cn.lili.modules.procurement.service.DamageReportItemService;
import cn.lili.modules.stock.entity.dto.StockFlowContext;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 报损单状态机与库存扣减约束。
 *
 * <p>报损单的每个推进口都要挡住两件事：
 *
 * <ul>
 *   <li><b>状态跳跃</b>——草稿不能直接完成，已完成不能再取消；
 *   <li><b>扣库存出错</b>——明细为空、数量非正、库存不足都不能放过（否则库存会算错）。
 * </ul>
 *
 * <p>这些用例是迁移 Repository 前补的：先把行为钉住，再动结构。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
class DamageReportServiceImplTest {

    private static final String STORE_ID = "S1";
    private static final String OTHER_STORE_ID = "S2";
    private static final String REPORT_ID = "DR-1";
    private static final String SKU_ID = "SKU-1";

    private DamageReportMapper damageReportMapper;
    private DamageReportItemService damageReportItemService;
    private GoodsSkuService goodsSkuService;
    private DamageReportServiceImpl service;
    private MockedStatic<UserContext> userContext;
    private AuthUser authUser;

    @BeforeEach
    void setUp() {
        damageReportMapper = mock(DamageReportMapper.class);
        damageReportItemService = mock(DamageReportItemService.class);
        goodsSkuService = mock(GoodsSkuService.class);

        service = new DamageReportServiceImpl(
                damageReportItemService,
                goodsSkuService,
                new DamageReportRepository(
                        damageReportMapper, mock(cn.lili.modules.procurement.mapper.DamageReportItemMapper.class)));
        ReflectionTestUtils.setField(service, "baseMapper", damageReportMapper);

        when(damageReportMapper.insert(any(DamageReport.class))).thenAnswer(inv -> {
            DamageReport saved = inv.getArgument(0);
            saved.setId(REPORT_ID);
            return 1;
        });
        when(damageReportMapper.updateById(any(DamageReport.class))).thenReturn(1);

        authUser = new AuthUser();
        authUser.setId("clerk-1");
        authUser.setStoreId(STORE_ID);
        authUser.setStoreName("店铺一");
        authUser.setRole(UserEnums.STORE);
        authUser.setUsername("仓管");
        userContext = mockStatic(UserContext.class);
        userContext.when(UserContext::getCurrentUser).thenReturn(authUser);
    }

    @AfterEach
    void tearDown() {
        if (userContext != null) {
            userContext.close();
        }
    }

    /* ------------------------------ 创建 ------------------------------ */

    @Test
    @DisplayName("未登录时创建报损单抛业务异常而不是 NPE")
    void createRejectsWhenNotLoggedIn() {
        userContext.when(UserContext::getCurrentUser).thenReturn(null);

        assertThatThrownBy(() -> service.create(new DamageReportCreateDTO()))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);

        verify(damageReportMapper, never()).insert(any(DamageReport.class));
    }

    @Test
    @DisplayName("创建时汇总数量与金额，明细带上报损单 ID")
    void createSumsQuantityAndAmount() {
        DamageReportCreateDTO dto = dto(item("G-1", SKU_ID, "螺丝刀", 3, 10.0), item("G-2", "SKU-2", "扳手", 2, 5.5));

        DamageReport report = service.create(dto);

        assertThat(report.getStatus()).isEqualTo(DamageReportStatusEnum.DRAFT.name());
        assertThat(report.getStoreId()).isEqualTo(STORE_ID);
        assertThat(report.getTotalQuantity()).isEqualTo(5);
        assertThat(report.getTotalAmount()).isCloseTo(41.0, org.assertj.core.data.Offset.offset(0.001));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<DamageReportItem>> captor = ArgumentCaptor.forClass(List.class);
        verify(damageReportItemService).saveBatch(captor.capture());
        assertThat(captor.getValue()).hasSize(2);
        assertThat(captor.getValue().get(0).getReportId()).isEqualTo(REPORT_ID);
        assertThat(captor.getValue().get(0).getAmount()).isCloseTo(30.0, org.assertj.core.data.Offset.offset(0.001));
    }

    @Test
    @DisplayName("明细未填商品名时用 SKU 缓存回填")
    void createFillsGoodsNameFromSkuCache() {
        GoodsSku sku = new GoodsSku();
        sku.setGoodsName("缓存里的商品名");
        when(goodsSkuService.getGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku);

        service.create(dto(item(null, SKU_ID, null, 1, 1.0)));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<DamageReportItem>> captor = ArgumentCaptor.forClass(List.class);
        verify(damageReportItemService).saveBatch(captor.capture());
        assertThat(captor.getValue().get(0).getGoodsName()).isEqualTo("缓存里的商品名");
    }

    /* ------------------------------ 状态机 ------------------------------ */

    @Test
    @DisplayName("草稿可提交")
    void submitMovesDraftToSubmitted() {
        givenReport(DamageReportStatusEnum.DRAFT);

        assertThat(service.submit(REPORT_ID).getStatus()).isEqualTo(DamageReportStatusEnum.SUBMITTED.name());
    }

    @Test
    @DisplayName("非草稿不能提交")
    void submitRejectsNonDraft() {
        givenReport(DamageReportStatusEnum.APPROVED);

        assertThatThrownBy(() -> service.submit(REPORT_ID))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
    }

    @Test
    @DisplayName("已提交可审核通过，并记录审核人")
    void approveRecordsAuditor() {
        givenReport(DamageReportStatusEnum.SUBMITTED);

        DamageReport approved = service.approve(REPORT_ID);

        assertThat(approved.getStatus()).isEqualTo(DamageReportStatusEnum.APPROVED.name());
        assertThat(approved.getAuditorName()).isEqualTo("仓管");
        assertThat(approved.getAuditTime()).isNotNull();
    }

    @Test
    @DisplayName("未提交不能审核")
    void approveRejectsNonSubmitted() {
        givenReport(DamageReportStatusEnum.DRAFT);

        assertThatThrownBy(() -> service.approve(REPORT_ID))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
        verify(damageReportMapper, never()).updateById(any(DamageReport.class));
    }

    @Test
    @DisplayName("驳回写入原因并置为已驳回")
    void rejectRecordsRemark() {
        givenReport(DamageReportStatusEnum.SUBMITTED);

        DamageReport rejected = service.reject(REPORT_ID, "照片不清晰");

        assertThat(rejected.getStatus()).isEqualTo(DamageReportStatusEnum.REJECTED.name());
        assertThat(rejected.getRemark()).isEqualTo("照片不清晰");
    }

    @Test
    @DisplayName("已完成的报损单不能取消")
    void cancelRejectsCompleted() {
        givenReport(DamageReportStatusEnum.COMPLETED);

        assertThatThrownBy(() -> service.cancel(REPORT_ID))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
    }

    @Test
    @DisplayName("草稿可以取消")
    void cancelMovesDraftToCancelled() {
        givenReport(DamageReportStatusEnum.DRAFT);

        assertThat(service.cancel(REPORT_ID).getStatus()).isEqualTo(DamageReportStatusEnum.CANCELLED.name());
    }

    /* ------------------------------ 完成与扣库存 ------------------------------ */

    @Test
    @DisplayName("完成时按 SUB 类型扣减库存")
    void completeDeductsStock() {
        givenReport(DamageReportStatusEnum.APPROVED);
        when(damageReportItemService.listByReportId(REPORT_ID)).thenReturn(List.of(itemEntity(2)));
        when(goodsSkuService.getStock(SKU_ID)).thenReturn(10);
        GoodsSku sku = new GoodsSku();
        sku.setGoodsId("G-1");
        when(goodsSkuService.getGoodsSkuByIdFromCache(SKU_ID)).thenReturn(sku);

        assertThat(service.complete(REPORT_ID).getStatus()).isEqualTo(DamageReportStatusEnum.COMPLETED.name());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<GoodsSkuStockDTO>> captor = ArgumentCaptor.forClass(List.class);
        verify(goodsSkuService).updateStocksByType(captor.capture(), any(StockFlowContext.class));
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().get(0).getType()).isEqualTo(GoodsStockTypeEnum.SUB.name());
        assertThat(captor.getValue().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    @DisplayName("未审核不能完成")
    void completeRejectsNonApproved() {
        givenReport(DamageReportStatusEnum.SUBMITTED);

        assertThatThrownBy(() -> service.complete(REPORT_ID))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
        verify(goodsSkuService, never()).updateStocksByType(anyList(), any());
    }

    @Test
    @DisplayName("没有任何明细时拒绝完成（否则等于什么都没扣）")
    void completeRejectsEmptyItems() {
        givenReport(DamageReportStatusEnum.APPROVED);
        when(damageReportItemService.listByReportId(REPORT_ID)).thenReturn(List.of());

        assertThatThrownBy(() -> service.complete(REPORT_ID))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
    }

    @Test
    @DisplayName("库存不足时拒绝完成")
    void completeRejectsWhenStockNotEnough() {
        givenReport(DamageReportStatusEnum.APPROVED);
        when(damageReportItemService.listByReportId(REPORT_ID)).thenReturn(List.of(itemEntity(5)));
        when(goodsSkuService.getStock(SKU_ID)).thenReturn(3);

        assertThatThrownBy(() -> service.complete(REPORT_ID))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.GOODS_SKU_QUANTITY_NOT_ENOUGH);
        verify(goodsSkuService, never()).updateStocksByType(anyList(), any());
    }

    @Test
    @DisplayName("明细数量非正时拒绝完成")
    void completeRejectsNonPositiveQuantity() {
        givenReport(DamageReportStatusEnum.APPROVED);
        when(damageReportItemService.listByReportId(REPORT_ID)).thenReturn(List.of(itemEntity(0)));

        assertThatThrownBy(() -> service.complete(REPORT_ID))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.PARAMS_ERROR);
    }

    /* ------------------------------ 越权 ------------------------------ */

    @Test
    @DisplayName("跨店操作被拒绝")
    void rejectsOtherStore() {
        DamageReport others = report(DamageReportStatusEnum.DRAFT);
        others.setStoreId(OTHER_STORE_ID);
        when(damageReportMapper.selectById(REPORT_ID)).thenReturn(others);

        assertThatThrownBy(() -> service.submit(REPORT_ID))
                .isInstanceOf(ServiceException.class)
                .extracting(e -> ((ServiceException) e).getResultCode())
                .isEqualTo(ResultCode.USER_AUTHORITY_ERROR);
    }

    /* ------------------------------ 统计 ------------------------------ */

    @Test
    @DisplayName("状态统计把 cnt 转成 long")
    void statusCountMapsRows() {
        when(damageReportMapper.selectMaps(any()))
                .thenReturn(List.of(Map.of("status", "DRAFT", "cnt", 3L), Map.of("status", "COMPLETED", "cnt", 1L)));

        assertThat(service.statusCount(STORE_ID, new Date(), new Date()))
                .containsEntry("DRAFT", 3L)
                .containsEntry("COMPLETED", 1L);
    }

    /* ------------------------------ 辅助 ------------------------------ */

    private void givenReport(DamageReportStatusEnum status) {
        when(damageReportMapper.selectById(REPORT_ID)).thenReturn(report(status));
    }

    private DamageReport report(DamageReportStatusEnum status) {
        DamageReport report = new DamageReport();
        report.setId(REPORT_ID);
        report.setSn("DR-SN-1");
        report.setStoreId(STORE_ID);
        report.setStatus(status.name());
        return report;
    }

    private DamageReportCreateDTO dto(DamageReportItemDTO... items) {
        DamageReportCreateDTO dto = new DamageReportCreateDTO();
        dto.setDamageReasonId("R-1");
        dto.setRemark("搬运损坏");
        dto.setItems(new ArrayList<>(List.of(items)));
        return dto;
    }

    private DamageReportItemDTO item(String goodsId, String skuId, String goodsName, Integer quantity, Double price) {
        DamageReportItemDTO dto = new DamageReportItemDTO();
        dto.setGoodsId(goodsId);
        dto.setSkuId(skuId);
        dto.setGoodsName(goodsName);
        dto.setQuantity(quantity);
        dto.setUnitPrice(price);
        return dto;
    }

    private DamageReportItem itemEntity(int quantity) {
        DamageReportItem item = new DamageReportItem();
        item.setReportId(REPORT_ID);
        item.setGoodsId("G-1");
        item.setSkuId(SKU_ID);
        item.setQuantity(quantity);
        return item;
    }
}
