package cn.breeze.modules.live.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 直播 MQTT 连接配置。
 *
 * <p>BREEZE_MQTT_ENABLED=false 可关闭启动时的外部 broker 连接（开发/测试友好）；
 * BREEZE_MQTT_BROKER_URL 可替换为自有 broker，默认值仅为兼容原先的外部开发 broker。
 */
@Data
@Component
@ConfigurationProperties(prefix = "breeze.live.mqtt")
public class MqttProperties {

    private boolean enabled = true;

    private String brokerUrl = MqttConfig.DEFAULT_BROKER_URL;
}
