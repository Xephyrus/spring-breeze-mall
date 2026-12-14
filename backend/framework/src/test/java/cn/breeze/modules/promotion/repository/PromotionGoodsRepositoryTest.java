package cn.breeze.modules.promotion.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.mapper.PromotionGoodsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 促销商品绑定的条件断言。
 *
 * <p>这张表决定「哪些活动算在某次询价里」，条件写错不会报错，只会**算错价**或**漏掉活动**：
 *
 * <ul>
 *   <li>{@code listSkuValidPromotions} 的两个分组必须保持嵌套：第一个是
 *       「sku 命中 或 全场 或 部分分类」，第二个是「进行中 或 待开始」。
 *       一旦被展平成一层 OR，就变成「sku 命中 或 全场 或 分类活动 或 进行中 或 待开始」，
 *       会把**无关活动**算进来（价格凭空变低）；
 *   <li>「待开始」用的是 {@code start_time > now 且 end_time > now}，与「进行中」的
 *       {@code <= / >=} 方向相反，写反会把已结束的活动当成可参加；
 *   <li>批量删除必须挡住空集合，否则会生成 {@code IN ()} 或删全表。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class PromotionGoodsRepositoryTest {

    private static final String SKU_ID = "SKU-1";
    private static final String PROMOTION_ID = "P-1";

    private final PromotionGoodsMapper mapper = mock(PromotionGoodsMapper.class);
    private final PromotionGoodsRepository repository = new PromotionGoodsRepository(mapper);

    /** Lambda 条件需要实体元数据缓存。 */
    @BeforeAll
    static void initEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, PromotionGoods.class);
    }

    @DisplayName("空 SKU 集合直接返回空，不查库")
    @Test
    void listSkuValidPromotionsWithEmptySkuIsNoop() {
        assertThat(repository.listSkuValidPromotions(List.of())).isEmpty();
        assertThat(repository.listSkuValidPromotions(null)).isEmpty();
        verify(mapper, never()).selectList(any());
    }

    @DisplayName("SKU 询价：范围条件与状态条件必须是两个 AND 分组，不能展平")
    @Test
    void listSkuValidPromotionsKeepsScopeAndStatusGroupsSeparate() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.listSkuValidPromotions(List.of(SKU_ID));

        String sql = capturedQuery().getSqlSegment();
        // 第一组：sku 命中 / 全场 / 部分分类
        assertThat(sql).contains("sku_id IN").contains("scope_type");
        // 第二组：进行中 / 待开始
        assertThat(sql).contains("start_time").contains("end_time");
        // 两组之间必须是 AND，且各自被括号包住（展平后就没有 ") AND ("）
        assertThat(sql).containsPattern("\\)\\s+AND\\s+\\(");
        assertThat(capturedQuery().getParamNameValuePairs().values()).contains(SKU_ID, "ALL", "PORTION_GOODS_CATEGORY");
    }

    @DisplayName("状态条件：进行中用 <=/>=，待开始用 >/>，方向不能反")
    @Test
    void listSkuValidPromotionsUsesOppositeTimeDirections() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.listSkuValidPromotions(List.of(SKU_ID));

        String sql = capturedQuery().getSqlSegment();
        // 只断言"两种方向都存在"是不够的：START/NEW 对调后依然两样都有，
        // 必须断言**先后关系**——「进行中」在前（<=/>=），「待开始」在后（>/>）
        int ongoingStart = sql.indexOf("start_time <=");
        int upcomingStart = sql.indexOf("start_time >");
        assertThat(ongoingStart).isNotNegative();
        assertThat(upcomingStart).isNotNegative();
        assertThat(upcomingStart).isGreaterThan(ongoingStart);
        assertThat(sql).contains("end_time >=");
    }

    @DisplayName("按 SKU+类型查进行中：类型为空不查库")
    @Test
    void findValidBySkuAndTypesWithEmptyTypesIsNoop() {
        assertThat(repository.findValidBySkuAndTypes(SKU_ID, List.of())).isNull();
        assertThat(repository.findValidBySkuAndTypes(SKU_ID, null)).isNull();
        verify(mapper, never()).selectOne(any(), anyBoolean());
    }

    @DisplayName("按 SKU+类型查进行中：条件含 sku、类型 IN 与进行中时间窗")
    @Test
    void findValidBySkuAndTypesFiltersSkuTypeAndStatus() {
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(new PromotionGoods());

        repository.findValidBySkuAndTypes(SKU_ID, List.of("SECKILL"));

        ArgumentCaptor<Wrapper<PromotionGoods>> captor = wrapperCaptor();
        verify(mapper).selectOne(captor.capture(), org.mockito.ArgumentMatchers.eq(false));
        String sql = ((AbstractWrapper<PromotionGoods, ?, ?>) captor.getValue()).getSqlSegment();
        assertThat(sql)
                .contains("sku_id")
                .contains("promotion_type")
                .contains("start_time")
                .contains("end_time");
        assertThat(((AbstractWrapper<PromotionGoods, ?, ?>) captor.getValue())
                        .getParamNameValuePairs()
                        .values())
                .contains(SKU_ID, "SECKILL");
    }

    @DisplayName("回写库存与销量：WHERE 三个条件、SET 两个字段")
    @Test
    void updateStockAndNumTargetsOneBinding() {
        when(mapper.update(any(), any())).thenReturn(1);

        assertThat(repository.updateStockAndNum("SECKILL", PROMOTION_ID, SKU_ID, 5, 2))
                .isEqualTo(1);

        AbstractWrapper<PromotionGoods, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment())
                .contains("promotion_type")
                .contains("promotion_id")
                .contains("sku_id");
        assertThat(wrapper.getSqlSet()).contains("quantity").contains("num");
        assertThat(wrapper.getParamNameValuePairs().values()).contains("SECKILL", PROMOTION_ID, SKU_ID, 5, 2);
    }

    @DisplayName("查不独占库存的绑定：类型用 NOT IN，且限定到具体 SKU")
    @Test
    void listBySkuExcludingTypesFiltersByNotInAndSku() {
        when(mapper.selectList(any())).thenReturn(List.of());

        repository.listBySkuExcludingTypes(SKU_ID, List.of("SECKILL", "GROUP_BUY"));

        String sql = capturedQuery().getSqlSegment();
        assertThat(sql).contains("NOT IN").contains("sku_id");
        assertThat(capturedQuery().getParamNameValuePairs().values()).contains(SKU_ID, "SECKILL", "GROUP_BUY");
    }

    @DisplayName("批量改库存：类型用 NOT IN，只改指定 SKU")
    @Test
    void updateQuantityBySkuExcludingTypesFiltersByNotInAndSku() {
        when(mapper.update(any(), any())).thenReturn(3);

        assertThat(repository.updateQuantityBySkuExcludingTypes(SKU_ID, List.of("SECKILL"), 9))
                .isEqualTo(3);

        AbstractWrapper<PromotionGoods, ?, ?> wrapper = capturedUpdate();
        assertThat(wrapper.getSqlSegment()).contains("NOT IN").contains("sku_id");
        assertThat(wrapper.getSqlSet()).contains("quantity");
        assertThat(wrapper.getParamNameValuePairs().values()).contains(SKU_ID, "SECKILL", 9);
    }

    @DisplayName("删除：按活动删全部 / 按活动+SKU 删 / 按商品批量删")
    @Test
    void deleteVariantsFilterByExpectedColumns() {
        when(mapper.delete(any())).thenReturn(2);

        repository.deleteByPromotionId(PROMOTION_ID);
        assertThat(capturedDelete().getSqlSegment()).contains("promotion_id");
        assertThat(capturedDelete().getParamNameValuePairs().values()).contains(PROMOTION_ID);

        repository.deleteByPromotionIdAndSkuIds(PROMOTION_ID, List.of(SKU_ID));
        assertThat(capturedDelete().getSqlSegment()).contains("promotion_id").contains("sku_id IN");

        repository.deleteByPromotionIds(List.of(PROMOTION_ID, "P-2"));
        assertThat(capturedDelete().getSqlSegment()).contains("promotion_id IN");

        repository.deleteByGoodsIds(List.of("G-1", "G-2"));
        assertThat(capturedDelete().getSqlSegment()).contains("goods_id IN");
    }

    @DisplayName("批量删除：空集合不生成 IN ()，直接返回 0")
    @Test
    void deleteWithEmptyCollectionIsNoop() {
        assertThat(repository.deleteByPromotionIdAndSkuIds(PROMOTION_ID, List.of()))
                .isZero();
        assertThat(repository.deleteByPromotionIds(List.of())).isZero();
        assertThat(repository.deleteByGoodsIds(List.of())).isZero();
        assertThat(repository.deleteByGoodsIds(null)).isZero();
        verify(mapper, never()).delete(any());
    }

    private AbstractWrapper<PromotionGoods, ?, ?> capturedQuery() {
        ArgumentCaptor<Wrapper<PromotionGoods>> captor = wrapperCaptor();
        verify(mapper, org.mockito.Mockito.atLeastOnce()).selectList(captor.capture());
        return (AbstractWrapper<PromotionGoods, ?, ?>) captor.getValue();
    }

    private AbstractWrapper<PromotionGoods, ?, ?> capturedUpdate() {
        ArgumentCaptor<Wrapper<PromotionGoods>> captor = wrapperCaptor();
        verify(mapper, org.mockito.Mockito.atLeastOnce()).update(any(), captor.capture());
        return (AbstractWrapper<PromotionGoods, ?, ?>) captor.getValue();
    }

    private AbstractWrapper<PromotionGoods, ?, ?> capturedDelete() {
        ArgumentCaptor<Wrapper<PromotionGoods>> captor = wrapperCaptor();
        verify(mapper, org.mockito.Mockito.atLeastOnce()).delete(captor.capture());
        return (AbstractWrapper<PromotionGoods, ?, ?>) captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<Wrapper<PromotionGoods>> wrapperCaptor() {
        return (ArgumentCaptor<Wrapper<PromotionGoods>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Wrapper.class);
    }
}
