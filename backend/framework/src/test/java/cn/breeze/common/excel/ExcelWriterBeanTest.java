package cn.breeze.common.excel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Date;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

/**
 * Bean 导出必须保留原始 Date 类型和 null 字段对应的列，不能经 JSON 中转。
 */
class ExcelWriterBeanTest {

    public static class ExportBean {
        private String name;
        private Date createTime;
        private String optional;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Date getCreateTime() {
            return createTime;
        }

        public void setCreateTime(Date createTime) {
            this.createTime = createTime;
        }

        public String getOptional() {
            return optional;
        }

        public void setOptional(String optional) {
            this.optional = optional;
        }
    }

    @Test
    void beanExportKeepsDateCellAndNullColumn() throws Exception {
        ExportBean bean = new ExportBean();
        bean.setName("alpha");
        bean.setCreateTime(new Date(0L));
        bean.setOptional(null);
        byte[] bytes = write(false, bean);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(0);
            assertEquals("createTime", header.getCell(0).getStringCellValue());
            assertEquals("name", header.getCell(1).getStringCellValue());
            assertEquals("optional", header.getCell(2).getStringCellValue());

            Row row = sheet.getRow(1);
            Cell dateCell = row.getCell(0);
            assertEquals(CellType.NUMERIC, dateCell.getCellType());
            assertTrue(DateUtil.isCellDateFormatted(dateCell));
            assertEquals("m/d/yy h:mm", dateCell.getCellStyle().getDataFormatString());
            assertEquals(new Date(0L), dateCell.getDateCellValue());
            assertEquals("alpha", row.getCell(1).getStringCellValue());
            assertEquals(CellType.BLANK, row.getCell(2).getCellType());
        }
    }

    @Test
    void aliasedBeanExportKeepsDateCell() throws Exception {
        ExportBean bean = new ExportBean();
        bean.setName("alpha");
        bean.setCreateTime(new Date(0L));
        byte[] bytes = write(true, bean);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertEquals("名称", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("时间", sheet.getRow(0).getCell(1).getStringCellValue());
            Cell dateCell = sheet.getRow(1).getCell(1);
            assertEquals(CellType.NUMERIC, dateCell.getCellType());
            assertTrue(DateUtil.isCellDateFormatted(dateCell));
            assertEquals(new Date(0L), dateCell.getDateCellValue());
        }
    }

    private static byte[] write(boolean aliased, ExportBean bean) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        try {
            if (aliased) {
                writer.addHeaderAlias("name", "名称");
                writer.addHeaderAlias("createTime", "时间");
                writer.setOnlyAlias(true);
            }
            writer.write(List.of(bean), true);
            writer.flush(out, false);
        } finally {
            writer.close();
        }
        return out.toByteArray();
    }
}
