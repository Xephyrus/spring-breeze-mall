package cn.breeze.modules.im.entity.dos;

import cn.breeze.common.security.XssSanitizer;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.modules.im.entity.enums.MessageTypeEnum;
import cn.breeze.modules.im.entity.vo.MessageOperation;
import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * IM消息
 *
 * @author Chopper
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("breeze_im_message")
@Schema(description = "IM消息")
@NoArgsConstructor
@AllArgsConstructor
public class ImMessage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "发送者")
    private String fromUser;

    @Schema(description = "接收者")
    private String toUser;

    @Schema(description = "已读状态")
    private Boolean isRead;

    @Schema(description = "消息类型")
    private MessageTypeEnum messageType;

    @Schema(description = "聊天会话ID")
    private String talkId;

    @Schema(description = "消息内容")
    private String text;

    public ImMessage(MessageOperation messageOperation) {
        this.setFromUser(messageOperation.getFrom());
        this.setMessageType(messageOperation.getMessageType());
        this.setIsRead(false);
        this.setText(normalizeText(messageOperation));
        this.setTalkId(messageOperation.getTalkId());
        this.setCreateTime(new Date());
        this.setToUser(messageOperation.getTo());
        this.setId(SnowFlake.getIdStr());
    }

    /**
     * 消息内容的入库形态。
     *
     * <p>为什么在这里做：聊天消息走的是 WebSocket，**不经过 Servlet 的 XSS 过滤器**，
     * 客户端发什么就存什么。而客户端（尤其 uniapp）用 {@code v-html} 渲染消息正文，
     * 于是 `<img src=x onerror=...>` 就是一条存储型 XSS。
     *
     * <p>只处理纯文本消息：图片/语音的 context 是资源地址、商品/订单卡片是 JSON，
     * 对它们做 HTML 转义会把 URL 与报文改坏（这些类型由各自的上传/校验链路保证安全）。
     */
    private static String normalizeText(MessageOperation messageOperation) {
        MessageTypeEnum type = messageOperation.getMessageType();
        String context = messageOperation.getContext();
        if (type == null || type == MessageTypeEnum.MESSAGE) {
            return XssSanitizer.escapePlainText(context);
        }
        return context;
    }
}
