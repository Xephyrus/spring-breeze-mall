package cn.lili.common.utils;

import cn.lili.common.exception.ServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link FileMagicValidator} 的回归测试。
 *
 * <p>覆盖三类行为：</p>
 * <ul>
 *   <li>声明与真实类型一致 → 放行；</li>
 *   <li>声明是图片、真实是 PDF/exe → 拒绝（伪造 Content-Type 的主路径）；</li>
 *   <li>冷门格式（SVG 等识别不出的）→ 放行，避免误杀。</li>
 * </ul>
 */
class FileMagicValidatorTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            out[i] = (byte) values[i];
        }
        return out;
    }

    private static MockMultipartFile file(String name, String contentType, byte[] content) {
        return new MockMultipartFile("file", name, contentType, content);
    }

    @Test
    void pngWithImageContentTypePasses() {
        byte[] png = bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0);
        assertDoesNotThrow(() -> FileMagicValidator.validate(file("a.png", "image/png", png)));
    }

    @Test
    void jpegWithImageContentTypePasses() {
        byte[] jpg = bytes(0xFF, 0xD8, 0xFF, 0xE0, 0, 0x10, 'J', 'F', 'I', 'F');
        assertDoesNotThrow(() -> FileMagicValidator.validate(file("a.jpg", "image/jpeg", jpg)));
    }

    @Test
    void mp4WithVideoContentTypePasses() {
        byte[] mp4 = bytes(0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm');
        assertDoesNotThrow(() -> FileMagicValidator.validate(file("a.mp4", "video/mp4", mp4)));
    }

    @Test
    void pdfWithPdfContentTypePasses() {
        byte[] pdf = "%PDF-1.7".getBytes(StandardCharsets.US_ASCII);
        assertDoesNotThrow(() -> FileMagicValidator.validate(file("a.pdf", "application/pdf", pdf)));
    }

    @Test
    void pdfRenamedAsPngIsRejected() {
        byte[] pdf = "%PDF-1.7".getBytes(StandardCharsets.US_ASCII);
        assertThrows(ServiceException.class,
                () -> FileMagicValidator.validate(file("evil.png", "image/png", pdf)));
    }

    @Test
    void videoRenamedAsImageIsRejected() {
        byte[] mp4 = bytes(0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm');
        assertThrows(ServiceException.class,
                () -> FileMagicValidator.validate(file("evil.jpg", "image/jpeg", mp4)));
    }

    @Test
    void executableIsRejectedRegardlessOfContentType() {
        byte[] exe = bytes('M', 'Z', 0x90, 0x00, 3, 0, 0, 0);
        assertThrows(ServiceException.class,
                () -> FileMagicValidator.validate(file("evil.png", "image/png", exe)));
        byte[] elf = bytes(0x7F, 'E', 'L', 'F', 2, 1, 1, 0);
        assertThrows(ServiceException.class,
                () -> FileMagicValidator.validate(file("evil.bin", "video/mp4", elf)));
    }

    @Test
    void unknownMagicIsAllowedToAvoidFalseRejection() {
        // SVG 是文本、没有可识别的二进制魔数：允许上传
        byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> FileMagicValidator.validate(file("logo.svg", "image/svg+xml", svg)));
    }

    @Test
    void detectWorksDirectly() {
        assertEquals(FileMagicValidator.FileKind.IMAGE, FileMagicValidator.detect(bytes(0x89, 'P', 'N', 'G')));
        assertEquals(FileMagicValidator.FileKind.PDF, FileMagicValidator.detect(bytes('%', 'P', 'D', 'F')));
        assertEquals(FileMagicValidator.FileKind.EXECUTABLE, FileMagicValidator.detect(bytes('M', 'Z', 0, 0)));
        assertEquals(FileMagicValidator.FileKind.UNKNOWN, FileMagicValidator.detect(bytes(1, 2, 3, 4)));
        assertEquals(FileMagicValidator.FileKind.UNKNOWN, FileMagicValidator.detect(new byte[0]));
    }

    @Test
    void emptyFileIsRejected() {
        assertThrows(ServiceException.class,
                () -> FileMagicValidator.validate(file("empty.png", "image/png", new byte[0])));
    }
}
