package com.xiangxun.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * WebSocket握手拦截器
 * 在握手阶段从HTTP session中提取设备ID并放入session attributes
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public class DeviceStatusHandshakeInterceptor implements HandshakeInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(DeviceStatusHandshakeInterceptor.class);
    
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
            HttpSession session = servletRequest.getServletRequest().getSession(false);
            
            if (session != null) {
                Long deviceId = (Long) session.getAttribute("deviceId");
                
                if (deviceId != null) {
                    attributes.put("deviceId", deviceId); // 将设备ID存入WebSocket session attributes
                    logger.debug("从HTTP session中获取到设备ID: {}", deviceId);
                    return true;
                } else {
                    logger.warn("HTTP session中未找到设备ID");
                }
            } else {
                logger.warn("未找到HTTP session");
            }
        }
        
        logger.warn("WebSocket握手失败：无法从session中获取设备ID");
        return false; // 拒绝没有设备ID的连接
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                              WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            logger.error("WebSocket握手后处理异常", exception);
        } else {
            logger.debug("WebSocket握手完成");
        }
    }
}