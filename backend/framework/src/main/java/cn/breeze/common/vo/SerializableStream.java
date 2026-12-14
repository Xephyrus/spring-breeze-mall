package cn.breeze.common.vo;

import cn.breeze.common.utils.Base64DecodeMultipartFile;
import java.io.InputStream;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 序列化的input stream
 *
 * @author Chopper
 */
@Data
@NoArgsConstructor
public class SerializableStream {
    private String base64;

    public SerializableStream(InputStream inputStream) {
        this.base64 = Base64DecodeMultipartFile.inputStreamToStream(inputStream);
    }
}
