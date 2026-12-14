package cn.breeze.common.utils;

import java.io.Closeable;
import java.io.InputStream;

/**
 * IO 工具：替代 Hutool 的 {@code IoUtil} 中项目实际用到的关闭方法。
 *
 * @author Bulishi
 */
public final class IoUtils {

    private IoUtils() {}

    /**
     * 安静关闭，忽略异常（用于 finally/导出流的兜底关闭）。
     *
     * @param closeable 可关闭对象
     */
    public static void closeQuietly(Closeable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception ignored) {
            // 关闭失败不掩盖业务异常
        }
    }

    /**
     * 安静关闭输入流。
     *
     * @param inputStream 输入流
     */
    public static void closeQuietly(InputStream inputStream) {
        closeQuietly((Closeable) inputStream);
    }
}
