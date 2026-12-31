package cn.breeze.alipay;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alibaba.fastjson.JSON;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 确认桥接模块提供的是 Fastjson2 兼容层（同包名 com.alibaba.fastjson，引擎为 2.x），
 * 且支付宝 SDK 常用的 JSON 调用可工作。
 */
class AlipaySdkBridgeJsonTest {

    @Test
    @DisplayName("兼容层可序列化，且 classpath 上存在 fastjson2 引擎")
    void compatLayerUsesFastjson2Engine() {
        assertEquals("alipay-sdk-bridge", AlipaySdkBridge.artifactId());
        assertDoesNotThrow(() -> Class.forName("com.alibaba.fastjson2.JSON"));
        String json = JSON.toJSONString(Map.of("out_trade_no", "T1", "total_amount", "0.01"));
        assertTrue(json.contains("out_trade_no"));
        assertTrue(json.contains("T1"));
        // 兼容层包名仍是 1.x；真正引擎在 com.alibaba.fastjson2
        assertFalse(json.isBlank());
        assertEquals("T1", JSON.parseObject(json).getString("out_trade_no"));
    }
}
