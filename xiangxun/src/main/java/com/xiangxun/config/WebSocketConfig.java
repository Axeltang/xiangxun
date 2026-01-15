package com.xiangxun.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import com.xiangxun.websocket.DeviceStatusWebSocketHandler;
import com.xiangxun.websocket.DeviceStatusHandshakeInterceptor;

/**
 * WebSocket配置类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Configuration
@EnableWebSocket
@EnableScheduling  // 启用定时任务，用于心跳和会话清理
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private DeviceStatusWebSocketHandler deviceStatusWebSocketHandler;
    
    @Bean
    public DeviceStatusHandshakeInterceptor deviceStatusHandshakeInterceptor() {
        return new DeviceStatusHandshakeInterceptor();
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 获取拦截器实例
        DeviceStatusHandshakeInterceptor interceptor = deviceStatusHandshakeInterceptor();
        
        // 在Spring Boot中，当配置了context-path时，WebSocket路径不需要包含这个前缀
        // Spring会自动处理context-path的映射
        
        // 使用session方式管理设备ID，简化URL路径
        registry.addHandler(deviceStatusWebSocketHandler, "/device/status")
                .addInterceptors(interceptor)  // 添加握手拦截器，从session中获取设备ID
                .setAllowedOrigins("*")
                .withSockJS();
        
        // 同时也注册纯WebSocket连接（不带SockJS）
        registry.addHandler(deviceStatusWebSocketHandler, "/device/status")
                .addInterceptors(interceptor)  // 添加握手拦截器，从session中获取设备ID
                .setAllowedOrigins("*");
    }
}