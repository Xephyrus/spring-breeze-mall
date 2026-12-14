package cn.breeze.modules.payment.kit.dto;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 支付宝回传参数编解码。
 *
 * <p>`passback_params` 是支付宝原样回传的字符串，用来带回订单类型/订单号/客户端类型。
 * 早期实现用 {@code BeanUtil.formatKeyValuePair} 反射拼装/解析：字段改名后编译不报错，
 * 回传参数会悄悄缺字段，直到对账时才发现。这里改成显式字段映射，字段增删由编译器兜住。
 *
 * @author Bulishi
 */
public final class PayParamCodec {

    private static final String KEY_ORDER_TYPE = "orderType";
    private static final String KEY_SN = "sn";
    private static final String KEY_CLIENT_TYPE = "clientType";

    private PayParamCodec() {}

    /**
     * 编码为 {@code k=v&k=v} 形式并做 URL 编码。
     *
     * @param param 支付参数
     * @return 编码结果
     */
    public static String encode(PayParam param) {
        if (param == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        append(builder, KEY_ORDER_TYPE, param.getOrderType());
        append(builder, KEY_SN, param.getSn());
        append(builder, KEY_CLIENT_TYPE, param.getClientType());
        return URLEncoder.encode(builder.toString(), StandardCharsets.UTF_8);
    }

    /**
     * 解码 {@code k=v&k=v} 字符串（入参需已 URL 解码）。
     *
     * @param text 回传参数
     * @return 支付参数；字段缺失时为 null
     */
    public static PayParam decode(String text) {
        PayParam param = new PayParam();
        if (text == null || text.isBlank()) {
            return param;
        }
        Map<String, String> values = new LinkedHashMap<>();
        for (String pair : text.split("&")) {
            int index = pair.indexOf('=');
            if (index <= 0) {
                continue;
            }
            values.put(pair.substring(0, index), pair.substring(index + 1));
        }
        param.setOrderType(values.get(KEY_ORDER_TYPE));
        param.setSn(values.get(KEY_SN));
        param.setClientType(values.get(KEY_CLIENT_TYPE));
        return param;
    }

    /**
     * 解码 URL 编码后的回传参数。
     *
     * @param encoded 已 URL 编码的字符串
     * @return 支付参数
     */
    public static PayParam decodeUrlEncoded(String encoded) {
        if (encoded == null || encoded.isBlank()) {
            return new PayParam();
        }
        return decode(URLDecoder.decode(encoded, StandardCharsets.UTF_8));
    }

    private static void append(StringBuilder builder, String key, String value) {
        if (value == null) {
            return;
        }
        if (builder.length() > 0) {
            builder.append('&');
        }
        builder.append(key).append('=').append(value);
    }
}
