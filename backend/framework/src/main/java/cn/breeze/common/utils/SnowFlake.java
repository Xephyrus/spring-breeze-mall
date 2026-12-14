package cn.breeze.common.utils;

import lombok.extern.slf4j.Slf4j;

/**
 * 雪花分布式 ID 生成器。
 *
 * <p>原实现委托 Hutool 的 {@code Snowflake}，现改为项目内实现（Twitter snowflake 标准布局）：
 * 1 位符号位 + 41 位毫秒时间戳 + 5 位机房 + 5 位机器 + 12 位序列号。
 * 与 Hutool 行为一致：时钟回拨时等待，序列号用完时自旋到下一毫秒。
 *
 * <p>ID 不保证与历史 Hutool 生成的 ID 可比（时间戳纪元一致），只保证唯一与递增趋势。
 *
 * @author Chopper
 */
@Slf4j
public final class SnowFlake {

    /** 起始时间戳（2020-01-01），与常见 snowflake 实现一致 */
    private static final long EPOCH = 1577836800000L;

    private static final long WORKER_ID_BITS = 5L;
    private static final long DATACENTER_ID_BITS = 5L;
    private static final long SEQUENCE_BITS = 12L;

    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;

    /** 静态初始化的锁，避免对 Class 对象加锁 */
    private static final Object INIT_LOCK = new Object();

    private static SnowFlake instance;

    /** 实例级锁，避免对 this 加锁 */
    private final Object lock = new Object();

    private final long workerId;
    private final long datacenterId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;

    private SnowFlake(long workerId, long datacenterId) {
        if (workerId < 0 || workerId > MAX_WORKER_ID) {
            throw new IllegalArgumentException("workerId 超出范围: " + workerId);
        }
        if (datacenterId < 0 || datacenterId > MAX_DATACENTER_ID) {
            throw new IllegalArgumentException("datacenterId 超出范围: " + datacenterId);
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    /**
     * 初始化配置。
     *
     * @param workerId     机器 id
     * @param datacenterId 机房 id
     */
    public static void initialize(long workerId, long datacenterId) {
        synchronized (INIT_LOCK) {
            instance = new SnowFlake(workerId, datacenterId);
        }
    }

    /**
     * 生成下一个 ID。
     *
     * @return 雪花 ID
     */
    public static long getId() {
        return holder().nextId();
    }

    /**
     * 生成带前缀的字符串。
     *
     * @param prefix 前缀
     * @return 结果
     */
    public static String createStr(String prefix) {
        return prefix + getId();
    }

    /**
     * 生成 ID 字符串。
     *
     * @return 雪花 ID 字符串
     */
    public static String getIdStr() {
        return Long.toString(getId());
    }

    private static SnowFlake holder() {
        synchronized (INIT_LOCK) {
            if (instance == null) {
                instance = new SnowFlake(1L, 1L);
            }
            return instance;
        }
    }

    /**
     * 生成下一个 ID（同一实例内序列号递增）。
     *
     * @return 雪花 ID
     */
    public long nextId() {
        synchronized (lock) {
            long timestamp = System.currentTimeMillis();
            if (timestamp < lastTimestamp) {
                // 时钟回拨：等待追平
                long offset = lastTimestamp - timestamp;
                log.warn("检测到时钟回拨 {}ms，等待恢复", offset);
                timestamp = waitUntil(lastTimestamp);
            }
            if (timestamp == lastTimestamp) {
                sequence = (sequence + 1) & SEQUENCE_MASK;
                if (sequence == 0) {
                    timestamp = waitUntil(lastTimestamp + 1);
                }
            } else {
                sequence = 0L;
            }
            lastTimestamp = timestamp;
            return ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
                    | (datacenterId << DATACENTER_ID_SHIFT)
                    | (workerId << WORKER_ID_SHIFT)
                    | sequence;
        }
    }

    private long waitUntil(long target) {
        long timestamp = System.currentTimeMillis();
        while (timestamp < target) {
            timestamp = System.currentTimeMillis();
        }
        return timestamp;
    }
}
