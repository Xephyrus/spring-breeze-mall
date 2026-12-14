package cn.breeze.common.web;

import cn.breeze.common.properties.LocalFileProperties;
import cn.breeze.common.utils.LocalDataPathResolver;
import cn.breeze.common.utils.Strings;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 本地存储文件访问。
 * <p>
 * 为什么不用 Spring 的静态资源处理器：它在本项目里对 `Range` 请求统一返回 416，
 * 导致浏览器无法拖动/播放视频（视频必须走 206 分段响应）。这里显式实现单区间 Range，
 * 并补齐 Content-Type / Accept-Ranges / Content-Range。
 *
 * @author Bulbasaur
 * @since 2026-11-24
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class LocalFileController {

    /**
     * 单次 Range 请求最多返回的字节数，避免一次拉完整段视频
     */
    private static final long MAX_RANGE_SIZE = 4L * 1024 * 1024;

    private final LocalFileProperties localFileProperties;

    /**
     * 读取本地文件；支持单区间 Range（视频拖动/边下边播依赖它）。
     *
     * @param request 请求
     * @return 200 完整文件，或 206 指定区间
     */
    @GetMapping("/files/**")
    public ResponseEntity<?> read(HttpServletRequest request) throws IOException {
        String relative = resolveRelativePath(request);
        log.debug("本地文件请求 uri={} range={}", request.getRequestURI(), request.getHeader(HttpHeaders.RANGE));
        if (Strings.isBlank(relative)) {
            return ResponseEntity.notFound().build();
        }

        Path root;
        String name;
        if (relative.startsWith("verification/")) {
            root = LocalDataPathResolver.resolveVerificationDir(localFileProperties.getPath());
            name = relative.substring("verification/".length());
        } else {
            root = LocalDataPathResolver.resolveExistingDir(localFileProperties.getPath());
            name = relative;
        }

        Path rootAbs = root.toAbsolutePath().normalize();
        Path target = rootAbs.resolve(name).normalize();
        // 防目录穿越
        if (!target.startsWith(rootAbs) || !Files.isRegularFile(target)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(target);
        long length = Files.size(target);
        MediaType mediaType = resolveMediaType(fileName(target));

        String rangeHeader = request.getHeader(HttpHeaders.RANGE);
        if (Strings.isBlank(rangeHeader)) {
            return withSafeHeaders(ResponseEntity.ok(), target, mediaType)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .contentLength(length)
                    .body(resource);
        }

        long[] range = parseRange(rangeHeader, length);
        if (range == null) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + length)
                    .build();
        }

        long start = range[0];
        long end = range[1];
        long regionLength = end - start + 1;
        return withSafeHeaders(ResponseEntity.status(HttpStatus.PARTIAL_CONTENT), target, mediaType)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + length)
                .contentLength(regionLength)
                .body(rangeResource(target, start, regionLength));
    }

    /**
     * 给文件响应补安全头。
     *
     * <p>为什么必须加：
     * <ul>
     *   <li>{@code X-Content-Type-Options: nosniff} —— 避免浏览器把未知类型嗅探成 HTML 执行；</li>
     *   <li>SVG 是**可执行文档**：里面能放 {@code <script>}，直接在同源打开就是一个存储型 XSS
     *       （上传接口允许 {@code image/svg+xml}，任何登录用户都能传）。
     *       这里强制 {@code Content-Disposition: attachment}，直接访问就变成下载，
     *       而 {@code <img src>} 引用不受影响（图片上下文里 SVG 脚本本来就不会执行）。</li>
     * </ul>
     */
    /**
     * 安全取文件名：根路径下 `Path.getFileName()` 返回 null，直接用会 NPE。
     *
     * @param path 文件路径
     * @return 文件名，取不到时返回空串
     */
    private static String fileName(Path path) {
        Path name = path.getFileName();
        return name == null ? "" : name.toString();
    }

    private ResponseEntity.BodyBuilder withSafeHeaders(
            ResponseEntity.BodyBuilder builder, Path target, MediaType mediaType) {
        ResponseEntity.BodyBuilder safe =
                builder.header("X-Content-Type-Options", "nosniff").contentType(mediaType);
        if (MediaType.valueOf("image/svg+xml").equalsTypeAndSubtype(mediaType)) {
            safe.header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.attachment()
                            .filename(fileName(target), StandardCharsets.UTF_8)
                            .build()
                            .toString());
        }
        return safe;
    }
    /**
     * 从请求 URI 中截出 `/files/` 之后的相对路径。
     */
    private String resolveRelativePath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (Strings.isNotBlank(contextPath) && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }
        String prefix = Strings.blankToDefault(localFileProperties.getUrlPrefix(), "/files");
        prefix = Strings.removeSuffix(prefix.trim(), "/");
        if (!prefix.startsWith("/")) {
            prefix = "/" + prefix;
        }
        if (!uri.startsWith(prefix + "/")) {
            return "";
        }
        String relative = uri.substring(prefix.length() + 1);
        // URI 里可能是百分号编码（中文文件名），解码后再定位文件
        return URLDecoder.decode(relative, StandardCharsets.UTF_8);
    }

    /**
     * 解析单区间 Range，如 `bytes=0-1023`、`bytes=100-`、`bytes=-500`。
     *
     * @param header Range 头
     * @param length 文件总长度
     * @return [start, end]；不合法返回 null
     */
    private long[] parseRange(String header, long length) {
        String value = header.trim();
        if (!value.toLowerCase(Locale.ROOT).startsWith("bytes=")) {
            return null;
        }
        String spec = value.substring("bytes=".length()).trim();
        // 只支持单区间
        if (spec.contains(",")) {
            return null;
        }
        int dash = spec.indexOf('-');
        if (dash < 0) {
            return null;
        }
        String startText = spec.substring(0, dash).trim();
        String endText = spec.substring(dash + 1).trim();

        long start;
        long end;
        try {
            if (startText.isEmpty()) {
                // 后缀区间：最后 N 字节
                if (endText.isEmpty()) {
                    return null;
                }
                long suffix = Long.parseLong(endText);
                if (suffix <= 0) {
                    return null;
                }
                start = Math.max(0, length - suffix);
                end = length - 1;
            } else {
                start = Long.parseLong(startText);
                end = endText.isEmpty() ? length - 1 : Long.parseLong(endText);
            }
        } catch (NumberFormatException e) {
            return null;
        }

        if (start < 0 || start >= length || end < start) {
            return null;
        }
        end = Math.min(end, length - 1);
        // 限制单次返回大小，避免一次拉完整个视频
        end = Math.min(end, start + MAX_RANGE_SIZE - 1);
        return new long[] {start, end};
    }

    /**
     * 推断响应类型，未知时退回二进制流。
     */
    private MediaType resolveMediaType(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        int dot = lower.lastIndexOf('.');
        String ext = dot >= 0 ? lower.substring(dot + 1) : "";
        return switch (ext) {
            case "mp4" -> MediaType.valueOf("video/mp4");
            case "webm" -> MediaType.valueOf("video/webm");
            case "ogg" -> MediaType.valueOf("video/ogg");
            case "mp3" -> MediaType.valueOf("audio/mpeg");
            case "png" -> MediaType.IMAGE_PNG;
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "gif" -> MediaType.IMAGE_GIF;
            case "webp" -> MediaType.valueOf("image/webp");
            case "svg" -> MediaType.valueOf("image/svg+xml");
            case "pdf" -> MediaType.APPLICATION_PDF;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }
    /**
     * 构造区间资源：从 start 开始、最多 length 字节的输入流。
     * 不依赖 ResourceRegionHttpMessageConverter（本项目未注册该转换器）。
     */
    private InputStreamResource rangeResource(Path target, long start, long length) throws IOException {
        InputStream source = Files.newInputStream(target);
        long skipped = source.skip(start);
        if (skipped < start) {
            source.close();
            throw new IOException("无法定位文件读取位置: " + start);
        }
        return new InputStreamResource(new BoundedInputStream(source, length)) {
            @Override
            public long contentLength() {
                return length;
            }

            @Override
            public String getFilename() {
                return fileName(target);
            }
        };
    }

    /**
     * 限定最多读取指定字节数的输入流，用于 Range 响应。
     */
    private static final class BoundedInputStream extends InputStream {

        private final InputStream delegate;

        private long remaining;

        private BoundedInputStream(InputStream delegate, long limit) {
            this.delegate = delegate;
            this.remaining = limit;
        }

        @Override
        public int read() throws IOException {
            if (remaining <= 0) {
                return -1;
            }
            int value = delegate.read();
            if (value >= 0) {
                remaining--;
            }
            return value;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            if (remaining <= 0) {
                return -1;
            }
            int toRead = (int) Math.min(length, remaining);
            int read = delegate.read(buffer, offset, toRead);
            if (read > 0) {
                remaining -= read;
            }
            return read;
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }
    }
}
