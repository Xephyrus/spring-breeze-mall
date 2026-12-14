package cn.breeze.common.utils;

import java.util.UUID;

/**
 * ID 工具：替代 Hutool 的 {@code IdUtil}。
 *
 * <p>UUID 用 JDK {@link UUID}；雪花 ID 复用项目已有的 {@link SnowFlake}，
 * 避免为两个方法引入整包第三方工具。
 *
 * @author Bulishi
 */
public final class Ids {

    private Ids() {}

    /**
     * 32 位无横线小写 UUID（等价于 Hutool {@code fastSimpleUUID}）。
     *
     * @return UUID 字符串
     */
    public static String fastSimpleUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 带横线小写 UUID（等价于 Hutool {@code simpleUUID}）。
     *
     * @return UUID 字符串
     */
    public static String simpleUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * 雪花 ID 字符串。
     *
     * @return 雪花 ID
     */
    public static String snowflakeNextIdStr() {
        return SnowFlake.getIdStr();
    }

    /**
     * 雪花 ID 字符串（保留 Hutool 方法名，便于逐处替换）。
     *
     * @return 雪花 ID
     */
    public static String getSnowflakeNextIdStr() {
        return SnowFlake.getIdStr();
    }

    /**
     * 雪花 ID（保留 Hutool 方法名）。
     *
     * @return 雪花 ID
     */
    public static long getSnowflakeNextId() {
        return SnowFlake.getId();
    }

    /**
     * 雪花 ID。
     *
     * @return 雪花 ID
     */
    public static long snowflakeNextId() {
        return SnowFlake.getId();
    }
}
