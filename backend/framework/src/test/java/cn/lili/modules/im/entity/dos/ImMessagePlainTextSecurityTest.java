package cn.lili.modules.im.entity.dos;

import cn.lili.modules.im.entity.enums.MessageTypeEnum;
import cn.lili.modules.im.entity.vo.MessageOperation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 聊天消息入库前的转义测试。
 *
 * <p>聊天走 WebSocket，不经过 Servlet 的 XSS 过滤器；而客户端用 v-html 渲染正文，
 * 所以 `<img src=x onerror=...>` 会变成一条存储型 XSS。这里锁住：
 * 纯文本消息入库前整体转义；图片/语音/卡片类消息不能被改坏。
 *
 * @author Bulishi
 */
class ImMessagePlainTextSecurityTest {

    private MessageOperation operation(MessageTypeEnum type, String context) {
        MessageOperation operation = new MessageOperation();
        operation.setMessageType(type == null ? null : type.name());
        operation.setContext(context);
        operation.setFrom("U1");
        operation.setTo("U2");
        operation.setTalkId("T1");
        return operation;
    }

    @Test
    @DisplayName("纯文本消息里的标签被转义成实体，不会变成 HTML")
    void textMessageIsEscaped() {
        ImMessage message = new ImMessage(operation(MessageTypeEnum.MESSAGE,
                "<img src=x onerror=alert(1)> 你好"));

        assertFalse(message.getText().contains("<img"));
        assertFalse(message.getText().contains("<script"));
        assertTrue(message.getText().contains("&lt;img"));
        // 中文与普通文字保留
        assertTrue(message.getText().contains("你好"));
    }

    @Test
    @DisplayName("未指定类型按纯文本处理（客户端漏传 type 时同样安全）")
    void nullTypeTreatedAsText() {
        ImMessage message = new ImMessage(operation(null, "<script>alert(1)</script>"));

        assertFalse(message.getText().contains("<script"));
        assertTrue(message.getText().contains("&lt;script&gt;"));
    }

    @Test
    @DisplayName("图片/语音地址、卡片 JSON 不被转义（否则 URL 与报文会被改坏）")
    void nonTextMessagesAreUntouched() {
        String url = "https://cdn.example.com/a.png?x=1&y=2";
        assertEquals(url, new ImMessage(operation(MessageTypeEnum.PICTURE, url)).getText());
        assertEquals(url, new ImMessage(operation(MessageTypeEnum.VOICE, url)).getText());

        String goodsJson = "{\"goodsId\":\"1\",\"price\":12.5}";
        assertEquals(goodsJson, new ImMessage(operation(MessageTypeEnum.GOODS, goodsJson)).getText());
    }

    @Test
    @DisplayName("普通聊天的 = & 等字符不受影响（聊天不是 HTML，不该被 HTML 清洗器改写）")
    void plainTextSpecialCharsUntouched() {
        ImMessage message = new ImMessage(operation(MessageTypeEnum.MESSAGE, "满100减20，a=1&b=2"));

        assertEquals("满100减20，a=1&amp;b=2", message.getText());
    }
}
