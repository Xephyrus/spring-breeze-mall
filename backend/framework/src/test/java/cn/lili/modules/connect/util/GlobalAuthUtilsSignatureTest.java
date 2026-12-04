package cn.lili.modules.connect.util;

import cn.lili.common.utils.JsonUtil;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * 饿了么签名串的回归测试。
 *
 * <p>背景：签名串里拼接的是「参数值」，Hutool 的 `toJsonStr` 对字符串给裸文本、
 * 对数字/布尔却给 `{}`（反直觉但有历史原因）。统一到 Jackson 后如果直接用 `toJson`，
 * 字符串会被加上引号 —— 签名立刻变化、第三方验签失败。所以这里把拼接语义固定成
 * 「字符串裸文本、数字/布尔原样、容器 JSON」，并用固定入参锁死签名结果。
 *
 * @author Bulishi
 */
public class GlobalAuthUtilsSignatureTest {

    @Test
    @DisplayName("签名串取值：字符串裸文本、数字/布尔原样（不能变成带引号或 {}）")
    void signValueKeepsRawScalars() {
        assertEquals("1", JsonUtil.toSignValue("1"));
        assertEquals("2", JsonUtil.toSignValue(2));
        assertEquals("true", JsonUtil.toSignValue(true));
        assertEquals("中文", JsonUtil.toSignValue("中文"));
        // 容器仍然转 JSON，保证结构化参数可被对方还原
        assertEquals("{\"a\":1}", JsonUtil.toSignValue(Map.of("a", 1)));
    }

    @Test
    @DisplayName("同入参的签名结果固定（防止换 JSON 库后悄悄变化）")
    void signatureIsStableForFixedInput() {
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("a", "1");
        parameters.put("b", 2);
        parameters.put("c", true);
        parameters.put("d", "中文");

        String signature = GlobalAuthUtils.generateElemeSignature("ak", "sk", 1700000000L, "eleme.test", "tk",
                parameters);

        // 拼出的签名串（键按字典序）：action + token + 各参数 + secret
        String splice = "eleme.test" + "tk"
                + "a=1"
                + "app_key=ak"
                + "b=2"
                + "c=true"
                + "d=中文"
                + "timestamp=1700000000"
                + "sk";
        assertEquals(GlobalAuthUtils.md5(splice).toUpperCase(), signature);
    }

    @Test
    @DisplayName("参数变化必须导致签名变化（避免签名函数退化成常量）")
    void signatureChangesWithInput() {
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("a", "1");
        String first = GlobalAuthUtils.generateElemeSignature("ak", "sk", 1700000000L, "eleme.test", "tk", parameters);

        Map<String, Object> changed = new LinkedHashMap<>();
        changed.put("a", "2");
        String second = GlobalAuthUtils.generateElemeSignature("ak", "sk", 1700000000L, "eleme.test", "tk", changed);

        assertNotEquals(first, second);
    }
}
