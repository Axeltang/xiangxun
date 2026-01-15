package com.xiangxun.websocket;

import com.alibaba.fastjson.JSON;
import com.xiangxun.entity.DeviceStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket服务类
 * 管理WebSocket会话和设备状态更新
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class DeviceStatusWebSocketService {

    private static final Logger logger = LoggerFactory.getLogger(DeviceStatusWebSocketService.class);

    // 支持一个设备多个连接（例如重连、多客户端）
    private final Map<Long, Set<WebSocketSession>> deviceSessions = new ConcurrentHashMap<>();

    /**
     * 添加设备会话
     *
     * @param deviceId 设备ID
     * @param session  WebSocket会话
     */
    public void addDeviceSession(Long deviceId, WebSocketSession session) {
        deviceSessions.computeIfAbsent(deviceId, k -> ConcurrentHashMap.newKeySet()).add(session);
        logger.info("设备ID {} 的会话已添加，当前会话数: {}", deviceId, deviceSessions.get(deviceId).size());
    }

    /**
     * 移除设备会话
     *
     * @param deviceId 设备ID
     * @param session  要移除的会话
     */
    public void removeDeviceSession(Long deviceId, WebSocketSession session) {
        Set<WebSocketSession> sessions = deviceSessions.get(deviceId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                deviceSessions.remove(deviceId);
            }
            logger.info("设备ID {} 的一个会话已移除，剩余会话数: {}", deviceId, sessions.size());
        }
    }

    /**
     * 向指定设备的所有活跃连接发送状态更新
     *
     * @param deviceId 设备ID
     * @param status   设备状态
     */
    public void sendDeviceStatusUpdate(Long deviceId, DeviceStatus status) {
        Set<WebSocketSession> sessions = deviceSessions.get(deviceId);
        if (sessions == null || sessions.isEmpty()) {
            logger.warn("设备 {} 没有活跃的WebSocket连接", deviceId);
            return;
        }

        // 构建前端期望的消息格式
        Map<String, Object> response = new HashMap<>();
        response.put("type", "statusUpdate");
        response.put("deviceId", deviceId);
        response.put("data", status);
        
        String message = JSON.toJSONString(response);
        Iterator<WebSocketSession> iterator = sessions.iterator();
        while (iterator.hasNext()) {
            WebSocketSession session = iterator.next();
            try {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(message));
                    logger.debug("已向设备 {} 发送状态更新", deviceId);
                } else {
                    logger.warn("设备 {} 的会话已关闭，清理中", deviceId);
                    iterator.remove();
                }
            } catch (IOException e) {
                logger.error("向设备 {} 发送状态更新失败，清理会话", deviceId, e);
                iterator.remove();
            }
        }
    }

    /**
     * 定时清理无效会话
     * 每30秒执行一次
     */
    @Scheduled(fixedRate = 30000)
    public void cleanupInactiveSessions() {
        logger.debug("开始清理无效会话");
        for (Map.Entry<Long, Set<WebSocketSession>> entry : deviceSessions.entrySet()) {
            Long deviceId = entry.getKey();
            Set<WebSocketSession> sessions = entry.getValue();
            sessions.removeIf(session -> session == null || !session.isOpen());
            if (sessions.isEmpty()) {
                deviceSessions.remove(deviceId);
                logger.info("设备 {} 所有会话已清理", deviceId);
            }
        }
        logger.debug("会话清理完成，当前设备数: {}", deviceSessions.size());
    }

    /**
     * 获取当前活跃设备连接数
     *
     * @return 活跃设备数
     */
    public int getActiveDeviceCount() {
        return deviceSessions.size();
    }

    /**
     * 向所有连接的设备发送心跳消息
     */
    public void sendHeartbeatToAll() {
        if (deviceSessions.isEmpty()) {
            return;
        }
        String heartbeatMessage = "{\"type\": \"heartbeat\", \"timestamp\": " + System.currentTimeMillis() + "}";
        for (Set<WebSocketSession> sessions : deviceSessions.values()) {
            Iterator<WebSocketSession> iterator = sessions.iterator();
            while (iterator.hasNext()) {
                WebSocketSession session = iterator.next();
                try {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(heartbeatMessage));
                        logger.debug("已发送心跳到会话 {}", session.getId());
                    } else {
                        iterator.remove();
                    }
                } catch (IOException e) {
                    logger.error("发送心跳失败，移除会话", e);
                    iterator.remove();
                }
            }
        }
    }
}