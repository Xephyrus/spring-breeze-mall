package cn.breeze.common.utils;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import org.springframework.web.multipart.MultipartFile;

/**
 * 上传文件的「魔数」校验。
 *
 * <p>为什么需要：上传接口目前只看客户端给的 {@code Content-Type}，而这个头可以随便伪造 ——
 * 把 exe / html 改名成 .png 再声明 image/png 也能通过。这里读文件头几个字节判断真实类型，
 * 与声明的类型做交叉校验。</p>
 *
 * <p>策略（避免误杀合法文件）：</p>
 * <ul>
 *   <li>识别出真实类型，且与声明的类别（image / video / pdf）不一致 → 拒绝；</li>
 *   <li>识别为可执行文件（MZ / ELF / Mach-O）→ 无论声明什么一律拒绝；</li>
 *   <li>无法识别（SVG、AVIF、MOV 等冷门格式）→ 放行，避免因为魔数表不全挡住正常业务。</li>
 * </ul>
 */
public final class FileMagicValidator {

    /** 判定所需的头部字节数（mp4 的 ftyp 在 offset 4，需要看到 12 字节） */
    private static final int HEADER_LENGTH = 16;

    private FileMagicValidator() {}

    /**
     * 校验上传文件头与声明的 Content-Type 是否一致。
     *
     * @param file 上传文件
     * @throws ServiceException 类型不一致或为可执行文件时抛出
     */
    public static void validate(MultipartFile file) {
        String declared = file.getContentType();
        if (Strings.isBlank(declared)) {
            throw new ServiceException(ResultCode.IMAGE_FILE_EXT_ERROR);
        }
        byte[] header = readHeader(file);
        if (header.length == 0) {
            throw new ServiceException(ResultCode.FILE_NOT_EXIST_ERROR);
        }
        FileKind actual = detect(header);
        FileKind expected = FileKind.fromContentType(declared);

        if (actual == FileKind.EXECUTABLE) {
            throw new ServiceException(ResultCode.FILE_TYPE_NOT_SUPPORT);
        }
        if (actual != FileKind.UNKNOWN && expected != FileKind.UNKNOWN && actual != expected) {
            throw new ServiceException(ResultCode.FILE_TYPE_NOT_SUPPORT);
        }
    }

    /**
     * 读取文件头但不消费输入流（PushbackInputStream 读完即刻回退）。
     */
    private static byte[] readHeader(MultipartFile file) {
        try (InputStream raw = file.getInputStream();
                PushbackInputStream in = new PushbackInputStream(raw, HEADER_LENGTH)) {
            byte[] buf = new byte[HEADER_LENGTH];
            int read = 0;
            while (read < HEADER_LENGTH) {
                int n = in.read(buf, read, HEADER_LENGTH - read);
                if (n <= 0) {
                    break;
                }
                read += n;
            }
            if (read <= 0) {
                return new byte[0];
            }
            byte[] header = new byte[read];
            System.arraycopy(buf, 0, header, 0, read);
            return header;
        } catch (IOException e) {
            throw new ServiceException(ResultCode.FILE_TYPE_NOT_SUPPORT);
        }
    }

    /**
     * 根据文件头识别真实类型。
     *
     * @param h 文件头字节（至少 4 字节）
     * @return 识别结果，识别不出返回 UNKNOWN
     */
    public static FileKind detect(byte[] h) {
        if (h == null || h.length < 4) {
            return FileKind.UNKNOWN;
        }
        // JPEG: FF D8 FF
        if (u(h[0]) == 0xFF && u(h[1]) == 0xD8 && u(h[2]) == 0xFF) {
            return FileKind.IMAGE;
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (u(h[0]) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') {
            return FileKind.IMAGE;
        }
        // GIF: GIF8
        if (h[0] == 'G' && h[1] == 'I' && h[2] == 'F' && h[3] == '8') {
            return FileKind.IMAGE;
        }
        // BMP: BM
        if (h[0] == 'B' && h[1] == 'M') {
            return FileKind.IMAGE;
        }
        // ICO: 00 00 01 00
        if (u(h[0]) == 0 && u(h[1]) == 0 && u(h[2]) == 1 && u(h[3]) == 0) {
            return FileKind.IMAGE;
        }
        // WEBP: RIFF....WEBP
        if (h.length >= 12
                && h[0] == 'R'
                && h[1] == 'I'
                && h[2] == 'F'
                && h[3] == 'F'
                && h[8] == 'W'
                && h[9] == 'E'
                && h[10] == 'B'
                && h[11] == 'P') {
            return FileKind.IMAGE;
        }
        // PDF: %PDF
        if (h[0] == '%' && h[1] == 'P' && h[2] == 'D' && h[3] == 'F') {
            return FileKind.PDF;
        }
        // MP4 / MOV / M4V：offset 4 是 ftyp
        if (h.length >= 12 && h[4] == 'f' && h[5] == 't' && h[6] == 'y' && h[7] == 'p') {
            return FileKind.VIDEO;
        }
        // AVI: RIFF....AVI
        if (h.length >= 12
                && h[0] == 'R'
                && h[1] == 'I'
                && h[2] == 'F'
                && h[3] == 'F'
                && h[8] == 'A'
                && h[9] == 'V'
                && h[10] == 'I') {
            return FileKind.VIDEO;
        }
        // MKV / WebM: 1A 45 DF A3
        if (u(h[0]) == 0x1A && u(h[1]) == 0x45 && u(h[2]) == 0xDF && u(h[3]) == 0xA3) {
            return FileKind.VIDEO;
        }
        // 可执行文件：MZ(Windows) / ELF(Linux) / Mach-O(macOS)
        if (h[0] == 'M' && h[1] == 'Z') {
            return FileKind.EXECUTABLE;
        }
        if (u(h[0]) == 0x7F && h[1] == 'E' && h[2] == 'L' && h[3] == 'F') {
            return FileKind.EXECUTABLE;
        }
        if (u(h[0]) == 0xCF && u(h[1]) == 0xFA && u(h[2]) == 0xED && u(h[3]) == 0xFE) {
            return FileKind.EXECUTABLE;
        }
        return FileKind.UNKNOWN;
    }

    private static int u(byte b) {
        return b & 0xFF;
    }

    /**
     * 文件大类。
     */
    public enum FileKind {
        IMAGE,
        VIDEO,
        PDF,
        EXECUTABLE,
        UNKNOWN;

        /**
         * 按声明的 Content-Type 归类；不认识的类型返回 UNKNOWN（此时只做可执行文件拦截）。
         *
         * @param contentType Content-Type
         * @return 类别
         */
        public static FileKind fromContentType(String contentType) {
            if (Strings.isBlank(contentType)) {
                return UNKNOWN;
            }
            String type = contentType.toLowerCase();
            if (type.startsWith("image/")) {
                return IMAGE;
            }
            if (type.startsWith("video/")) {
                return VIDEO;
            }
            if (type.startsWith("application/pdf") || type.equals("application/x-pdf")) {
                return PDF;
            }
            return UNKNOWN;
        }
    }
}
