package com.xiangxun.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * MQTT配置类
 *
 * @author xiangxun
 * @date 2025/12/10
 */
@Configuration
@ConfigurationProperties(prefix = "spring.mqtt")
public class MqttConfig {

    /**
     * MQTT服务器地址
     */
    private String host;

    /**
     * MQTT用户名
     */
    private String username;

    /**
     * MQTT密码
     */
    private String password;

    /**
     * 客户端ID
     */
    private String clientId;

    /**
     * 主题配置
     */
    private Topic topic;

    /**
     * 主题内部类
     */
    public static class Topic {
        /**
         * 设备指令主题（支持通配符，如 device/+/command）
         */
        private String device;
        /**
         * 设备状态主题（支持通配符，如 device/+/status）
         */
        private String status;
        /**
         * 公共通知主题
         */
        private String notice;

        public String getDevice() {
            return device;
        }

        public void setDevice(String device) {
            this.device = device;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getNotice() {
            return notice;
        }

        public void setNotice(String notice) {
            this.notice = notice;
        }
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public Topic getTopic() {
        return topic;
    }

    public void setTopic(Topic topic) {
        this.topic = topic;
    }
}