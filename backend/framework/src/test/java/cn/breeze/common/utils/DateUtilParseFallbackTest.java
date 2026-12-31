package cn.breeze.common.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import org.junit.jupiter.api.Test;

class DateUtilParseFallbackTest {

    @Test
    void parsesStandardFormatsAndRejectsUnparseableInput() {
        Date parsed = DateUtil.parse("2026-12-15 12:00:00");
        assertNotNull(parsed);
        assertEquals("2026-12-15 12:00:00", DateUtil.toString(parsed, DateUtil.STANDARD_FORMAT));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.parse("not-a-date"));
    }

    @Test
    void toDateKeepsFallbackBehaviorOnMalformedDate() {
        assertNotNull(DateUtil.toDate("not-a-date", "yyyy-MM-dd"));
    }

    @Test
    void invalidPatternIsStillReportedAsIllegalArgumentException() {
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> DateUtil.parse("2026-12-15", "["));

        assertTrue(error.getMessage().contains("无法按格式"));
    }
}
