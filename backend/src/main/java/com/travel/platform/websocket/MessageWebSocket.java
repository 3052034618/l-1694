package com.travel.platform.websocket;

import cn.hutool.core.util.StrUtil;
import com.travel.platform.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@ServerEndpoint("/ws/message/{token}")
public class MessageWebSocket {

    private static JwtUtil jwtUtil;

    @Autowired
    private JwtUtil jwtUtilAutowired;

    @PostConstruct
    public void init() {
        jwtUtil = jwtUtilAutowired;
    }

    private static final AtomicInteger onlineCount = new AtomicInteger(0);

    private static final ConcurrentHashMap<Long, Session> webSocketMap = new ConcurrentHashMap<>();

    private Session session;

    private Long userId;

    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) {
        if (StrUtil.isBlank(token) || jwtUtil == null || !jwtUtil.validateToken(token)) {
            try {
                session.close();
            } catch (IOException e) {
                log.error("WebSocket连接关闭失败", e);
            }
            return;
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            try {
                session.close();
            } catch (IOException e) {
                log.error("WebSocket连接关闭失败", e);
            }
            return;
        }

        this.session = session;
        this.userId = userId;

        if (webSocketMap.containsKey(userId)) {
            webSocketMap.remove(userId);
            webSocketMap.put(userId, session);
        } else {
            webSocketMap.put(userId, session);
            onlineCount.incrementAndGet();
        }

        log.info("WebSocket连接成功, 用户ID: {}, 在线人数: {}", userId, onlineCount.get());

        try {
            sendMessage("连接成功");
        } catch (IOException e) {
            log.error("WebSocket发送消息失败", e);
        }
    }

    @OnClose
    public void onClose() {
        if (webSocketMap.containsKey(userId)) {
            webSocketMap.remove(userId);
            onlineCount.decrementAndGet();
        }
        log.info("WebSocket连接关闭, 用户ID: {}, 在线人数: {}", userId, onlineCount.get());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到用户消息, 用户ID: {}, 消息: {}", userId, message);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket错误, 用户ID: {}", userId, error);
    }

    public void sendMessage(String message) throws IOException {
        if (this.session != null && this.session.isOpen()) {
            synchronized (this.session) {
                this.session.getBasicRemote().sendText(message);
            }
        }
    }

    public static boolean sendToUser(Long userId, String message) {
        Session session = webSocketMap.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
                return true;
            } catch (IOException e) {
                log.error("发送消息给用户{}失败", userId, e);
                return false;
            }
        }
        return false;
    }

    public static void sendToAll(String message) {
        for (Session session : webSocketMap.values()) {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    log.error("群发消息失败", e);
                }
            }
        }
    }

    public static int getOnlineCount() {
        return onlineCount.get();
    }
}
