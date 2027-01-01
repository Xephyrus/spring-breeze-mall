package cn.breeze.modules.payment.kit.core.kit;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import javax.imageio.ImageIO;
import lombok.extern.slf4j.Slf4j;

/**
 * <p> google 开源图形码工具类</p>
 *
 * @author
 */
@Slf4j
public class QrCodeKit {
    /**
     * 图形码生成工具
     *
     * @param contents        内容
     * @param barcodeFormat   BarcodeFormat对象
     * @param format          图片格式，可选[png,jpg,bmp]
     * @param width           宽
     * @param height          高
     * @param margin          边框间距px
     * @param saveImgFilePath 存储图片的完整位置，包含文件名
     * @return {boolean}
     */
    public static boolean encode(
            String contents,
            BarcodeFormat barcodeFormat,
            Integer margin,
            ErrorCorrectionLevel errorLevel,
            String format,
            int width,
            int height,
            String saveImgFilePath) {
        try {
            BufferedImage bufImg = encodeToImage(contents, barcodeFormat, margin, errorLevel, width, height);
            return writeToFile(bufImg, format, saveImgFilePath);
        } catch (RuntimeException e) {
            log.error("图形码生成工具生成错误", e);
            return false;
        }
    }

    /**
     * 生成二维码图片（默认 QR、纠错 M、边距 2），对齐原 Hutool {@code QrConfig(width,height)}。
     */
    public static BufferedImage encodeToImage(String contents, int width, int height) {
        return encodeToImage(contents, BarcodeFormat.QR_CODE, 2, ErrorCorrectionLevel.M, width, height);
    }

    /**
     * 生成二维码 PNG 的 Data URI（{@code data:image/png;base64,...}）。
     */
    public static String encodeToPngDataUri(String contents, int width, int height) {
        try {
            BufferedImage image = encodeToImage(contents, width, height);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            if (!ImageIO.write(image, "png", out)) {
                throw new IllegalStateException("无法写出 PNG");
            }
            return "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("二维码 Data URI 生成失败", e);
        }
    }

    /**
     * 将 BufferedImage 转为 PNG Data URI。
     */
    public static String toPngDataUri(BufferedImage image) {
        try {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            if (!ImageIO.write(image, "png", out)) {
                throw new IllegalStateException("无法写出 PNG");
            }
            return "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("图片 Data URI 生成失败", e);
        }
    }

    public static BufferedImage encodeToImage(
            String contents,
            BarcodeFormat barcodeFormat,
            Integer margin,
            ErrorCorrectionLevel errorLevel,
            int width,
            int height) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>(3);
            hints.put(EncodeHintType.ERROR_CORRECTION, errorLevel);
            hints.put(EncodeHintType.MARGIN, margin);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            BitMatrix bitMatrix = new MultiFormatWriter().encode(contents, barcodeFormat, width, height, hints);
            MatrixToImageConfig config = new MatrixToImageConfig(0xFF000001, 0xFFFFFFFF);
            return MatrixToImageWriter.toBufferedImage(bitMatrix, config);
        } catch (WriterException | RuntimeException e) {
            throw new IllegalStateException("二维码生成失败", e);
        }
    }

    /**
     * @param srcImgFilePath 要解码的图片地址
     * @return {Result}
     */
    public static Result decode(String srcImgFilePath) {
        try {
            BufferedImage image = ImageIO.read(new File(srcImgFilePath));
            if (image == null) {
                throw new IllegalArgumentException("Could not decode image.");
            }
            return decode(image);
        } catch (IOException | RuntimeException e) {
            log.error("图片解码错误", e);
            return null;
        }
    }

    /** 解码二维码图片文本内容；失败返回 {@code null}。 */
    public static String decodeText(BufferedImage image) {
        Result result = decode(image);
        return result == null ? null : result.getText();
    }

    public static Result decode(BufferedImage image) {
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            Hashtable<DecodeHintType, Object> hints = new Hashtable<>();
            hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            return new MultiFormatReader().decode(bitmap, hints);
        } catch (ReaderException | RuntimeException e) {
            log.error("图片解码错误", e);
            return null;
        }
    }

    /**
     * 将BufferedImage对象写入文件
     *
     * @param bufImg          BufferedImage对象
     * @param format          图片格式，可选[png,jpg,bmp]
     * @param saveImgFilePath 存储图片的完整位置，包含文件名
     * @return {boolean}
     */
    public static boolean writeToFile(BufferedImage bufImg, String format, String saveImgFilePath) {
        boolean bool = false;
        try {
            bool = ImageIO.write(bufImg, format, new File(saveImgFilePath));
        } catch (IOException | RuntimeException e) {
            log.error("将BufferedImage对象写入文件错误", e);
        }
        return bool;
    }
}
