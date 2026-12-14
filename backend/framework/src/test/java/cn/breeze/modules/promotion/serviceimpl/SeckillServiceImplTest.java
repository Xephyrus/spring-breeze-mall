package cn.breeze.modules.promotion.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.modules.promotion.entity.dos.Seckill;
import cn.breeze.modules.promotion.entity.dos.SeckillApply;
import cn.breeze.modules.promotion.entity.dto.search.SeckillSearchParams;
import cn.breeze.modules.promotion.entity.vos.SeckillVO;
import cn.breeze.modules.promotion.service.PromotionGoodsService;
import cn.breeze.modules.promotion.service.SeckillApplyService;
import cn.breeze.modules.promotion.support.SeckillMetadataSupport;
import cn.breeze.modules.system.service.SettingService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 秒杀活动的报名截止与场次时间断言。
 *
 * <p>秒杀有两类"算错就赔钱"的时间规则，而且都在**创建/修改活动**这一步定死：
 *
 * <ul>
 *   <li>**报名截止时间**必须落在「现在之后、活动开始之前」：早于现在等于活动一上线就不能报名，
 *       晚于开始时间等于开场后还能报名（商家临时加货，库存与价格都对不上）；
 *   <li>**场次小时**来自逗号分隔的配置（如 {@code "10,9,20"}），必须**排序后取最小值**
 *       作为开场时间否则配置顺序一变，开场时间就跟着变，同一场活动在不同商家眼里时间不同。
 * </ul>
 *
 * <p>另外，活动商品的更新必须与活动修改在**同一事务**里，所以这里断言"校验失败时不得写库"。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class SeckillServiceImplTest {

    private static final String SECKILL_ID = "S-1";

    private SettingService settingService;
    private SeckillApplyService seckillApplyService;
    private SeckillMetadataSupport seckillMetadata;
    private SeckillServiceImpl seckillService;

    /** Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Seckill.class);
    }

    @BeforeEach
    void setUp() {
        settingService = mock(SettingService.class);
        seckillApplyService = mock(SeckillApplyService.class);
        seckillMetadata = mock(SeckillMetadataSupport.class);
        PromotionGoodsService promotionGoodsService = mock(PromotionGoodsService.class);
        RocketmqCustomProperties rocketmq = new RocketmqCustomProperties();
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

        seckillService = spy(new SeckillServiceImpl(
                settingService,
                seckillApplyService,
                seckillMetadata,
                promotionGoodsService,
                rocketmq,
                publisher,
                mock(cn.breeze.modules.promotion.repository.SeckillRepository.class)));
    }

    @DisplayName("报名截止时间早于当前：拒绝，且不写库")
    @Test
    void updatePromotionsRejectsApplyEndTimeInPast() {
        Seckill seckill = seckill(new Date(System.currentTimeMillis() + 3_600_000L));
        // checkStatus 会按场次小时把 startTime 改写为「当天最早场」，这里只测报名截止规则，
        // 因此关掉 hours，避免改写干扰时间比较
        seckill.setHours(null);
        doNothing().when(seckillService).checkPromotions(any());
        seckill.setApplyEndTime(new Date(System.currentTimeMillis() - 3_600_000L));
        doReturn(seckill).when(seckillService).getById(SECKILL_ID);

        assertThatThrownBy(() -> seckillService.updatePromotions(seckill))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.APPLY_END_TIME_ERROR.message());

        verify(seckillService, never()).updateById(any(Seckill.class));
        verify(seckillApplyService, never()).updateSeckillApplyTime(any());
    }

    @DisplayName("报名截止时间晚于活动开始：拒绝，且不写库")
    @Test
    void updatePromotionsRejectsApplyEndTimeAfterStart() {
        Seckill seckill = seckill(new Date(System.currentTimeMillis() + 3_600_000L));
        // checkStatus 会按场次小时把 startTime 改写为「当天最早场」，这里只测报名截止规则，
        // 因此关掉 hours，避免改写干扰时间比较
        seckill.setHours(null);
        doNothing().when(seckillService).checkPromotions(any());
        seckill.setApplyEndTime(new Date(System.currentTimeMillis() + 7_200_000L));
        doReturn(seckill).when(seckillService).getById(SECKILL_ID);

        assertThatThrownBy(() -> seckillService.updatePromotions(seckill))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.APPLY_END_TIME_ERROR.message());

        verify(seckillService, never()).updateById(any(Seckill.class));
    }

    @DisplayName("报名截止时间合法：更新活动并同步申请时间")
    @Test
    void updatePromotionsWritesActivityAndApplies() {
        Seckill seckill = seckill(new Date(System.currentTimeMillis() + 3_600_000L));
        // checkStatus 会按场次小时把 startTime 改写为「当天最早场」，这里只测报名截止规则，
        // 因此关掉 hours，避免改写干扰时间比较
        seckill.setHours(null);
        doNothing().when(seckillService).checkPromotions(any());
        seckill.setApplyEndTime(new Date(System.currentTimeMillis() + 1_800_000L));
        doReturn(seckill).when(seckillService).getById(SECKILL_ID);
        doReturn(true).when(seckillService).updateById(any(Seckill.class));

        assertThat(seckillService.updatePromotions(seckill)).isTrue();

        verify(seckillService).updateById(seckill);
        verify(seckillApplyService).updateSeckillApplyTime(seckill);
    }

    @DisplayName("场次小时乱序时取最小值作为开场时间，结束时间补到当天末")
    @Test
    void checkStatusSortsHoursAndPicksEarliest() {
        Seckill seckill = seckill(parse("2026-12-20 00:00"));
        seckill.setHours("10,9,20");
        doReturn(seckill).when(seckillService).getById(SECKILL_ID);

        seckillService.checkStatus(seckill);

        // 取排序后的第一个（9 点），而不是配置里的第一个（10 点）
        assertThat(DateUtil.format(seckill.getStartTime(), DateUtil.NORM_DATETIME_PATTERN))
                .isEqualTo("2026-12-20 09:00:00");
        // 结束时间一律补到当天 23:59:59，避免"只开一小时"
        assertThat(DateUtil.format(seckill.getEndTime(), DateUtil.NORM_DATETIME_PATTERN))
                .isEqualTo("2026-12-20 23:59:59");
    }

    @DisplayName("初始化促销字段：缺结束时间补当天末、缺报名截止沿用开场时间")
    @Test
    void initPromotionFillsEndTimeAndApplyEndTime() {
        Seckill seckill = seckill(parse("2026-12-20 09:00"));
        seckill.setEndTime(null);
        seckill.setApplyEndTime(null);

        seckillService.initPromotion(seckill);

        assertThat(DateUtil.format(seckill.getEndTime(), DateUtil.NORM_DATETIME_PATTERN))
                .isEqualTo("2026-12-20 23:59:59");
        assertThat(seckill.getApplyEndTime()).isEqualTo(seckill.getStartTime());
    }

    @DisplayName("活动不存在：查详情报 SECKILL_NOT_EXIST_ERROR")
    @Test
    void getSeckillDetailRejectsMissingActivity() {
        doReturn(null).when(seckillService).getById(SECKILL_ID);

        assertThatThrownBy(() -> seckillService.getSeckillDetail(SECKILL_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining(ResultCode.SECKILL_NOT_EXIST_ERROR.message());
    }

    @DisplayName("查详情：带上该活动下的申请列表")
    @Test
    void getSeckillDetailLoadsApplies() {
        Seckill seckill = seckill(parse("2026-12-20 09:00"));
        doReturn(seckill).when(seckillService).getById(SECKILL_ID);
        SeckillApply apply = new SeckillApply();
        apply.setId("A-1");
        doReturn(List.of(apply)).when(seckillApplyService).getSeckillApplyList(any(SeckillSearchParams.class));

        SeckillVO vo = seckillService.getSeckillDetail(SECKILL_ID);

        assertThat(vo.getId()).isEqualTo(SECKILL_ID);
        assertThat(vo.getSeckillApplyList()).hasSize(1);

        ArgumentCaptor<SeckillSearchParams> captor = ArgumentCaptor.forClass(SeckillSearchParams.class);
        verify(seckillApplyService).getSeckillApplyList(captor.capture());
        assertThat(captor.getValue().getSeckillId()).isEqualTo(SECKILL_ID);
    }

    @DisplayName("同步范围：申请为空时不动商品索引，非空时才刷新")
    @Test
    void syncSeckillScopeRefreshesGoodsOnlyWhenAppliesPresent() {
        Seckill seckill = seckill(parse("2026-12-20 09:00"));
        doNothing().when(seckillMetadata).syncSeckillScope(any(), any());
        doNothing().when(seckillService).updateGoodsIndex(any());

        seckillService.syncSeckillScope(seckill, List.of());
        verify(seckillMetadata).syncSeckillScope(seckill, List.of());
        verify(seckillService, never()).updateGoodsIndex(any());

        SeckillApply apply = new SeckillApply();
        apply.setId("A-1");
        seckillService.syncSeckillScope(seckill, List.of(apply));
        verify(seckillService).updateGoodsIndex(seckill);
    }

    @SuppressWarnings("unchecked")
    @DisplayName("报名中活动数：三个时间条件缺一不可")
    @Test
    void getApplyNumFiltersByThreeTimeWindows() {
        doReturn(3L).when(seckillService).count(any(Wrapper.class));

        assertThat(seckillService.getApplyNum()).isEqualTo(3L);

        ArgumentCaptor<Wrapper<Seckill>> captor = wrapperCaptor();
        verify(seckillService).count(captor.capture());
        String sql = ((com.baomidou.mybatisplus.core.conditions.AbstractWrapper<Seckill, ?, ?>) captor.getValue())
                .getSqlSegment();
        // 报名截止未过 + 已开场 + 未结束
        assertThat(sql).contains("apply_end_time").contains("start_time").contains("end_time");
        assertThat(sql).contains(">=").contains("<=");
    }

    /**
     * 构造一场活动，带 id 与起始时间。
     *
     * @param startTime 活动开始时间
     * @return 秒杀活动
     */
    private Seckill seckill(Date startTime) {
        Seckill seckill = new Seckill(1, "9,10,20", "1");
        seckill.setId(SECKILL_ID);
        seckill.setStartTime(startTime);
        return seckill;
    }

    private Date parse(String datetime) {
        return DateUtil.parse(datetime, DateUtil.NORM_DATETIME_MINUTE_PATTERN);
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<Wrapper<Seckill>> wrapperCaptor() {
        return (ArgumentCaptor<Wrapper<Seckill>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
    }
}
