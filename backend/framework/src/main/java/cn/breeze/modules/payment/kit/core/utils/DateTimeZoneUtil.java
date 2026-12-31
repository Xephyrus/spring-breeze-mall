package cn.breeze.modules.payment.kit.core.utils;

import cn.breeze.common.utils.Strings;
import java.io.Serializable;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;

/**
 * 微信支付时间格式工具（原 xk-time，已改为 JDK {@code java.time}）。
 *
 * <p>输出形态锁定为 {@code 2020-08-17T16:46:37+08:00}（无小数秒）。
 */
@Slf4j
public class DateTimeZoneUtil implements Serializable {

    private static final long serialVersionUID = -1331008203306650395L;

    private static final DateTimeFormatter OFFSET_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
    private static final DateTimeFormatter STANDARD_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String dateToTimeZone(long time) throws Exception {
        return dateToTimeZone(new Date(time));
    }

    public static String dateToTimeZone(Date date) throws Exception {
        if (date == null) {
            throw new Exception("date is not null");
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).format(OFFSET_FMT);
    }

    public static String timeZoneDateToStr(String str) throws Exception {
        if (Strings.isBlank(str)) {
            throw new Exception("str is not null");
        }
        ZonedDateTime zonedDateTime = ZonedDateTime.parse(str, OFFSET_FMT);
        return zonedDateTime.format(STANDARD_FMT);
    }
}
