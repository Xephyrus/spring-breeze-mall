package cn.breeze.alipay;

/**
 * 支付宝 SDK 桥接模块标记类。
 *
 * <p>本模块通过 shade 打包 {@code alipay-sdk-java} 与 Fastjson2 兼容层
 * （{@code com.alibaba:fastjson:2.x}），业务侧只依赖本模块，不直接声明 fastjson。
 */
public final class AlipaySdkBridge {

    private AlipaySdkBridge() {}

    /** 桥接模块坐标，便于测试与运维日志定位。 */
    public static String artifactId() {
        return "alipay-sdk-bridge";
    }
}
