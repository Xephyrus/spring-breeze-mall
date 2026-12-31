package cn.breeze.common.excel;

import java.io.InputStream;

/**
 * Excel 工厂：替代 Hutool {@code cn.hutool.poi.excel.ExcelUtil}。
 *
 * <p>基于 Apache POI，不引入其它第三方 Excel 库。
 */
public final class ExcelUtil {

    private ExcelUtil() {}

    /** 创建 .xls（HSSF）写出器。 */
    public static ExcelWriter getWriter() {
        return getWriter(false);
    }

    /**
     * 创建写出器。
     *
     * @param xlsx {@code true} 为 .xlsx，{@code false} 为 .xls
     */
    public static ExcelWriter getWriter(boolean xlsx) {
        return new ExcelWriter(xlsx);
    }

    /** 从输入流创建读取器（自动识别 xls/xlsx）。 */
    public static ExcelReader getReader(InputStream inputStream) {
        return new ExcelReader(inputStream);
    }
}
