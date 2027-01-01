package cn.breeze.common.excel;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Excel 写出器：对齐项目里用到的 Hutool {@code ExcelWriter} 行为子集。
 */
public final class ExcelWriter implements Closeable {

    private final Workbook workbook;
    private Sheet sheet;
    private int currentRow;
    private final Map<String, String> headerAlias = new LinkedHashMap<>();
    private boolean onlyAlias;
    private CellStyle dateStyle;

    ExcelWriter(boolean xlsx) {
        this.workbook = xlsx ? new XSSFWorkbook() : new HSSFWorkbook();
        this.sheet = workbook.createSheet("sheet1");
        this.currentRow = 0;
    }

    public Workbook getWorkbook() {
        return workbook;
    }

    public void setSheet(String sheetName) {
        Sheet existing = workbook.getSheet(sheetName);
        if (existing == null) {
            sheet = workbook.createSheet(sheetName);
            currentRow = 0;
        } else {
            sheet = existing;
            currentRow = sheet.getLastRowNum() + 1;
            if (sheet.getPhysicalNumberOfRows() == 0) {
                currentRow = 0;
            }
        }
    }

    public void setSheet(int index) {
        sheet = workbook.getSheetAt(index);
        currentRow = sheet.getPhysicalNumberOfRows() == 0 ? 0 : sheet.getLastRowNum() + 1;
    }

    public void renameSheet(int index, String sheetName) {
        workbook.setSheetName(index, sheetName);
        sheet = workbook.getSheetAt(index);
    }

    public void addHeaderAlias(String field, String alias) {
        headerAlias.put(field, alias);
    }

    public void setOnlyAlias(boolean onlyAlias) {
        this.onlyAlias = onlyAlias;
    }

    public void writeHeadRow(Iterable<?> headers) {
        writeCellRow(headers);
    }

    public void writeRow(Iterable<?> values) {
        writeCellRow(values);
    }

    /**
     * 兼容旧调用 {@code writeRow(list, false)}：第二参数对 List 无意义，仅写出一行。
     */
    public void writeRow(Iterable<?> values, boolean ignored) {
        writeCellRow(values);
    }

    /**
     * 写出 Map 行；{@code isWriteKeyAsHead=true} 时先写键作表头，再写值。
     */
    public void writeRow(Map<?, ?> rowData, boolean isWriteKeyAsHead) {
        if (rowData == null) {
            return;
        }
        if (isWriteKeyAsHead) {
            writeHeadRow(rowData.keySet());
        }
        writeRow(rowData.values());
    }

    /** 写出多行（不自动写表头）。 */
    public void write(Collection<?> rows) {
        write(rows, false);
    }

