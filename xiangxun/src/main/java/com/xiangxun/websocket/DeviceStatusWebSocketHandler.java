package com.xiangxun.websocket;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xiangxun.entity.DeviceStatus;
import com.xiangxun.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 设备状态WebSocket处理器
 */
@Component
public class DeviceStatusWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(DeviceStatusWebSocketHandler.class);

    @Autowired
    private DeviceStatusWebSocketService webSocketService;
    
    @Autowired
    private DeviceService deviceService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        logger.info("WebSocket连接建立，会话ID: {}", session.getId());
        logger.info("连接URI: {}", session.getUri());

        Long deviceId = (Long) session.getAttributes().get("deviceId");
        if (deviceId == null) {
            logger.error("握手阶段未设置设备ID，关闭连接");
            session.close(CloseStatus.BAD_DATA.withReason("缺少设备ID"));
            return;
        }

        webSocketService.addDeviceSession(deviceId, session);
        logger.info("设备ID {} 的WebSocket连接已建立", deviceId);

        // 发送欢迎消息（用于前端验证连接）
        Map<String, Object> welcomeData = new HashMap<>();
        welcomeData.put("type", "welcome");
        welcomeData.put("message", "WebSocket连接成功");
        welcomeData.put("deviceId", deviceId);
        welcomeData.put("sessionId", session.getId());
        session.sendMessage(new TextMessage(JSON.toJSONString(welcomeData)));

        logger.info("已发送欢迎消息给设备 {}", deviceId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long deviceId = (Long) session.getAttributes().get("deviceId");
        if (deviceId != null) {
            webSocketService.removeDeviceSession(deviceId, session);
            logger.info("设备ID {} 的WebSocket连接已关闭，状态: {}", deviceId, status);
        } else {
            logger.info("未知设备的WebSocket连接已关闭，状态: {}", status);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long deviceId = (Long) session.getAttributes().get("deviceId");
        if (deviceId == null) {
            logger.warn("收到未知设备的消息，关闭连接");
            session.close(CloseStatus.BAD_DATA.withReason("未知设备"));
            return;
        }

        logger.info("收到设备 {} 的消息: {}", deviceId, message.getPayload());

        try {
            // 解析消息
            JSONObject messageObj = JSON.parseObject(message.getPayload());
            String messageType = messageObj.getString("type");

            // 根据消息类型处理
            switch (messageType) {
                case "getStatus":
                    handleGetStatus(session, deviceId);
                    break;
                case "control":
                    handleControlCommand(session, deviceId, messageObj);
                    break;
                default:
                    handleUnknownMessage(session, deviceId, messageObj);
                    break;
            }
        } catch (Exception e) {
            logger.error("处理消息时发生错误", e);
            sendErrorResponse(session, deviceId, "消息处理错误: " + e.getMessage());
        }
    }

    /**
     * 处理获取设备状态请求
     */
    private void handleGetStatus(WebSocketSession session, Long deviceId) throws IOException {
        // 这里应该从数据库或其他地方获取设备状态
        // 暂时返回一个模拟的状态
        DeviceStatus status = new DeviceStatus();
        status.setDeviceId(deviceId);
        status.setPower(true);
        status.setPump1On(true);
        status.setPump1Intensity(50);
        status.setPump2On(false);
        status.setPump2Intensity(30);
        status.setLightOn(true);
        status.setLightColor("#FF5733");
        status.setLightBrightness(70);
        status.setTimerOn(false);
        status.setTimerMinutes(0);
        status.setMode(1);
        status.setVersion("1.0.0");
        status.setLastUpdateTime(new java.util.Date());

        Map<String, Object> response = new HashMap<>();
        response.put("type", "statusUpdate");
        response.put("deviceId", deviceId);
        response.put("data", status);
        session.sendMessage(new TextMessage(JSON.toJSONString(response)));

        logger.info("已向设备 {} 发送状态更新", deviceId);
    }

    /**
     * 处理设备控制命令
     */
    private void handleControlCommand(WebSocketSession session, Long deviceId, JSONObject messageObj) throws IOException {
        JSONObject command = messageObj.getJSONObject("command");
        if (command == null) {
            sendErrorResponse(session, deviceId, "控制命令格式错误");
            return;
        }

        // 这里应该将命令发送给设备
        // 暂时只是记录日志并返回成功响应
        logger.info("收到设备 {} 的控制命令: {}", deviceId, command.toJSONString());

        // 模拟执行控制命令
        DeviceStatus status = new DeviceStatus();
        status.setDeviceId(deviceId);
        
        // 根据命令设置状态
        if (command.containsKey("power")) {
            status.setPower(command.getBoolean("power"));
        }
        if (command.containsKey("pump1")) {
            JSONObject pump1 = command.getJSONObject("pump1");
            if (pump1 != null) {
                status.setPump1On(pump1.getBoolean("on"));
                status.setPump1Intensity(pump1.getInteger("intensity"));
            }
        }
        if (command.containsKey("pump2")) {
            JSONObject pump2 = command.getJSONObject("pump2");
            if (pump2 != null) {
                status.setPump2On(pump2.getBoolean("on"));
                status.setPump2Intensity(pump2.getInteger("intensity"));
            }
        }
        if (command.containsKey("light")) {
            JSONObject light = command.getJSONObject("light");
            if (light != null) {
                status.setLightOn(light.getBoolean("on"));
                status.setLightColor(light.getString("color"));
                status.setLightBrightness(light.getInteger("brightness"));
            }
        }
        
        status.setLastUpdateTime(new java.util.Date());

        // 返回更新后的状态
        Map<String, Object> response = new HashMap<>();
        response.put("type", "statusUpdate");
        response.put("deviceId", deviceId);
        response.put("data", status);
        response.put("message", "控制命令已执行");
        session.sendMessage(new TextMessage(JSON.toJSONString(response)));

        logger.info("已向设备 {} 发送控制命令响应", deviceId);
    }

    /**
     * 处理未知类型的消息
     */
    private void handleUnknownMessage(WebSocketSession session, Long deviceId, JSONObject messageObj) throws IOException {
        logger.warn("收到未知类型的消息: {}", messageObj.toJSONString());
        
        Map<String, Object> response = new HashMap<>();
        response.put("type", "error");
        response.put("deviceId", deviceId);
        response.put("message", "未知的消息类型");
        response.put("receivedMessage", messageObj);
        session.sendMessage(new TextMessage(JSON.toJSONString(response)));
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(WebSocketSession session, Long deviceId, String errorMessage) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("type", "error");
        response.put("deviceId", deviceId);
        response.put("message", errorMessage);
        session.sendMessage(new TextMessage(JSON.toJSONString(response)));
    }
}