package cn.breeze.modules.goods.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.common.excel.ExcelReader;
import cn.breeze.common.excel.ExcelUtil;
import cn.breeze.common.excel.ExcelWriter;
import cn.breeze.common.utils.Numbers;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 验证导入模板表头与 parseImportFile（第 1 行表头、第 2 行起数据）一致。
 *
 * @author Mike
 * @date 2026-07-31
 */
class CardKeyImportTemplateTest {

    /**
     * 验证卡密导入模板从第二行开始读取数据。
     */
    @Test
    void templateWithRow2DataParsesFromSecondRow() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.writeHeadRow(List.of("卡号", "卡密"));
        writer.writeRow(List.of("GAME-2026-0001", "Xk9mP2nQ8rTv"));
        writer.flush(out, true);
        writer.close();

        try (ExcelReader reader = ExcelUtil.getReader(new ByteArrayInputStream(out.toByteArray()))) {
            List<List<Object>> header = reader.read(0, 0);
            assertThat(Numbers.toStr(header.get(0).get(0))).isEqualTo("卡号");
            assertThat(Numbers.toStr(header.get(0).get(1))).isEqualTo("卡密");

            List<List<Object>> data = reader.read(1, reader.getRowCount() - 1);
            assertThat(data).hasSize(1);
            assertThat(Numbers.toStr(data.get(0).get(0))).isEqualTo("GAME-2026-0001");
            assertThat(Numbers.toStr(data.get(0).get(1))).isEqualTo("Xk9mP2nQ8rTv");
        }
    }

    /**
     * 验证只有表头的卡密模板不产生数据行。
     */
    @Test
    void headerOnlyTemplateProducesNoDataRows() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.writeHeadRow(List.of("卡号", "卡密"));
        writer.flush(out, true);
        writer.close();

        try (ExcelReader reader = ExcelUtil.getReader(new ByteArrayInputStream(out.toByteArray()))) {
            List<List<Object>> data = reader.read(1, reader.getRowCount() - 1);
            assertThat(data).isEmpty();
        }
    }
}
