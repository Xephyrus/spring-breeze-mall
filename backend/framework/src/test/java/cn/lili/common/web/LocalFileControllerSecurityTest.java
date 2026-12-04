package cn.lili.common.web;

import cn.lili.common.properties.LocalFileProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 本地文件访问的安全头测试。
 *
 * <p>SVG 是可执行文档（内部可含 {@code <script>}），而上传接口允许 {@code image/svg+xml}，
 * 任何登录用户都能上传。若同源直接打开时按 {@code image/svg+xml} 内联渲染，
 * 就是一个存储型 XSS（可读取 localStorage 里的 token）。这里锁住两件事：
 * <ol>
 *   <li>所有文件响应都带 {@code X-Content-Type-Options: nosniff}</li>
 *   <li>SVG 响应强制 {@code Content-Disposition: attachment}（直接访问变下载，{@code <img>} 引用不受影响）</li>
 * </ol>
 *
 * @author Bulishi
 */
class LocalFileControllerSecurityTest {

    @TempDir
    Path tempDir;

    private LocalFileController controller(Path root) {
        LocalFileProperties properties = new LocalFileProperties();
        ReflectionTestUtils.setField(properties, "path", root.toString());
        ReflectionTestUtils.setField(properties, "urlPrefix", "/files");
        // 控制器用字段注入（@Autowired），测试里直接构造再注入依赖
        LocalFileController controller = new LocalFileController();
        ReflectionTestUtils.setField(controller, "localFileProperties", properties);
        return controller;
    }

    private MockHttpServletRequest requestFor(String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", uri);
        request.setRequestURI(uri);
        return request;
    }

    @Test
    @DisplayName("SVG 以附件下载返回，且带 nosniff")
    void svgIsServedAsAttachment() throws Exception {
        Path svg = tempDir.resolve("logo.svg");
        Files.writeString(svg, "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>",
                StandardCharsets.UTF_8);

        ResponseEntity<?> response = controller(tempDir).read(requestFor("/files/logo.svg"));

        assertEquals("nosniff", response.getHeaders().getFirst("X-Content-Type-Options"));
        String disposition = response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
        assertNotNull(disposition);
        assertTrue(disposition.startsWith("attachment"), "SVG 必须是附件下载，实际: " + disposition);
        assertEquals(MediaType.valueOf("image/svg+xml"), response.getHeaders().getContentType());
    }

    @Test
    @DisplayName("图片/视频不带附件头，仍可内联展示")
    void pngIsStillInline() throws Exception {
        Path png = tempDir.resolve("a.png");
        Files.write(png, new byte[]{(byte) 0x89, 'P', 'N', 'G', 1, 2, 3});

        ResponseEntity<?> response = controller(tempDir).read(requestFor("/files/a.png"));

        assertEquals("nosniff", response.getHeaders().getFirst("X-Content-Type-Options"));
        assertNull(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION));
        assertEquals(MediaType.IMAGE_PNG, response.getHeaders().getContentType());
    }

    @Test
    @DisplayName("分段请求（Range）同样带安全头")
    void rangeResponseHasSafeHeaders() throws Exception {
        Path svg = tempDir.resolve("clip.svg");
        Files.writeString(svg, "<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>", StandardCharsets.UTF_8);

        MockHttpServletRequest request = requestFor("/files/clip.svg");
        request.addHeader(HttpHeaders.RANGE, "bytes=0-9");
        ResponseEntity<?> response = controller(tempDir).read(request);

        assertEquals("nosniff", response.getHeaders().getFirst("X-Content-Type-Options"));
        assertTrue(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).startsWith("attachment"));
    }

    @Test
    @DisplayName("未知扩展名按 octet-stream 返回，不会被当成 HTML")
    void unknownExtensionIsOctetStream() throws Exception {
        Path weird = tempDir.resolve("payload.html");
        Files.writeString(weird, "<script>alert(1)</script>", StandardCharsets.UTF_8);

        ResponseEntity<?> response = controller(tempDir).read(requestFor("/files/payload.html"));

        assertEquals(MediaType.APPLICATION_OCTET_STREAM, response.getHeaders().getContentType());
        assertEquals("nosniff", response.getHeaders().getFirst("X-Content-Type-Options"));
    }
}
