package cn.breeze.common.excel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

/**
 * 对齐 Hutool NumericCellValue：整值 Long、带小数格式 Double、日期 Date、1899 纯时间 LocalTime。
 */
class ExcelReaderCellTypeTest {

    @Test
    void numericAndDateCellsUseHutoolCompatibleTypes() throws Exception {
        byte[] bytes;
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("data");
            Row row = sheet.createRow(0);
            row.createCell(0).setCellValue(42);

            CellStyle decimalStyle = workbook.createCellStyle();
            decimalStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));
            Cell decimalFormatted = row.createCell(1);
            decimalFormatted.setCellValue(42);
            decimalFormatted.setCellStyle(decimalStyle);

            row.createCell(2).setCellValue(42.5);

            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("m/d/yy h:mm"));
            Cell dateCell = row.createCell(3);
            dateCell.setCellValue(new Date(0L));
            dateCell.setCellStyle(dateStyle);

            Cell timeCell = row.createCell(4);
            timeCell.setCellValue(0.5);
            timeCell.setCellStyle(dateStyle);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            bytes = out.toByteArray();
        }

        try (ExcelReader reader = ExcelUtil.getReader(new ByteArrayInputStream(bytes))) {
            List<Object> cells = reader.read(0).get(0);
            assertEquals(42L, assertInstanceOf(Long.class, cells.get(0)));
            assertEquals(42.0, assertInstanceOf(Double.class, cells.get(1)));
            assertEquals(42.5, assertInstanceOf(Double.class, cells.get(2)));
            assertEquals(new Date(0L), assertInstanceOf(Date.class, cells.get(3)));
            assertEquals(LocalTime.of(12, 0), assertInstanceOf(LocalTime.class, cells.get(4)));
        }
    }
}
