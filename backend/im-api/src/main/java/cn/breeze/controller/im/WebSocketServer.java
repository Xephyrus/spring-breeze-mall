package cn.breeze.controller.im;

import cn.breeze.cache.Cache;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.im.config.CustomSpringConfigurator;
import cn.breeze.modules.im.entity.dos.ImMessage;
import cn.breeze.modules.im.entity.enums.MessageResultType;
import cn.breeze.modules.im.entity.enums.MessageTypeEnum;
import cn.breeze.modules.im.entity.vo.MessageOperation;
import cn.breeze.modules.im.entity.vo.MessageVO;
import cn.breeze.modules.im.service.ImImageService;
import cn.breeze.modules.im.service.ImMessageService;
import cn.breeze.modules.im.service.ImTalkService;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * @author liushuai
 */
@Component
@ServerEndpoint(value = "/breeze/webSocket/{accessToken}", configurator = CustomSpringConfigurator.class)
@Scope("prototype")
@Slf4j
@RequiredArgsConstructor
public class WebSocketServer {
    /**
     * 在线人数 PS 注意，只能单节点，如果多节点部署需要自行寻找方案
     */
    private static ConcurrentHashMap<String, Session> sessionPools = new ConcurrentHashMap<>();
    /**
     * 消息服务
     */
    private final ImMessageService imMessageService;

    private final ImTalkService imTalkService;
    private final ImImageService imImageService;
    private final Cache<Object> cache;
    private final ObjectMapper jsonMapper;

    /**
     * 建立连接
     *
     * @param session
     */
    @OnOpen
    public void onOpen(@PathParam("accessToken") String accessToken, Session session) {

        AuthUser authUser = UserContext.getAuthUser(cache, accessToken);

        // token 无效 / 过期 / 签名不一致时这里会是 null。
        // 原来直接 authUser.getRole() 会抛 NPE，Tomcat 侧只看到「socket 异常」，
        // 前端表现为连接莫名被关掉、然后无限重连，非常难排查。
        if (authUser == null) {
            log.warn("WebSocket 鉴权失败：token 无法解析或会话不存在（长度={}），主动关闭连接", accessToken == null ? 0 : accessToken.length());
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "unauthorized"));
            } catch (Exception e) {
                log.error("关闭未授权会话异常", e);
            }
            return;
        }

        String sessionId = UserEnums.STORE.equals(authUser.getRole()) ? authUser.getStoreId() : authUser.getId();
        // 如果已有会话，则进行下线提醒。
        if (sessionPools.containsKey(sessionId)) {
            log.info("用户重复登陆，旧用户下线");
            Session oldSession = sessionPools.get(sessionId);
            sendMessage(
                    oldSession,
                    MessageVO.builder()
                            .messageResultType(MessageResultType.OFFLINE)
                            .result("用户异地登陆")
                            .build());
            try {
                oldSession.close();
            } catch (Exception e) {
                log.error("关闭旧会话异常", e);
            }
        }
        sessionPools.put(sessionId, session);
        log.info("用户建立连接，sessionId: {}", sessionId);
    }

    /**
     * 关闭连接
     */
    @OnClose
    public void onClose(@PathParam("accessToken") String accessToken) {
        AuthUser authUser = UserContext.getAuthUser(cache, accessToken);
        if (authUser == null) {
            // 鉴权失败时连接可能从未成功建立，这里无需清理会话池
            return;
        }
        String sessionId = UserEnums.STORE.equals(authUser.getRole()) ? authUser.getStoreId() : authUser.getId();
        log.info("用户断开连接:{}", JsonUtil.toJson(authUser));
        sessionPools.remove(sessionId);
    }

    /**
     * 发送消息
     *
     * @param msg
     * @throws IOException
     */
    @OnMessage
    public void onMessage(@PathParam("accessToken") String accessToken, String msg) {
        log.info("发送消息：{}", msg);
        try {
            MessageOperation messageOperation = jsonMapper.readValue(msg, MessageOperation.class);
            operation(accessToken, messageOperation);
        } catch (Exception e) {
            log.error("消息解析失败: {}", msg, e);
        }
    }

    /**
     * IM操作
     *
     * @param accessToken
     * @param messageOperation
     */
    private void operation(String accessToken, MessageOperation messageOperation) {

        AuthUser authUser = UserContext.getAuthUser(cache, accessToken);
        switch (messageOperation.getOperationType()) {
            case PING:
                break;
            case MESSAGE:
                // 强制发送方为当前登录主体，防止客户端在消息体中篡改发送人
                String senderId = UserEnums.STORE.equals(authUser.getRole()) ? authUser.getStoreId() : authUser.getId();
                messageOperation.setFrom(senderId);
                // 图片正文只允许引用当前登录账号上传到当前店铺会话的凭据，禁止伪造发送方及任意外链。
                if (messageOperation.getMessageType() == MessageTypeEnum.PICTURE) {
                    try {
                        imImageService.validateMessage(authUser, messageOperation);
                    } catch (cn.breeze.common.exception.ServiceException e) {
                        sendMessage(
                                senderId,
                                new MessageVO(
                                        MessageResultType.SYSTEM_TIPS,
                                        java.util.Map.of(
                                                "message",
                                                e.getMessage(),
                                                "pictureUrl",
                                                Strings.nullToEmpty(messageOperation.getContext()),
                                                "talkId",
                                                Strings.nullToEmpty(messageOperation.getTalkId()))));
                        return;
                    }
                }
                // 保存消息
                ImMessage imMessage = new ImMessage(messageOperation);
                imMessageService.save(imMessage);
                // 修改最后消息信息
                imTalkService.updateLastTalkMessage(
                        messageOperation.getTalkId(),
                        imMessage.getText(),
                        imMessage.getCreateTime(),
                        imMessage.getMessageType() == null
                                ? null
                                : imMessage.getMessageType().name());
                // 发送消息
                sendMessage(messageOperation.getTo(), new MessageVO(MessageResultType.MESSAGE, imMessage));
                break;
            case READ:
                if (Strings.isNotEmpty(messageOperation.getContext())) {
                    imMessageService.read(messageOperation.getTalkId(), accessToken);
                }
                break;
            case UNREAD:
                sendMessage(
                        authUser.getId(),
                        new MessageVO(MessageResultType.UN_READ, imMessageService.unReadMessages(accessToken)));
                break;
            case HISTORY:
                sendMessage(
                        authUser.getId(),
                        new MessageVO(
                                MessageResultType.HISTORY,
                                imMessageService.historyMessage(accessToken, messageOperation.getTo())));
                break;
            default:
                break;
        }
    }

    /**
     * 发送消息
     *
     * @param sessionId sessionId
     * @param message   消息对象
     */
    private void sendMessage(String sessionId, MessageVO message) {
        Session session = sessionPools.get(sessionId);
        sendMessage(session, message);
    }

    /**
     * 发送消息
     *
     * @param session 会话
     * @param message 消息对象
     */
    private void sendMessage(Session session, MessageVO message) {
        if (session != null) {
            try {
                session.getBasicRemote().sendText(JsonUtil.toJson(message));
            } catch (Exception e) {
                log.error("发送消息异常", e);
            }
        }
    }

    /**
     * socket exception
     *
     * @param session
     * @param throwable
     */
    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("socket异常: {}", session.getId(), throwable);
    }
}
