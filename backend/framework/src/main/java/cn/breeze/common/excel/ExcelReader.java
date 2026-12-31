package cn.breeze.common.excel;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Excel 读取器：对齐项目里用到的 Hutool {@code ExcelReader} 行为子集。
 *
 * <p>默认 {@code ignoreEmptyRow=true}：与 Hutool 一致，跳过空行。业务侧常见写法
 * {@code read(1, getRowCount())} 会把 {@code lastRowNum+1} 读进来，若不忽略空行会多出一行空数据。
 */
public final class ExcelReader implements Closeable {

    private final Workbook workbook;
    private final Sheet sheet;
    private final DataFormatter formatter = new DataFormatter();
    private boolean ignoreEmptyRow = true;

    ExcelReader(InputStream inputStream) {
        try {
            this.workbook = WorkbookFactory.create(inputStream);
            this.sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : workbook.createSheet();
        } catch (IOException e) {
            throw new IllegalStateException("读取 Excel 失败", e);
        }
    }

    /**
     * 是否跳过空行（默认 {@code true}，对齐 Hutool）。
     */
    public ExcelReader setIgnoreEmptyRow(boolean ignoreEmptyRow) {
        this.ignoreEmptyRow = ignoreEmptyRow;
        return this;
    }

    /**
     * 物理行数口径：最后一行下标 + 1（与 Hutool 常见用法一致）。
     */
    public int getRowCount() {
        if (sheet.getPhysicalNumberOfRows() == 0) {
            return 0;
        }
        return sheet.getLastRowNum() + 1;
    }

    /** 从 {@code startRowIndex} 读到末尾（含）。 */
    public List<List<Object>> read(int startRowIndex) {
        return read(startRowIndex, Math.max(getRowCount() - 1, startRowIndex - 1));
    }

    /** 读取闭区间 [{@code startRowIndex}, {@code endRowIndex}]。 */
    public List<List<Object>> read(int startRowIndex, int endRowIndex) {
        List<List<Object>> rows = new ArrayList<>();
        if (endRowIndex < startRowIndex) {
            return rows;
        }
        for (int i = startRowIndex; i <= endRowIndex; i++) {
            Row row = sheet.getRow(i);
            List<Object> cells = readRowCells(row);
            if (ignoreEmptyRow && isEmptyRow(cells)) {
                continue;
            }
            rows.add(cells);
        }
        return rows;
    }

    private List<Object> readRowCells(Row row) {
        List<Object> cells = new ArrayList<>();
        if (row == null) {
            return cells;
        }
        int lastCell = row.getLastCellNum();
        if (lastCell < 0) {
            return cells;
        }
        for (int c = 0; c < lastCell; c++) {
            cells.add(readCell(row.getCell(c)));
        }
        return cells;
    }

    private static boolean isEmptyRow(List<Object> cells) {
        if (cells == null || cells.isEmpty()) {
            return true;
        }
        for (Object cell : cells) {
            if (cell == null) {
                continue;
            }
            if (cell instanceof String text) {
                if (!text.isBlank()) {
                    return false;
                }
                continue;
            }
            return false;
        }
        return true;
    }

    private Object readCell(Cell cell) {
        if (cell == null) {
            return null;
        }
        CellType type = cell.getCellType();
        if (type == CellType.FORMULA) {
            type = cell.getCachedFormulaResultType();
        }
        return switch (type) {
            case STRING -> cell.getStringCellValue();
            case BOOLEAN -> cell.getBooleanCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    LocalDateTime dateTime = cell.getLocalDateTimeCellValue();
                    // Hutool 对 1899 年基准的纯时间单元格返回 LocalTime。
                    if (dateTime.getYear() == 1899) {
                        yield dateTime.toLocalTime();
                    }
                    yield Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
                }
                double number = cell.getNumericCellValue();
                String format = cell.getCellStyle() == null
                        ? null
                        : cell.getCellStyle().getDataFormatString();
                // 对齐 Hutool NumericCellValue：格式串不含小数点且值为精确整数时返回 Long。
                if (format != null && !format.contains(".")) {
                    long asLong = (long) number;
                    if ((double) asLong == number) {
                        yield asLong;
                    }
                }
                yield number;
            }
            case BLANK -> null;
            default -> formatter.formatCellValue(cell);
        };
    }

    @Override
    public void close() {
        try {
            workbook.close();
        } catch (IOException ignored) {
            // ignore
        }
    }
}