    /**
     * 写出多行。元素可为 {@link List}、{@link Map} 或 JavaBean。
     *
     * @param writeKeyAsHead 对 Map/Bean 是否先写表头
     */
    public void write(Collection<?> rows, boolean writeKeyAsHead) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        Object first = firstNonNull(rows);
        if (first == null) {
            return;
        }
        if (first instanceof Iterable<?> && !(first instanceof Map)) {
            for (Object row : rows) {
                if (row instanceof Iterable<?> iterable && !(row instanceof Map)) {
                    writeRow(iterable);
                }
            }
            return;
        }
        if (first instanceof Map) {
            boolean headWritten = false;
            for (Object row : rows) {
                if (!(row instanceof Map<?, ?> map)) {
                    continue;
                }
                if (writeKeyAsHead && !headWritten) {
                    writeHeadRow(map.keySet());
                    headWritten = true;
                }
                writeRow(map.values());
            }
            return;
        }
        // JavaBean + headerAlias
        List<String> fields = resolveBeanFields(first);
        if (writeKeyAsHead) {
            List<String> heads = new ArrayList<>();
            for (String field : fields) {
                heads.add(headerAlias.getOrDefault(field, field));
            }
            writeHeadRow(heads);
        }
        for (Object bean : rows) {
            if (bean == null) {
                continue;
            }
            Map<String, Object> values = beanToMap(bean);
            List<Object> row = new ArrayList<>();
            for (String field : fields) {
                row.add(values.get(field));
            }
            writeRow(row);
        }
    }

    public void addSelect(CellRangeAddressList addressList, String[] options) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createExplicitListConstraint(options);
        DataValidation validation = helper.createValidation(constraint, addressList);
        validation.setSuppressDropDownArrow(true);
        validation.setShowErrorBox(true);
        sheet.addValidationData(validation);
    }

    /** 写出到流，不关闭流。 */
    public void flush(OutputStream out) {
        flush(out, false);
    }

    public void flush(OutputStream out, boolean isCloseOut) {
        try {
            workbook.write(out);
            out.flush();
        } catch (IOException e) {
            throw new IllegalStateException("写出 Excel 失败", e);
        } finally {
            if (isCloseOut) {
                try {
                    out.close();
                } catch (IOException ignored) {
                    // ignore
                }
            }
        }
    }

    @Override
    public void close() {
        try {
            workbook.close();
        } catch (IOException ignored) {
            // ignore
        }
    }

    private void writeCellRow(Iterable<?> values) {
        Row row = sheet.createRow(currentRow++);
        int col = 0;
        if (values == null) {
            return;
        }
        for (Object value : values) {
            Cell cell = row.createCell(col++);
            setCellValue(cell, value);
        }
    }

    private void setCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setBlank();
            return;
        }
        if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
            return;
        }
        if (value instanceof Boolean bool) {
            cell.setCellValue(bool);
            return;
        }
        if (value instanceof Date date) {
            cell.setCellStyle(getDateStyle());
            cell.setCellValue(date);
            return;
        }
        cell.setCellValue(String.valueOf(value));
    }

    /** 对齐 Hutool/POI 的默认日期样式，避免 Date 值显示成 Excel 序列号。 */
    private CellStyle getDateStyle() {
        if (dateStyle == null) {
            dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("m/d/yy h:mm"));
        }
        return dateStyle;
    }

    private List<String> resolveBeanFields(Object bean) {
        // 对齐 Hutool：onlyAlias=true 时只输出别名表中的列；false 时输出 Bean 全部字段。
        if (onlyAlias) {
            return new ArrayList<>(headerAlias.keySet());
        }
        return new ArrayList<>(beanToMap(bean).keySet());
    }

    private static Map<String, Object> beanToMap(Object bean) {
        if (bean instanceof Map<?, ?> map) {
            Map<String, Object> result = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                result.put(String.valueOf(entry.getKey()), entry.getValue());
            }
            return result;
        }
        // 不能经 JSON 中转：JsonUtil 会把 Date 转成字符串并省略 null 字段，
        // 导致导出的日期单元格类型和列结构都与 Hutool Bean 写出不一致。
        return reflectGetters(bean);
    }

    private static Map<String, Object> reflectGetters(Object bean) {
        Map<String, Object> map = new TreeMap<>();
        for (Method method : bean.getClass().getMethods()) {
            String name = method.getName();
            if (method.getParameterCount() != 0 || method.getDeclaringClass() == Object.class) {
                continue;
            }
            String field;
            if (name.startsWith("get") && name.length() > 3) {
                field = Character.toLowerCase(name.charAt(3)) + name.substring(4);
            } else if (name.startsWith("is") && name.length() > 2) {
                field = Character.toLowerCase(name.charAt(2)) + name.substring(3);
            } else {
                continue;
            }
            try {
                map.put(field, method.invoke(bean));
            } catch (ReflectiveOperationException ignored) {
                // skip
            }
        }
        return new LinkedHashMap<>(map);
    }

    private static Object firstNonNull(Collection<?> rows) {
        for (Object row : rows) {
            if (row != null) {
                return row;
            }
        }
        return null;
    }
}
