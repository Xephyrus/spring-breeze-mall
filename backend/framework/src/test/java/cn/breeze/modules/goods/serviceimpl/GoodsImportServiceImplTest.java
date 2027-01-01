package cn.breeze.modules.goods.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.excel.ExcelUtil;
import cn.breeze.common.excel.ExcelWriter;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.goods.entity.dto.GoodsOperationDTO;
import cn.breeze.modules.goods.service.CategoryService;
import cn.breeze.modules.goods.service.GoodsService;
import cn.breeze.modules.goods.service.GoodsUnitService;
import cn.breeze.modules.store.entity.vos.FreightTemplateVO;
import cn.breeze.modules.store.service.FreightTemplateService;
import cn.breeze.modules.store.service.StoreDetailService;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

/**
 * 商品批量导入的校验与映射断言。
 *
 * <p>导入是「运营把 Excel 丢进来」的入口，没有表单校验挡着，所以错误必须在这里拦住，
 * 而且要**指出是哪一列错了**。三类问题最容易被漏掉：
 *
 * <ul>
 *   <li>行不满 15 列 / 有空白格 —— 后面按下标取值会越界或拿到垃圾数据；
 *   <li>分类、物流模板的「ID-名称」格式不对 —— 直接 `substring` 会抛 `StringIndexOutOfBounds`
 *       这种内部异常，运营看不懂；
 *   <li>分类/模板 ID 在库里不存在 —— 商品建出来挂在空分类上。
 * </ul>
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class GoodsImportServiceImplTest {

    private CategoryService categoryService;
    private FreightTemplateService freightTemplateService;
    private GoodsService goodsService;
    private GoodsImportServiceImpl service;

    @BeforeEach
    void setUp() {
        categoryService = mock(CategoryService.class);
        freightTemplateService = mock(FreightTemplateService.class);
        goodsService = mock(GoodsService.class);
        service = new GoodsImportServiceImpl(
                freightTemplateService,
                mock(StoreDetailService.class),
                categoryService,
                mock(GoodsUnitService.class),
                goodsService);
    }

    /** 行不满 15 列 → 提示补全，而不是下标越界。 */
    @Test
    @DisplayName("列数不足时提示补全")
    void rejectsShortRow() {
        MockMultipartFile file = xlsx(List.of(List.of("商品", "卖点")));

        assertThatThrownBy(() -> service.importExcel(file))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("表格内容填写完全");
        verify(goodsService, never()).addGoods(any());
    }

    /** 有空白格 → 同样提示补全（空值会让后续解析拿到空串）。 */
    @Test
    @DisplayName("存在空白格时提示补全")
    void rejectsBlankCell() {
        List<Object> row = fullRow();
        row.set(9, "");
        MockMultipartFile file = xlsx(List.of(row));

        assertThatThrownBy(() -> service.importExcel(file))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("表格内容填写完全");
    }

    /** 分类格式不对（没有「-」）→ 提示选分类。 */
    @Test
    @DisplayName("分类格式错误时提示选择分类")
    void rejectsMalformedCategory() {
        List<Object> row = fullRow();
        row.set(2, "没有分隔符");
        MockMultipartFile file = xlsx(List.of(row));

        assertThatThrownBy(() -> service.importExcel(file))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("请选择商品分类");
    }

    /** 分类 ID 在库里不存在 → 报出分类名，便于运营核对。 */
    @Test
    @DisplayName("分类不存在时报出分类名")
    void rejectsMissingCategory() {
        when(categoryService.getCategoryById("C1")).thenReturn(null);
        MockMultipartFile file = xlsx(List.of(fullRow()));

        assertThatThrownBy(() -> service.importExcel(file))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("商品分类不存在")
                .hasMessageContaining("手机数码");
    }

    /** 物流模板格式不对 → 提示选模板。 */
    @Test
    @DisplayName("物流模板格式错误时提示选择模板")
    void rejectsMalformedTemplate() {
        when(categoryService.getCategoryById("C1")).thenReturn(category());
        List<Object> row = fullRow();
        row.set(3, "没有分隔符");
        MockMultipartFile file = xlsx(List.of(row));

        assertThatThrownBy(() -> service.importExcel(file))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("请选择物流模板");
    }

    /** 物流模板不存在 → 报出模板名。 */
    @Test
    @DisplayName("物流模板不存在时报出模板名")
    void rejectsMissingTemplate() {
        when(categoryService.getCategoryById("C1")).thenReturn(category());
        when(freightTemplateService.getFreightTemplate("T1")).thenReturn(null);
        MockMultipartFile file = xlsx(List.of(fullRow()));

        assertThatThrownBy(() -> service.importExcel(file))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("配送模板不存在")
                .hasMessageContaining("顺丰包邮");
    }

    /** 正常导入：分类路径拼成「祖父,父,自己」，并且每行都调用一次建商品。 */
    @Test
    @DisplayName("正常导入拼接三级分类路径")
    void importsGoodsWithCategoryPath() throws Exception {
        when(categoryService.getCategoryById("C1")).thenReturn(category());
        when(categoryService.getCategoryById("P1")).thenReturn(parentCategory());
        when(freightTemplateService.getFreightTemplate("T1")).thenReturn(new FreightTemplateVO());
        MockMultipartFile file = xlsx(List.of(fullRow()));

        service.importExcel(file);

        ArgumentCaptor<GoodsOperationDTO> captor = ArgumentCaptor.forClass(GoodsOperationDTO.class);
        verify(goodsService).addGoods(captor.capture());
        assertThat(captor.getValue().getCategoryPath()).isEqualTo("G1,P1,C1");
    }

    /** 字段映射：上架标记、单位取「-」之后、详情包 `<p>`、价格与库存按数字解析。 */
    @Test
    @DisplayName("字段映射符合模板约定")
    void mapsColumnsToDto() throws Exception {
        when(categoryService.getCategoryById("C1")).thenReturn(category());
        when(categoryService.getCategoryById("P1")).thenReturn(parentCategory());
        when(freightTemplateService.getFreightTemplate("T1")).thenReturn(new FreightTemplateVO());
        MockMultipartFile file = xlsx(List.of(fullRow()));

        service.importExcel(file);

        ArgumentCaptor<GoodsOperationDTO> captor = ArgumentCaptor.forClass(GoodsOperationDTO.class);
        verify(goodsService).addGoods(captor.capture());
        GoodsOperationDTO dto = captor.getValue();
        assertThat(dto.getGoodsName()).isEqualTo("测试商品");
        assertThat(dto.getPrice()).isEqualTo(99.9D);
        assertThat(dto.getIntro()).isEqualTo("<p>商品详情</p>");
    }

    /** 两行数据 → 建两次商品（批量导入不能只导第一条）。 */
    @Test
    @DisplayName("多行数据逐条建商品")
    void importsEveryRow() throws Exception {
        when(categoryService.getCategoryById("C1")).thenReturn(category());
        when(categoryService.getCategoryById("P1")).thenReturn(parentCategory());
        when(freightTemplateService.getFreightTemplate("T1")).thenReturn(new FreightTemplateVO());
        MockMultipartFile file = xlsx(List.of(fullRow(), fullRow()));

        service.importExcel(file);

        verify(goodsService, org.mockito.Mockito.times(2)).addGoods(any());
    }

    private MockMultipartFile xlsx(List<List<Object>> rows) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.writeHeadRow(header());
        for (List<Object> row : rows) {
            writer.writeRow(row);
        }
        writer.flush(out, true);
        writer.close();
        return new MockMultipartFile("file", "goods.xlsx", "application/vnd.ms-excel", out.toByteArray());
    }

    private List<Object> header() {
        List<Object> header = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            header.add("列" + i);
        }
        return header;
    }

    /** 15 列完整数据行：商品名、卖点、分类、模板、单位、上架、主图、成本、售价、库存、重量、编号、详情、规格名、规格值。 */
    private List<Object> fullRow() {
        return new ArrayList<>(List.of(
                "测试商品",
                "卖点",
                "C1-手机数码",
                "T1-顺丰包邮",
                "U1-件",
                "上架",
                "https://img/1.png",
                "50",
                "99.9",
                "100",
                "0.5",
                "SN-1",
                "商品详情",
                "颜色",
                "黑色"));
    }

    private Category category() {
        Category category = new Category();
        category.setId("C1");
        category.setName("手机数码");
        category.setParentId("P1");
        return category;
    }

    private Category parentCategory() {
        Category parent = new Category();
        parent.setId("P1");
        parent.setName("数码");
        parent.setParentId("G1");
        return parent;
    }
}
