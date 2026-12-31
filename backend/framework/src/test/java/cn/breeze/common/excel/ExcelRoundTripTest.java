package cn.breeze.common.excel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExcelRoundTripTest {

    @Test
    @DisplayName("xlsx：表头+数据行写出后再读回")
    void writeAndReadXlsx() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        try {
            writer.writeHeadRow(List.of("卡号", "卡密"));
            writer.writeRow(List.of("A001", "SECRET"));
            writer.write(List.of(List.of("A002", "S2")), false);
            writer.flush(out, false);
        } finally {
            writer.close();
        }

        try (ExcelReader reader = ExcelUtil.getReader(new ByteArrayInputStream(out.toByteArray()))) {
            assertTrue(reader.getRowCount() >= 3);
            List<List<Object>> rows = reader.read(1, reader.getRowCount() - 1);
            assertEquals(2, rows.size());
            assertEquals("A001", String.valueOf(rows.get(0).get(0)));
            assertEquals("SECRET", String.valueOf(rows.get(0).get(1)));
            assertEquals("A002", String.valueOf(rows.get(1).get(0)));
        }
    }

    @Test
    @DisplayName("对齐 Hutool：read(1, getRowCount()) 不因越界空行失败")
    void readWithInclusiveGetRowCountSkipsTrailingEmpty() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        try {
            writer.writeHeadRow(List.of("c1", "c2", "c3"));
            writer.writeRow(List.of("v1", "v2", "v3"));
            writer.flush(out, false);
        } finally {
            writer.close();
        }

        try (ExcelReader reader = ExcelUtil.getReader(new ByteArrayInputStream(out.toByteArray()))) {
            // Goods/Order 历史写法：end 取 getRowCount()（= lastRowNum+1），会扫到空行
            List<List<Object>> rows = reader.read(1, reader.getRowCount());
            assertEquals(1, rows.size());
            assertEquals(3, rows.get(0).size());
            assertEquals("v1", String.valueOf(rows.get(0).get(0)));
        }
    }
}
