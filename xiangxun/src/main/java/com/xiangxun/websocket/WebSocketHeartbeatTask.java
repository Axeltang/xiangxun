package com.xiangxun.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * WebSocket心跳任务
 * 定期向所有连接的设备发送心跳消息
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Component
public class WebSocketHeartbeatTask {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketHeartbeatTask.class);

    @Autowired
    private DeviceStatusWebSocketService webSocketService;

    /**
     * 定时发送心跳消息
     * 每60秒执行一次
     */
    @Scheduled(fixedRate = 60000)
    public void sendHeartbeat() {
        logger.debug("开始发送WebSocket心跳消息");
        webSocketService.sendHeartbeatToAll();
        logger.debug("WebSocket心跳消息发送完成");
    }
}