package cn.breeze.modules.wechat.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.HttpClientUtils;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** 微信小程序码 HTTP 200 的错误 JSON 不能被当作图片 Base64 返回。 */
class WechatMpCodeUtilImageTest {

    @Test
    void imageContentTypeIsAccepted() {
        byte[] png = "png-bytes".getBytes(StandardCharsets.UTF_8);
        assertThat(WechatMpCodeUtil.requireQrImage(new HttpClientUtils.BinaryResponse(png, "image/png")))
                .isEqualTo(png);
    }

    @Test
    void imageSignatureIsAcceptedEvenWithoutContentType() {
        byte[] png = new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        assertThat(WechatMpCodeUtil.requireQrImage(new HttpClientUtils.BinaryResponse(png, null)))
                .isEqualTo(png);
    }

    @Test
    void jsonErrorIsRejectedWithWechatMessage() {
        byte[] json = "{\"errcode\":40001,\"errmsg\":\"invalid credential\"}"
                .getBytes(StandardCharsets.UTF_8);
        assertThatThrownBy(() -> WechatMpCodeUtil.requireQrImage(
                        new HttpClientUtils.BinaryResponse(json, "application/json")))
                .isInstanceOf(ServiceException.class)
                .hasMessage("invalid credential");
    }
}
