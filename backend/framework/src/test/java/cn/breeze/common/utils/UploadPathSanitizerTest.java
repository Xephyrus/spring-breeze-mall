package cn.breeze.common.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cn.breeze.common.exception.ServiceException;
import org.junit.jupiter.api.Test;

/**
 * 上传目录路径消毒：默认分组与路径穿越拒绝。
 */
class UploadPathSanitizerTest {

    @Test
    void blankBecomesDefault() {
        assertEquals("default", UploadPathSanitizer.normalizeDirectoryPath(null));
        assertEquals("default", UploadPathSanitizer.normalizeDirectoryPath(""));
        assertEquals("default", UploadPathSanitizer.normalizeDirectoryPath("undefined"));
    }

    @Test
    void normalPathKept() {
        assertEquals("album/2026", UploadPathSanitizer.normalizeDirectoryPath("/album/2026/"));
    }

    @Test
    void traversalRejected() {
        assertThrows(ServiceException.class, () -> UploadPathSanitizer.normalizeDirectoryPath("../etc"));
        assertThrows(ServiceException.class, () -> UploadPathSanitizer.normalizeDirectoryPath("a/../../b"));
        assertThrows(ServiceException.class, () -> UploadPathSanitizer.normalizeDirectoryPath("a/./b"));
    }
}
