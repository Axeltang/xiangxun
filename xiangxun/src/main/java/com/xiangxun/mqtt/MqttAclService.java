package com.xiangxun.mqtt;

import com.xiangxun.entity.Device;
import com.xiangxun.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * MQTT ACL权限控制服务
 * 负责管理设备的访问权限，确保每个设备只能订阅和发布其专属主题的消息
 *
 * @author xiangxun
 * @date 2025/12/15
 */
@Service
public class MqttAclService {
    private static final Logger log = LoggerFactory.getLogger(MqttAclService.class);

    @Autowired
    private DeviceService deviceService;

    /**
     * 设备主题前缀
     */
    private static final String DEVICE_TOPIC_PREFIX = "device/";

    /**
     * 设备指令主题后缀
     */
    private static final String DEVICE_COMMAND_SUFFIX = "/command";

    /**
     * 设备状态主题后缀
     */
    private static final String DEVICE_STATUS_SUFFIX = "/status";

    /**
     * 公共主题前缀
     */
    private static final String PUBLIC_TOPIC_PREFIX = "public/";

    /**
     * 生成设备的专属指令主题
     *
     * @param deviceId 设备ID
     * @return 设备指令主题
     */
    public String generateDeviceCommandTopic(String deviceId) {
        return DEVICE_TOPIC_PREFIX + deviceId + DEVICE_COMMAND_SUFFIX;
    }

    /**
     * 生成设备的专属状态主题
     *
     * @param deviceId 设备ID
     * @return 设备状态主题
     */
    public String generateDeviceStatusTopic(String deviceId) {
        return DEVICE_TOPIC_PREFIX + deviceId + DEVICE_STATUS_SUFFIX;
    }

    /**
     * 检查设备是否有权限访问特定主题
     *
     * @param deviceId 设备ID
     * @param topic    主题
     * @param action   动作（subscribe/publish）
     * @return 是否有权限
     */
    public boolean checkDevicePermission(String deviceId, String topic, String action) {
        try {
            // 验证设备是否存在
            Device device = deviceService.getById(deviceId);
            if (device == null) {
                log.warn("设备不存在: {}", deviceId);
                return false;
            }

            // 检查主题格式
            if (topic == null || topic.isEmpty()) {
                log.warn("主题不能为空");
                return false;
            }

            // 设备可以订阅/发布自己的专属主题
            String deviceCommandTopic = generateDeviceCommandTopic(deviceId);
            String deviceStatusTopic = generateDeviceStatusTopic(deviceId);

            // 设备可以订阅公共主题
            boolean isPublicTopic = topic.startsWith(PUBLIC_TOPIC_PREFIX);

            // 设备可以发布到自己的状态主题
            boolean canPublishStatus = "publish".equals(action) && topic.equals(deviceStatusTopic);
            
            // 设备可以订阅自己的指令主题
            boolean canSubscribeCommand = "subscribe".equals(action) && topic.equals(deviceCommandTopic);
            
            // 设备可以订阅公共主题
            boolean canSubscribePublic = "subscribe".equals(action) && isPublicTopic;

            // 检查权限
            boolean hasPermission = canPublishStatus || canSubscribeCommand || canSubscribePublic;
            
            if (!hasPermission) {
                log.warn("设备 {} 没有权限 {} 主题 {}", deviceId, action, topic);
            }

            return hasPermission;
        } catch (Exception e) {
            log.error("检查设备权限失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 从主题中提取设备ID
     *
     * @param topic 主题
     * @return 设备ID，如果主题格式不正确则返回null
     */
    public String extractDeviceIdFromTopic(String topic) {
        try {
            if (topic == null || !topic.startsWith(DEVICE_TOPIC_PREFIX)) {
                return null;
            }

            // 移除前缀
            String remaining = topic.substring(DEVICE_TOPIC_PREFIX.length());
            
            // 提取设备ID（第一个斜杠之前的部分）
            int slashIndex = remaining.indexOf('/');
            if (slashIndex == -1) {
                return null;
            }

            return remaining.substring(0, slashIndex);
        } catch (Exception e) {
            log.error("从主题中提取设备ID失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证主题是否是设备专属主题
     *
     * @param topic 主题
     * @return 是否是设备专属主题
     */
    public boolean isDeviceSpecificTopic(String topic) {
        return topic != null && topic.startsWith(DEVICE_TOPIC_PREFIX);
    }

    /**
     * 验证主题是否是公共主题
     *
     * @param topic 主题
     * @return 是否是公共主题
     */
    public boolean isPublicTopic(String topic) {
        return topic != null && topic.startsWith(PUBLIC_TOPIC_PREFIX);
    }
}