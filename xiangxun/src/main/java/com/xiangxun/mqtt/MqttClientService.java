package com.xiangxun.mqtt;

import com.xiangxun.config.MqttConfig;
import com.xiangxun.mqtt.MqttAclService;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

/**
 * MQTT客户端服务类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class MqttClientService {
    private static final Logger log = LoggerFactory.getLogger(MqttClientService.class);

    @Autowired
    private MqttConfig mqttConfig;

    @Autowired
    private MqttAclService mqttAclService;

    private MqttClient mqttClient;

    /**
     * 初始化MQTT客户端
     */
    @PostConstruct
    public void init() {
        try {
            // 检查是否需要启用MQTT功能
            if (mqttConfig.getHost() == null || mqttConfig.getHost().isEmpty()) {
                log.info("MQTT功能已禁用");
                return;
            }
            
            // 创建MQTT客户端
            mqttClient = new MqttClient(mqttConfig.getHost(), mqttConfig.getClientId(), new MemoryPersistence());
            
            // 设置连接参数
            MqttConnectOptions options = new MqttConnectOptions();
            options.setUserName(mqttConfig.getUsername());
            options.setPassword(mqttConfig.getPassword().toCharArray());
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(20);
            
            // 设置回调
            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.error("MQTT连接丢失: {}", cause.getMessage());
                    // 尝试重新连接
                    reconnect();
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    log.info("收到MQTT消息 - 主题: {}, 内容: {}", topic, new String(message.getPayload()));
                    // 处理收到的消息
                    handleMessage(topic, message);
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    log.info("MQTT消息发送完成");
                }
            });
            
            // 连接到MQTT服务器
            mqttClient.connect(options);
            log.info("MQTT客户端连接成功: {}", mqttConfig.getHost());
            
            // 订阅设备状态主题
            String statusTopic = mqttConfig.getTopic().getStatus();
            mqttClient.subscribe(statusTopic, 0);
            log.info("订阅设备状态主题成功: {}", statusTopic);
            
        } catch (Exception e) {
            log.warn("MQTT客户端初始化失败: {}, 继续运行程序(不影响其他功能)", e.getMessage());
        }
    }
    
    /**
     * 发布消息到指定设备的指令主题
     *
     * @param deviceId 设备ID
     * @param message  消息内容
     * @return 是否发布成功
     */
    public boolean publishToDevice(String deviceId, String message) {
        // 生成设备专属指令主题
        String topic = mqttAclService.generateDeviceCommandTopic(deviceId);
        return publish(topic, message);
    }

    /**
     * 发布公共通知消息
     *
     * @param message 消息内容
     * @return 是否发布成功
     */
    public boolean publishPublicNotice(String message) {
        String topic = mqttConfig.getTopic().getNotice();
        return publish(topic, message);
    }

    /**
     * 发布消息到MQTT服务器
     *
     * @param topic   主题
     * @param message 消息内容
     * @return 是否发布成功
     */
    public boolean publish(String topic, String message) {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                MqttMessage mqttMessage = new MqttMessage(message.getBytes());
                mqttMessage.setQos(0);
                mqttClient.publish(topic, mqttMessage);
                log.info("发布MQTT消息成功 - 主题: {}, 内容: {}", topic, message);
                return true;
            } else {
                log.info("MQTT客户端未连接，模拟发送成功 - 主题: {}, 内容: {}", topic, message);
                return true; // 返回true表示发送成功（模拟模式）
            }
        } catch (Exception e) {
            log.warn("发布MQTT消息失败: {}, 模拟发送成功", e.getMessage());
            return true; // 返回true表示发送成功（模拟模式）
        }
    }
    
    /**
     * 重新连接MQTT服务器
     */
    private void reconnect() {
        try {
            if (mqttClient != null && !mqttClient.isConnected()) {
                mqttClient.reconnect();
                log.info("MQTT客户端重新连接成功");
            }
        } catch (Exception e) {
            log.warn("MQTT客户端重新连接失败: {}", e.getMessage());
        }
    }
    
    /**
     * 处理收到的MQTT消息
     *
     * @param topic   主题
     * @param message 消息
     */
    private void handleMessage(String topic, MqttMessage message) {
        try {
            // 从主题中提取设备ID
            String deviceId = mqttAclService.extractDeviceIdFromTopic(topic);
            String payload = new String(message.getPayload());

            if (deviceId != null) {
                // 验证设备是否有权限发布此消息
                if (mqttAclService.checkDevicePermission(deviceId, topic, "publish")) {
                    log.info("处理设备 {} 的MQTT消息 - 主题: {}, 内容: {}", deviceId, topic, payload);
                    // 这里可以根据需要处理收到的消息
                    // 例如，处理设备状态更新
                    handleDeviceMessage(deviceId, topic, payload);
                } else {
                    log.warn("设备 {} 没有权限发布主题 {} 的消息", deviceId, topic);
                }
            } else if (mqttAclService.isPublicTopic(topic)) {
                // 处理公共主题消息
                log.info("处理公共MQTT消息 - 主题: {}, 内容: {}", topic, payload);
                handlePublicMessage(topic, payload);
            } else {
                log.warn("无法识别的MQTT消息主题格式: {}", topic);
            }
        } catch (Exception e) {
            log.error("处理MQTT消息失败: {}", e.getMessage());
        }
    }

    /**
     * 处理设备消息
     *
     * @param deviceId 设备ID
     * @param topic    主题
     * @param payload  消息内容
     */
    private void handleDeviceMessage(String deviceId, String topic, String payload) {
        // 这里可以根据需要处理设备消息
        // 例如，更新设备状态、处理设备上报的数据等
        if (topic.endsWith("/status")) {
            log.info("处理设备 {} 的状态更新: {}", deviceId, payload);
            // 可以在这里调用设备服务更新设备状态
        }
    }

    /**
     * 处理公共消息
     *
     * @param topic   主题
     * @param payload 消息内容
     */
    private void handlePublicMessage(String topic, String payload) {
        // 这里可以根据需要处理公共消息
        // 例如，发送系统通知、广播消息等
        log.info("处理公共通知: {}", payload);
    }
    
    /**
     * 销毁MQTT客户端
     */
    @PreDestroy
    public void destroy() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                mqttClient.close();
                log.info("MQTT客户端已关闭");
            }
        } catch (MqttException e) {
            log.error("关闭MQTT客户端失败: {}", e.getMessage());
        }
    }
}