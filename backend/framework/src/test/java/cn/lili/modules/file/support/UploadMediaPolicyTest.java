package cn.lili.modules.file.support;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 上传媒体策略测试。
 *
 * <p>背景：文件落到对象存储后由存储服务直接返回，后端加不了响应头。
 * SVG 是可执行文档，必须在**上传时**就把「附件下载」写进对象元数据。
 * 这组用例锁住判定规则，尤其是「扩展名优先于客户端声明的 Content-Type」——
 * 否则把 a.svg 声明成 image/png 就能绕过。
 *
 * @author Bulishi
 */
class UploadMediaPolicyTest {

    @ParameterizedTest
    @ValueSource(strings = {"logo.svg", "LOGO.SVG", "a.b.svg"})
    @DisplayName("扩展名是 svg：强制 image/svg+xml 且要求附件下载")
    void svgExtensionAlwaysAttachment(String filename) {
        UploadMediaPolicy.UploadMeta meta = UploadMediaPolicy.resolve(filename, "image/png");

        assertEquals("image/svg+xml", meta.contentType());
        assertTrue(meta.attachment());
    }

    @Test
    @DisplayName("客户端声明 image/svg+xml：即使文件名没有扩展名也按附件处理")
    void declaredSvgContentTypeAttachment() {
        UploadMediaPolicy.UploadMeta meta = UploadMediaPolicy.resolve("blob", "image/svg+xml");

        assertEquals("image/svg+xml", meta.contentType());
        assertTrue(meta.attachment());
    }

    @Test
    @DisplayName("普通图片/视频/PDF 不受影响，仍内联展示")
    void normalMediaIsInline() {
        for (String[] pair : new String[][]{
                {"a.png", "image/png"},
                {"a.jpg", "image/jpeg"},
                {"a.mp4", "video/mp4"},
                {"a.pdf", "application/pdf"}}) {
            UploadMediaPolicy.UploadMeta meta = UploadMediaPolicy.resolve(pair[0], pair[1]);

            assertEquals(pair[1], meta.contentType(), "类型不应被改写: " + pair[0]);
            assertFalse(meta.attachment(), "不应强制下载: " + pair[0]);
        }
    }

    @Test
    @DisplayName("文件名/类型缺失时按 octet-stream 处理，不误判为需要附件")
    void blankInputsFallBackSafely() {
        UploadMediaPolicy.UploadMeta meta = UploadMediaPolicy.resolve(null, null);

        assertEquals("application/octet-stream", meta.contentType());
        assertFalse(meta.attachment());
        assertFalse(UploadMediaPolicy.requiresAttachment(null));
    }

    @Test
    @DisplayName("requiresAttachment 只认 svg")
    void requiresAttachmentOnlySvg() {
        assertTrue(UploadMediaPolicy.requiresAttachment("image/svg+xml"));
        assertTrue(UploadMediaPolicy.requiresAttachment("IMAGE/SVG+XML"));
        assertFalse(UploadMediaPolicy.requiresAttachment("image/png"));
        assertFalse(UploadMediaPolicy.requiresAttachment("application/pdf"));
    }
}
